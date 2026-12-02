package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.model.FlashcardProgressState
import com.example.domain.model.MissionProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SrsRating
import com.example.domain.model.SurvivalPhrase
import com.example.domain.model.UserProfileData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileData?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    val dto = snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    dto?.toDomain(fallbackUid = userId)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    suspend fun ensureUserProfileExists(
        userId: String,
        displayName: String,
        initialDayKst: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeEmail = auth.currentUser?.email.orEmpty().trim().take(160)
            val safeName = displayName.trim().ifBlank { "Scholar" }.take(80)
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to safeEmail,
                    "displayName" to safeName,
                    "role" to "USER",
                    "accountStatus" to "ACTIVE",
                    "nativeLanguage" to "BN",
                    "xpPoints" to 0L,
                    "dailyStreak" to 1L,
                    "dailyGoalXp" to 100L,
                    "lastStudyDayKst" to initialDayKst.take(20),
                    "dnaScore" to 100L,
                    "biometricEnabled" to false,
                    "reminderEnabled" to true,
                    "completedMissionsCount" to 0L,
                    "masteredFlashcardsCount" to 0L,
                    "quizzesCompletedCount" to 0L,
                    "registrationDate" to FieldValue.serverTimestamp(),
                    "lastLoginAt" to FieldValue.serverTimestamp(),
                    "lastActivityAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val status = existing.getString("accountStatus")
                if (status != "DEACTIVATED") {
                    val updates = mutableMapOf<String, Any>(
                        "lastLoginAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (safeEmail.isNotBlank()) updates["email"] = safeEmail
                    if (!existing.contains("role")) updates["role"] = "USER"
                    if (!existing.contains("accountStatus")) updates["accountStatus"] = "ACTIVE"
                    if (!existing.contains("registrationDate")) {
                        updates["registrationDate"] = existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                    }
                    docRef.update(updates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertUserProfile(profile: UserProfileData): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            val safeName = profile.displayName.trim().ifBlank { "Scholar" }.take(80)
            val safeEmail = auth.currentUser?.email.orEmpty().trim().take(160)
            if (snapshot.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "email" to safeEmail,
                    "displayName" to safeName,
                    "nativeLanguage" to profile.nativeLanguage.code,
                    "xpPoints" to profile.xpPoints.coerceIn(0, 10_000_000).toLong(),
                    "dailyStreak" to profile.dailyStreak.coerceIn(0, 10_000).toLong(),
                    "dailyGoalXp" to profile.dailyGoalXp.coerceIn(10, 2000).toLong(),
                    "lastStudyDayKst" to profile.lastStudyDayKst.take(20),
                    "dnaScore" to profile.dnaScore.coerceIn(0, 100).toLong(),
                    "biometricEnabled" to profile.biometricEnabled,
                    "reminderEnabled" to profile.reminderEnabled,
                    "completedMissionsCount" to profile.completedMissionsCount.coerceIn(0, 500).toLong(),
                    "masteredFlashcardsCount" to profile.masteredFlashcardsCount.coerceIn(0, 10_000).toLong(),
                    "quizzesCompletedCount" to profile.quizzesCompletedCount.coerceIn(0, 100_000).toLong(),
                    "lastActivityAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (!snapshot.contains("role")) updates["role"] = "USER"
                if (!snapshot.contains("accountStatus")) updates["accountStatus"] = "ACTIVE"
                if (!snapshot.contains("registrationDate")) {
                    updates["registrationDate"] = snapshot.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()
                }
                docRef.update(updates).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to "USER",
                        "accountStatus" to "ACTIVE",
                        "nativeLanguage" to profile.nativeLanguage.code,
                        "xpPoints" to profile.xpPoints.coerceIn(0, 10_000_000).toLong(),
                        "dailyStreak" to profile.dailyStreak.coerceIn(0, 10_000).toLong(),
                        "dailyGoalXp" to profile.dailyGoalXp.coerceIn(10, 2000).toLong(),
                        "lastStudyDayKst" to profile.lastStudyDayKst.take(20),
                        "dnaScore" to profile.dnaScore.coerceIn(0, 100).toLong(),
                        "biometricEnabled" to profile.biometricEnabled,
                        "reminderEnabled" to profile.reminderEnabled,
                        "completedMissionsCount" to profile.completedMissionsCount.coerceIn(0, 500).toLong(),
                        "masteredFlashcardsCount" to profile.masteredFlashcardsCount.coerceIn(0, 10_000).toLong(),
                        "quizzesCompletedCount" to profile.quizzesCompletedCount.coerceIn(0, 100_000).toLong(),
                        "registrationDate" to FieldValue.serverTimestamp(),
                        "lastLoginAt" to FieldValue.serverTimestamp(),
                        "lastActivityAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncFlashcardProgress(progress: FlashcardProgressState): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val safeId = sanitizeDocId(progress.phraseId)
        val path = "users/$uid/flashcard_progress/$safeId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("flashcard_progress").document(safeId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "repetitions" to progress.repetitions.coerceIn(0, 10_000).toLong(),
                        "intervalDays" to progress.intervalDays.coerceIn(0, 3650).toLong(),
                        "easeFactor" to progress.easeFactor.coerceIn(1.0, 5.0),
                        "lastRating" to progress.lastRating.code,
                        "nextReviewEpochMs" to progress.nextReviewEpochMs.coerceAtLeast(0L),
                        "mastered" to progress.mastered,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "phraseId" to safeId,
                        "repetitions" to progress.repetitions.coerceIn(0, 10_000).toLong(),
                        "intervalDays" to progress.intervalDays.coerceIn(0, 3650).toLong(),
                        "easeFactor" to progress.easeFactor.coerceIn(1.0, 5.0),
                        "lastRating" to progress.lastRating.code,
                        "nextReviewEpochMs" to progress.nextReviewEpochMs.coerceAtLeast(0L),
                        "mastered" to progress.mastered,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMistake(mistake: MistakeItem): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val safeId = sanitizeDocId(mistake.phraseId)
        val path = "users/$uid/mistakes/$safeId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("mistakes").document(safeId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "errorCount" to mistake.errorCount.coerceIn(1, 1000).toLong(),
                        "resolved" to mistake.resolved,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "phraseId" to safeId,
                        "hangul" to mistake.hangul.take(200).ifBlank { "표현" },
                        "english" to mistake.english.take(200).ifBlank { "Phrase" },
                        "bengali" to mistake.bengali.take(200).ifBlank { "বাক্যাংশ" },
                        "category" to mistake.category.code,
                        "errorCount" to mistake.errorCount.coerceIn(1, 1000).toLong(),
                        "resolved" to mistake.resolved,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMissionProgress(mission: MissionProgressState): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val safeId = sanitizeDocId(mission.missionId)
        val path = "users/$uid/missions/$safeId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("missions").document(safeId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "completedSteps" to mission.completedSteps.coerceIn(0, 50).toLong(),
                        "completed" to mission.completed,
                        "xpEarned" to mission.xpEarned.coerceIn(0, 5000).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "missionId" to safeId,
                        "completedSteps" to mission.completedSteps.coerceIn(0, 50).toLong(),
                        "totalSteps" to mission.totalSteps.coerceIn(1, 50).toLong(),
                        "completed" to mission.completed,
                        "xpEarned" to mission.xpEarned.coerceIn(0, 5000).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizResult(
        quizType: String,
        scorePercent: Int,
        correctCount: Int,
        totalQuestions: Int,
        xpEarned: Int,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("users").document(uid).collection("quiz_results").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "quizType" to quizType,
                    "scorePercent" to scorePercent.coerceIn(0, 100).toLong(),
                    "correctCount" to correctCount.coerceIn(0, 50).toLong(),
                    "totalQuestions" to totalQuestions.coerceIn(1, 50).toLong(),
                    "xpEarned" to xpEarned.coerceIn(0, 5000).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncSuggestedPhrase(phrase: SurvivalPhrase): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val safeId = sanitizeDocId(phrase.id)
        val path = "users/$uid/suggested_phrases/$safeId"
        return try {
            db.collection("users").document(uid)
                .collection("suggested_phrases").document(safeId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "hangul" to phrase.hangul.trim().take(200).ifBlank { "표현" },
                        "romanization" to phrase.romanization.trim().take(200),
                        "english" to phrase.english.trim().take(200).ifBlank { "Phrase" },
                        "bengali" to phrase.bengali.trim().take(200).ifBlank { "বাক্যাংশ" },
                        "category" to phrase.category.trim().take(50).ifBlank { "Custom" },
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllCloudFlashcards(userId: String): List<FlashcardProgressState> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("flashcard_progress")
                .get()
                .await()
            snapshot.toObjects(
                FirestoreFlashcardProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                FlashcardProgressState(
                    phraseId = dto.phraseId.ifBlank { dto.id },
                    repetitions = dto.repetitions.toInt(),
                    intervalDays = dto.intervalDays.toInt(),
                    easeFactor = dto.easeFactor,
                    lastRating = SrsRating.fromCode(dto.lastRating),
                    nextReviewEpochMs = dto.nextReviewEpochMs,
                    mastered = dto.mastered,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$userId/flashcard_progress")
            emptyList()
        }
    }

    suspend fun fetchAllCloudMistakes(userId: String): List<MistakeItem> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("mistakes")
                .get()
                .await()
            snapshot.toObjects(
                FirestoreMistakeRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                MistakeItem(
                    id = dto.id,
                    phraseId = dto.phraseId.ifBlank { dto.id },
                    hangul = dto.hangul,
                    english = dto.english,
                    bengali = dto.bengali,
                    category = MistakeCategory.fromCode(dto.category),
                    errorCount = dto.errorCount.toInt(),
                    resolved = dto.resolved,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$userId/mistakes")
            emptyList()
        }
    }

    suspend fun fetchAllCloudMissions(userId: String): List<MissionProgressState> {
        return try {
            val snapshot = db.collection("users").document(userId)
                .collection("missions")
                .get()
                .await()
            snapshot.toObjects(
                FirestoreMissionProgress::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).map { dto ->
                MissionProgressState(
                    missionId = dto.missionId.ifBlank { dto.id },
                    completedSteps = dto.completedSteps.toInt(),
                    totalSteps = dto.totalSteps.toInt(),
                    completed = dto.completed,
                    xpEarned = dto.xpEarned.toInt(),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$userId/missions")
            emptyList()
        }
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.ifBlank { "item" }.take(128)
    }
}
