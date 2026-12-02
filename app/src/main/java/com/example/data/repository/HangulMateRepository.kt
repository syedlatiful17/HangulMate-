package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.CachedPhraseEntity
import com.example.data.local.HangulMateDao
import com.example.data.local.HangulMateDatabase
import com.example.data.local.LocalFlashcardProgressEntity
import com.example.data.local.LocalMissionProgressEntity
import com.example.data.local.LocalMistakeEntity
import com.example.data.local.PendingSyncEntity
import com.example.data.local.PreferencesManager
import com.example.data.remote.FirestoreSyncRepository
import com.example.data.seed.CurriculumSeed
import com.example.domain.SrsAndDnaEngine
import com.example.domain.model.FlashcardItem
import com.example.domain.model.FlashcardProgressState
import com.example.domain.model.MissionProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SrsRating
import com.example.domain.model.SurvivalPhrase
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserProfileData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class HangulMateRepository(
    private val context: Context,
    private val dao: HangulMateDao,
    private val prefs: PreferencesManager,
    private val remote: FirestoreSyncRepository,
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        dao = HangulMateDatabase.getInstance(context.applicationContext).hangulMateDao(),
        prefs = PreferencesManager(context.applicationContext),
        remote = FirestoreSyncRepository(context.applicationContext),
    )

    companion object {
        const val GUEST_USER_ID = "guest_local"
    }

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isOnline = MutableStateFlow(checkOnlineNow())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    val guestModeFlow: Flow<Boolean> = prefs.guestModeFlow

    suspend fun setGuestMode(active: Boolean) {
        prefs.setGuestMode(active)
    }

    private fun observeSignedInUid(): Flow<String?> = callbackFlow {
        val auth = Firebase.auth
        trySend(auth.currentUser?.uid)
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun isSignedInUser(userId: String): Boolean =
        userId.isNotBlank() && userId != GUEST_USER_ID && Firebase.auth.currentUser?.uid == userId

    val syncStatusFlow: Flow<SyncStatus> = combine(
        observeSignedInUid(),
        isOnline,
        dao.observePendingSync(),
    ) { signedInUid, online, pending ->
        when {
            signedInUid == null -> SyncStatus.GUEST_LOCAL
            !online -> SyncStatus.OFFLINE_CACHED
            pending.isNotEmpty() -> SyncStatus.SYNCING
            else -> SyncStatus.SYNCED
        }
    }

    val silentSubtitleOverrideFlow: Flow<Boolean> = prefs.silentSubtitleOverrideFlow

    fun observeNetworkConnectivity(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        trySend(checkOnlineNow())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isOnline.value = true
                trySend(true)
            }

            override fun onLost(network: Network) {
                val stillOnline = checkOnlineNow()
                _isOnline.value = stillOnline
                trySend(stillOnline)
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val hasNet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                _isOnline.value = hasNet
                trySend(hasNet)
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }

    private fun checkOnlineNow(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun initializeOfflineCurriculum() {
        val builtInCount = dao.getBuiltInPhraseCount()
        if (builtInCount != CurriculumSeed.initialPhrases.size) {
            dao.clearBuiltInPhrases()
            dao.upsertPhrases(CurriculumSeed.initialPhrases.map { it.toEntity() })
        }
    }

    suspend fun bootstrapUserSession(userId: String, displayName: String) {
        initializeOfflineCurriculum()
        val cached = prefs.cachedProfileFlow.first()
        val today = SrsAndDnaEngine.todayKstString()
        val resolvedName = when {
            userId == GUEST_USER_ID -> cached.displayName.takeIf { it.isNotBlank() && it != "Scholar" } ?: "Guest Scholar"
            displayName.isNotBlank() -> displayName
            else -> cached.displayName
        }
        val initialProfile = cached.copy(
            userId = userId,
            displayName = resolvedName,
            lastStudyDayKst = cached.lastStudyDayKst.ifBlank { today },
        )
        prefs.saveCachedProfile(initialProfile)

        if (isSignedInUser(userId) && _isOnline.value) {
            remote.ensureUserProfileExists(userId, initialProfile.displayName, today)
            pullCloudDataIntoLocalCache(userId)
            flushPendingSyncQueue(userId)
        }
    }

    private suspend fun pullCloudDataIntoLocalCache(userId: String) {
        if (!isSignedInUser(userId)) return
        try {
            val flashcards = remote.fetchAllCloudFlashcards(userId)
            flashcards.forEach { progress ->
                dao.upsertFlashcardProgress(progress.toEntity())
            }
            val mistakes = remote.fetchAllCloudMistakes(userId)
            mistakes.forEach { mistake ->
                dao.upsertMistake(mistake.toEntity())
            }
            val missions = remote.fetchAllCloudMissions(userId)
            missions.forEach { mission ->
                dao.upsertMissionProgress(mission.toEntity())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Keep offline Room cache intact if cloud fetch fails
        }
    }

    fun observeProfile(userId: String): Flow<UserProfileData> =
        if (!isSignedInUser(userId)) {
            prefs.cachedProfileFlow.map { it.copy(userId = userId) }
        } else {
            combine(
                prefs.cachedProfileFlow,
                remote.observeUserProfile(userId).catchToNull(),
            ) { local, cloud ->
                if (cloud != null) {
                    // Keep whichever has higher XP in case offline progress is waiting to flush
                    if (local.xpPoints > cloud.xpPoints) {
                        cloud.copy(
                            xpPoints = local.xpPoints,
                            dailyStreak = maxOf(local.dailyStreak, cloud.dailyStreak),
                            dnaScore = local.dnaScore,
                        )
                    } else {
                        cloud
                    }
                } else {
                    local.copy(userId = userId)
                }
            }
        }

    private fun Flow<UserProfileData?>.catchToNull(): Flow<UserProfileData?> = kotlinx.coroutines.flow.flow {
        try {
            collect { emit(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emit(null)
        }
    }

    fun observePhrases(): Flow<List<SurvivalPhrase>> =
        dao.observeAllPhrases().map { list -> list.map { it.toDomain() } }

    fun observeFlashcards(): Flow<List<FlashcardItem>> = combine(
        observePhrases(),
        dao.observeFlashcardProgress(),
    ) { phrases, progressList ->
        val progressMap = progressList.associateBy { it.phraseId }
        phrases.map { phrase ->
            val p = progressMap[phrase.id]?.toDomain() ?: FlashcardProgressState(phraseId = phrase.id)
            FlashcardItem(phrase = phrase, progress = p)
        }.sortedWith(compareBy<FlashcardItem> { it.progress.mastered }.thenBy { it.progress.nextReviewEpochMs })
    }

    fun observeMistakes(): Flow<List<MistakeItem>> =
        dao.observeMistakes().map { list -> list.map { it.toDomain() } }

    fun observeMissionProgress(): Flow<Map<String, MissionProgressState>> =
        dao.observeMissionProgress().map { list ->
            list.associate { it.missionId to it.toDomain() }
        }

    suspend fun updateLanguagePreference(userId: String, language: NativeLanguage) {
        val current = prefs.cachedProfileFlow.first().copy(userId = userId, nativeLanguage = language)
        prefs.saveCachedProfile(current)
        syncOrQueueProfile(userId, current)
    }

    suspend fun updateDailyGoal(userId: String, goalXp: Int) {
        val current = prefs.cachedProfileFlow.first().copy(userId = userId, dailyGoalXp = goalXp)
        prefs.saveCachedProfile(current)
        syncOrQueueProfile(userId, current)
    }

    suspend fun updateBiometricEnabled(userId: String, enabled: Boolean) {
        val current = prefs.cachedProfileFlow.first().copy(userId = userId, biometricEnabled = enabled)
        prefs.saveCachedProfile(current)
        syncOrQueueProfile(userId, current)
    }

    suspend fun updateReminderEnabled(userId: String, enabled: Boolean) {
        val current = prefs.cachedProfileFlow.first().copy(userId = userId, reminderEnabled = enabled)
        prefs.saveCachedProfile(current)
        syncOrQueueProfile(userId, current)
    }

    suspend fun setSilentSubtitleOverride(enabled: Boolean) {
        prefs.setSilentSubtitleOverride(enabled)
    }

    suspend fun rateFlashcard(userId: String, item: FlashcardItem, rating: SrsRating) {
        val updated = SrsAndDnaEngine.computeNextSrs(item.progress, rating)
        dao.upsertFlashcardProgress(updated.toEntity())

        if (rating == SrsRating.HARD) {
            recordMistakeInternal(userId, item.phrase)
        } else if (rating == SrsRating.EASY && updated.mastered) {
            resolveMistakeIfPresent(userId, item.phrase.id)
        }

        val masteredCount = dao.observeFlashcardProgress().first().count { it.mastered }
        awardXpAndStreak(userId, xpDelta = 10, masteredFlashcardsOverride = masteredCount)

        if (isSignedInUser(userId) && _isOnline.value) {
            val result = remote.syncFlashcardProgress(updated)
            if (result.isFailure) {
                dao.enqueueSync(PendingSyncEntity(entityType = "FLASHCARD", entityId = updated.phraseId))
            }
        } else {
            dao.enqueueSync(PendingSyncEntity(entityType = "FLASHCARD", entityId = updated.phraseId))
        }
    }

    suspend fun recordMistake(userId: String, phrase: SurvivalPhrase) {
        recordMistakeInternal(userId, phrase)
    }

    private suspend fun recordMistakeInternal(userId: String, phrase: SurvivalPhrase) {
        val existing = dao.getMistakeByPhraseId(phrase.id)
        val updated = if (existing != null) {
            existing.copy(
                errorCount = (existing.errorCount + 1).coerceAtMost(1000),
                resolved = false,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        } else {
            LocalMistakeEntity(
                phraseId = phrase.id,
                hangul = phrase.hangul,
                english = phrase.english,
                bengali = phrase.bengali,
                category = phrase.mistakeCategory.code,
                errorCount = 1,
                resolved = false,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        }
        dao.upsertMistake(updated)
        recalculateLocalDnaScore(userId)

        if (isSignedInUser(userId) && _isOnline.value) {
            val res = remote.syncMistake(updated.toDomain())
            if (res.isFailure) {
                dao.enqueueSync(PendingSyncEntity(entityType = "MISTAKE", entityId = updated.phraseId))
            }
        } else {
            dao.enqueueSync(PendingSyncEntity(entityType = "MISTAKE", entityId = updated.phraseId))
        }
    }

    suspend fun resolveMistakeIfPresent(userId: String, phraseId: String) {
        val existing = dao.getMistakeByPhraseId(phraseId) ?: return
        if (!existing.resolved) {
            val updated = existing.copy(
                resolved = true,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertMistake(updated)
            recalculateLocalDnaScore(userId)

            if (isSignedInUser(userId) && _isOnline.value) {
                val res = remote.syncMistake(updated.toDomain())
                if (res.isFailure) {
                    dao.enqueueSync(PendingSyncEntity(entityType = "MISTAKE", entityId = updated.phraseId))
                }
            } else {
                dao.enqueueSync(PendingSyncEntity(entityType = "MISTAKE", entityId = updated.phraseId))
            }
        }
    }

    private suspend fun recalculateLocalDnaScore(userId: String) {
        val mistakes = dao.observeMistakes().first().map { it.toDomain() }
        val newScore = SrsAndDnaEngine.calculateDnaScore(mistakes)
        val current = prefs.cachedProfileFlow.first().copy(userId = userId, dnaScore = newScore)
        prefs.saveCachedProfile(current)
        syncOrQueueProfile(userId, current)
    }

    suspend fun saveMissionStepProgress(
        userId: String,
        missionId: String,
        completedSteps: Int,
        totalSteps: Int,
        xpReward: Int,
    ) {
        val existing = dao.getMissionProgress(missionId)
        val alreadyCompleted = existing?.completed == true
        val nowCompleted = completedSteps >= totalSteps
        val newXp = if (nowCompleted && !alreadyCompleted) xpReward else (existing?.xpEarned ?: 0)
        val updated = LocalMissionProgressEntity(
            missionId = missionId,
            completedSteps = maxOf(existing?.completedSteps ?: 0, completedSteps).coerceAtMost(totalSteps),
            totalSteps = totalSteps,
            completed = alreadyCompleted || nowCompleted,
            xpEarned = newXp,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        dao.upsertMissionProgress(updated)

        val completedMissions = dao.observeMissionProgress().first().count { it.completed }
        if (nowCompleted && !alreadyCompleted) {
            awardXpAndStreak(userId, xpReward, completedMissionsOverride = completedMissions)
        } else {
            awardXpAndStreak(userId, 5, completedMissionsOverride = completedMissions)
        }

        if (isSignedInUser(userId) && _isOnline.value) {
            val res = remote.syncMissionProgress(updated.toDomain())
            if (res.isFailure) {
                dao.enqueueSync(PendingSyncEntity(entityType = "MISSION", entityId = missionId))
            }
        } else {
            dao.enqueueSync(PendingSyncEntity(entityType = "MISSION", entityId = missionId))
        }
    }

    suspend fun completeQuiz(
        userId: String,
        quizType: String,
        scorePercent: Int,
        correctCount: Int,
        totalQuestions: Int,
        targetedPhraseIds: List<String>,
        wrongPhraseIds: List<String>,
    ) {
        val allPhrases = dao.observeAllPhrases().first().map { it.toDomain() }.associateBy { it.id }
        wrongPhraseIds.forEach { pid ->
            allPhrases[pid]?.let { recordMistakeInternal(userId, it) }
        }
        if (quizType == "MISTAKE_DNA" && scorePercent == 100) {
            targetedPhraseIds.forEach { pid -> resolveMistakeIfPresent(userId, pid) }
        }

        val xpAwarded = if (scorePercent >= 70) 50 else (correctCount * 5).coerceAtLeast(10)
        awardXpAndStreak(userId, xpAwarded, incrementQuizCount = true)

        if (isSignedInUser(userId) && _isOnline.value) {
            remote.recordQuizResult(
                quizType = quizType,
                scorePercent = scorePercent,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                xpEarned = xpAwarded,
            )
        }
    }

    suspend fun addSuggestedPhrase(
        userId: String,
        hangul: String,
        romanization: String,
        english: String,
        bengali: String,
        category: String,
    ) {
        val id = "custom_${System.currentTimeMillis()}"
        val isMultiWord = hangul.trim().contains(" ")
        val phrase = SurvivalPhrase(
            id = id,
            hangul = hangul.trim(),
            casualHangul = hangul.trim(),
            romanization = romanization.trim(),
            english = english.trim(),
            bengali = bengali.trim(),
            category = category.trim().ifBlank { "Custom" },
            mistakeCategory = MistakeCategory.SURVIVAL,
            etiquetteNote = "User-contributed trilingual survival phrase.",
            isCustom = true,
            isSentence = isMultiWord,
        )
        dao.upsertPhrase(phrase.toEntity())
        if (isSignedInUser(userId) && _isOnline.value) {
            val res = remote.syncSuggestedPhrase(phrase)
            if (res.isFailure) {
                dao.enqueueSync(PendingSyncEntity(entityType = "SUGGESTED", entityId = id))
            }
        } else {
            dao.enqueueSync(PendingSyncEntity(entityType = "SUGGESTED", entityId = id))
        }
    }

    private suspend fun awardXpAndStreak(
        userId: String,
        xpDelta: Int,
        completedMissionsOverride: Int? = null,
        masteredFlashcardsOverride: Int? = null,
        incrementQuizCount: Boolean = false,
    ) {
        val current = prefs.cachedProfileFlow.first()
        val (newStreak, today) = SrsAndDnaEngine.calculateUpdatedStreak(
            currentStreak = current.dailyStreak,
            lastStudyDayKst = current.lastStudyDayKst,
        )
        val updated = current.copy(
            userId = userId,
            xpPoints = current.xpPoints + xpDelta,
            dailyStreak = newStreak,
            lastStudyDayKst = today,
            completedMissionsCount = completedMissionsOverride ?: current.completedMissionsCount,
            masteredFlashcardsCount = masteredFlashcardsOverride ?: current.masteredFlashcardsCount,
            quizzesCompletedCount = if (incrementQuizCount) current.quizzesCompletedCount + 1 else current.quizzesCompletedCount,
        )
        prefs.saveCachedProfile(updated)
        syncOrQueueProfile(userId, updated)
    }

    private suspend fun syncOrQueueProfile(userId: String, profile: UserProfileData) {
        if (isSignedInUser(userId) && _isOnline.value) {
            val res = remote.upsertUserProfile(profile)
            if (res.isFailure) {
                dao.enqueueSync(PendingSyncEntity(entityType = "PROFILE", entityId = userId))
            }
        } else {
            dao.enqueueSync(PendingSyncEntity(entityType = "PROFILE", entityId = userId))
        }
    }

    fun triggerBackgroundSync(userId: String) {
        syncScope.launch {
            flushPendingSyncQueue(userId)
        }
    }

    suspend fun flushPendingSyncQueue(userId: String) {
        if (!isSignedInUser(userId) || !_isOnline.value) return
        val pending = dao.getAllPendingSync()
        for (item in pending) {
            val success = when (item.entityType) {
                "PROFILE" -> {
                    val profile = prefs.cachedProfileFlow.first().copy(userId = userId)
                    remote.upsertUserProfile(profile).isSuccess
                }
                "FLASHCARD" -> {
                    val fc = dao.getFlashcardProgress(item.entityId)
                    fc == null || remote.syncFlashcardProgress(fc.toDomain()).isSuccess
                }
                "MISTAKE" -> {
                    val mk = dao.getMistakeByPhraseId(item.entityId)
                    mk == null || remote.syncMistake(mk.toDomain()).isSuccess
                }
                "MISSION" -> {
                    val ms = dao.getMissionProgress(item.entityId)
                    ms == null || remote.syncMissionProgress(ms.toDomain()).isSuccess
                }
                "SUGGESTED" -> {
                    val sp = dao.getPhraseById(item.entityId)
                    sp == null || remote.syncSuggestedPhrase(sp.toDomain()).isSuccess
                }
                else -> true
            }
            if (success) {
                dao.deletePendingSync(item.queueId)
            }
        }
    }

    suspend fun clearLocalUserCache() {
        dao.clearFlashcardProgress()
        dao.clearMistakes()
        dao.clearMissionProgress()
        dao.clearPendingSync()
        prefs.saveCachedProfile(UserProfileData())
    }

    private fun SurvivalPhrase.toEntity() = CachedPhraseEntity(
        id = id,
        hangul = hangul,
        casualHangul = casualHangul,
        romanization = romanization,
        english = english,
        bengali = bengali,
        category = category,
        mistakeCategory = mistakeCategory.code,
        etiquetteNote = etiquetteNote,
        isCustom = isCustom,
        isSentence = isSentence,
    )

    private fun CachedPhraseEntity.toDomain() = SurvivalPhrase(
        id = id,
        hangul = hangul,
        casualHangul = casualHangul,
        romanization = romanization,
        english = english,
        bengali = bengali,
        category = category,
        mistakeCategory = MistakeCategory.fromCode(mistakeCategory),
        etiquetteNote = etiquetteNote,
        isCustom = isCustom,
        isSentence = isSentence,
    )

    private fun FlashcardProgressState.toEntity() = LocalFlashcardProgressEntity(
        phraseId = phraseId,
        repetitions = repetitions,
        intervalDays = intervalDays,
        easeFactor = easeFactor,
        lastRating = lastRating.code,
        nextReviewEpochMs = nextReviewEpochMs,
        mastered = mastered,
        updatedAtEpochMs = System.currentTimeMillis(),
    )

    private fun LocalFlashcardProgressEntity.toDomain() = FlashcardProgressState(
        phraseId = phraseId,
        repetitions = repetitions,
        intervalDays = intervalDays,
        easeFactor = easeFactor,
        lastRating = SrsRating.fromCode(lastRating),
        nextReviewEpochMs = nextReviewEpochMs,
        mastered = mastered,
    )

    private fun MistakeItem.toEntity() = LocalMistakeEntity(
        phraseId = phraseId,
        hangul = hangul,
        english = english,
        bengali = bengali,
        category = category.code,
        errorCount = errorCount,
        resolved = resolved,
        updatedAtEpochMs = System.currentTimeMillis(),
    )

    private fun LocalMistakeEntity.toDomain() = MistakeItem(
        id = phraseId,
        phraseId = phraseId,
        hangul = hangul,
        english = english,
        bengali = bengali,
        category = MistakeCategory.fromCode(category),
        errorCount = errorCount,
        resolved = resolved,
    )

    private fun MissionProgressState.toEntity() = LocalMissionProgressEntity(
        missionId = missionId,
        completedSteps = completedSteps,
        totalSteps = totalSteps,
        completed = completed,
        xpEarned = xpEarned,
        updatedAtEpochMs = System.currentTimeMillis(),
    )

    private fun LocalMissionProgressEntity.toDomain() = MissionProgressState(
        missionId = missionId,
        completedSteps = completedSteps,
        totalSteps = totalSteps,
        completed = completed,
        xpEarned = xpEarned,
    )
}
