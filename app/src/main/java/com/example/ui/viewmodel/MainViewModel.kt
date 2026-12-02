package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.ai.GeminiLiveVoiceManager
import com.example.ai.GeminiTutorRepository
import com.example.ai.LiveTranscriptItem
import com.example.ai.LiveVoiceOption
import com.example.ai.LiveVoiceUiState
import com.example.audio.AudioHelper
import com.example.data.remote.AdminRepository
import com.example.data.repository.HangulMateRepository
import com.example.data.seed.CurriculumSeed
import com.example.domain.SrsAndDnaEngine
import com.example.domain.model.AiChatMessage
import com.example.domain.model.AiDecodedResult
import com.example.domain.model.FlashcardItem
import com.example.domain.model.MissionProgressState
import com.example.domain.model.MistakeCategory
import com.example.domain.model.MistakeItem
import com.example.domain.model.NativeLanguage
import com.example.domain.model.QuizQuestion
import com.example.domain.model.SocialMode
import com.example.domain.model.SpeechEvalResult
import com.example.domain.model.SrsRating
import com.example.domain.model.SurvivalMission
import com.example.domain.model.SurvivalPhrase
import com.example.domain.model.SyncStatus
import com.example.domain.model.UserProfileData
import com.example.notifications.StreakReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PhraseTypeFilter(val label: String) {
    ALL("All • সব"),
    WORDS("Words • শব্দ"),
    SENTENCES("Sentences • বাক্য"),
}

sealed interface AiTutorUiState {
    data object Idle : AiTutorUiState
    data object Loading : AiTutorUiState
    data class Error(val message: String) : AiTutorUiState
}

data class QuizSessionState(
    val quizType: String = "DAILY_ARENA",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val correctCount: Int = 0,
    val wrongPhraseIds: List<String> = emptyList(),
    val finished: Boolean = false,
)

class MainViewModel(
    private val appContext: Context,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val repository: HangulMateRepository,
    private val geminiRepo: GeminiTutorRepository,
    private val adminRepository: AdminRepository,
    val audioHelper: AudioHelper,
) : ViewModel() {

    val profile: StateFlow<UserProfileData> = repository.observeProfile(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UserProfileData(userId = currentUserId, displayName = initialDisplayName))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProfileData(userId = currentUserId, displayName = initialDisplayName),
        )

    val syncStatus: StateFlow<SyncStatus> = repository.syncStatusFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = if (currentUserId == HangulMateRepository.GUEST_USER_ID) SyncStatus.GUEST_LOCAL else SyncStatus.SYNCED,
        )

    val isOnline: StateFlow<Boolean> = repository.isOnline

    val allPhrases: StateFlow<List<SurvivalPhrase>> = repository.observePhrases()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CurriculumSeed.initialPhrases,
        )

    val flashcards: StateFlow<List<FlashcardItem>> = repository.observeFlashcards()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    val mistakes: StateFlow<List<MistakeItem>> = repository.observeMistakes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList(),
        )

    val missionProgress: StateFlow<Map<String, MissionProgressState>> = repository.observeMissionProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyMap(),
        )

    val silentSubtitleOverride: StateFlow<Boolean> = repository.silentSubtitleOverrideFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false,
        )

    // Dictionary search & filter state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDictCategory = MutableStateFlow("All")
    val selectedDictCategory: StateFlow<String> = _selectedDictCategory.asStateFlow()

    private val _selectedPhraseType = MutableStateFlow(PhraseTypeFilter.ALL)
    val selectedPhraseType: StateFlow<PhraseTypeFilter> = _selectedPhraseType.asStateFlow()

    val filteredPhrases: StateFlow<List<SurvivalPhrase>> = combine(
        allPhrases,
        _searchQuery,
        _selectedDictCategory,
        _selectedPhraseType,
    ) { phrases, query, category, phraseType ->
        val q = query.trim().lowercase()
        phrases.filter { phrase ->
            val catMatch = category == "All" || phrase.category.equals(category, ignoreCase = true)
            val typeMatch = when (phraseType) {
                PhraseTypeFilter.ALL -> true
                PhraseTypeFilter.WORDS -> !phrase.isSentence
                PhraseTypeFilter.SENTENCES -> phrase.isSentence
            }
            val textMatch = q.isBlank() ||
                phrase.hangul.lowercase().contains(q) ||
                phrase.casualHangul.lowercase().contains(q) ||
                phrase.english.lowercase().contains(q) ||
                phrase.bengali.lowercase().contains(q) ||
                phrase.romanization.lowercase().contains(q)
            catMatch && typeMatch && textMatch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CurriculumSeed.initialPhrases,
    )

    // Social Decoder state
    private val _socialMode = MutableStateFlow(SocialMode.FORMAL)
    val socialMode: StateFlow<SocialMode> = _socialMode.asStateFlow()

    private val _aiDecodedResult = MutableStateFlow<AiDecodedResult?>(null)
    val aiDecodedResult: StateFlow<AiDecodedResult?> = _aiDecodedResult.asStateFlow()

    private val _isDecodingPhrase = MutableStateFlow(false)
    val isDecodingPhrase: StateFlow<Boolean> = _isDecodingPhrase.asStateFlow()

    // AI Tutor chat state
    private val _tutorScenario = MutableStateFlow("GS25 & Daily Campus Life")
    val tutorScenario: StateFlow<String> = _tutorScenario.asStateFlow()

    private val _tutorMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome_msg",
                isUser = false,
                koreanText = "안녕하세요! 저는 한글메이트 AI 튜터예요. 오늘 한국에서 어떤 상황을 연습할까요?",
                romanization = "An-nyeong-ha-se-yo! Jeo-neun Han-geul-me-i-teu AI tyu-teo-ye-yo.",
                englishSubtitle = "Hello! I'm your HangulMate AI Tutor. Which Korean situation shall we practice today?",
                bengaliSubtitle = "হ্যালো! আমি আপনার HangulMate AI টিউটর। আজ কোরিয়ান কোন পরিস্থিতি অনুশীলন করবেন?",
                grammarTip = "Tap the mic to speak Korean or pick a quick-reply chip below!",
                quickReplies = listOf("이거 얼마예요?", "떡볶이 하나 주세요", "지하철역이 어디예요?"),
            ),
        ),
    )
    val tutorMessages: StateFlow<List<AiChatMessage>> = _tutorMessages.asStateFlow()

    private val _aiTutorState = MutableStateFlow<AiTutorUiState>(AiTutorUiState.Idle)
    val aiTutorState: StateFlow<AiTutorUiState> = _aiTutorState.asStateFlow()

    // Real-time Gemini Live API voice conversation (gemini-3.8-live)
    private val liveVoiceManager = GeminiLiveVoiceManager(viewModelScope)
    val liveVoiceState: StateFlow<LiveVoiceUiState> = liveVoiceManager.uiState
    val liveVoiceOption: StateFlow<LiveVoiceOption> = liveVoiceManager.selectedVoice
    val liveTranscripts: StateFlow<List<LiveTranscriptItem>> = liveVoiceManager.transcripts
    val liveUserBuffer: StateFlow<String> = liveVoiceManager.liveUserBuffer
    val liveModelBuffer: StateFlow<String> = liveVoiceManager.liveModelBuffer

    private val bufferedOfflineMessages = mutableListOf<String>()

    // Quiz Arena & Mistake DNA micro-quiz state
    private val _quizSession = MutableStateFlow<QuizSessionState?>(null)
    val quizSession: StateFlow<QuizSessionState?> = _quizSession.asStateFlow()

    // Mission active speech evaluation state
    private val _speechEvalResult = MutableStateFlow<SpeechEvalResult?>(null)
    val speechEvalResult: StateFlow<SpeechEvalResult?> = _speechEvalResult.asStateFlow()

    private val _isEvaluatingSpeech = MutableStateFlow(false)
    val isEvaluatingSpeech: StateFlow<Boolean> = _isEvaluatingSpeech.asStateFlow()

    // Biometric lock state
    private val _isBiometricLocked = MutableStateFlow(false)
    val isBiometricLocked: StateFlow<Boolean> = _isBiometricLocked.asStateFlow()

    // Transient UI toast/banner
    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    val dnaBreakdown: StateFlow<Map<MistakeCategory, Int>> = mistakes
        .map { SrsAndDnaEngine.categoryBreakdown(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = MistakeCategory.entries.associateWith { 100 },
        )

    init {
        viewModelScope.launch {
            repository.bootstrapUserSession(currentUserId, initialDisplayName)
            if (currentUserId != HangulMateRepository.GUEST_USER_ID && currentUserId.isNotBlank()) {
                _isAdmin.value = adminRepository.verifyAdminAccess(currentUserId)
            }
        }
        viewModelScope.launch {
            repository.observeNetworkConnectivity().collect { online ->
                if (online) {
                    repository.flushPendingSyncQueue(currentUserId)
                    if (bufferedOfflineMessages.isNotEmpty()) {
                        val pendingText = bufferedOfflineMessages.removeAt(0)
                        _statusBanner.value = "Connection restored! Sending buffered message…"
                        sendTutorMessage(pendingText)
                    }
                }
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setBiometricLocked(locked: Boolean) {
        _isBiometricLocked.value = locked
    }

    fun speakKoreanPhrase(hangul: String, english: String, bengali: String) {
        val subtitle = when (profile.value.nativeLanguage) {
            NativeLanguage.BN -> "$bengali • $english"
            NativeLanguage.EN -> english
        }
        audioHelper.speakKorean(hangul, subtitle, silentSubtitleOverride.value)
    }

    fun toggleSilentSubtitleOverride(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSilentSubtitleOverride(enabled)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDictCategory(category: String) {
        _selectedDictCategory.value = category
    }

    fun selectPhraseType(filter: PhraseTypeFilter) {
        _selectedPhraseType.value = filter
    }

    fun rateFlashcard(item: FlashcardItem, rating: SrsRating) {
        viewModelScope.launch {
            repository.rateFlashcard(currentUserId, item, rating)
        }
    }

    fun startDailyQuizArena() {
        val questions = SrsAndDnaEngine.generateQuizQuestions(
            phrases = allPhrases.value,
            mistakes = mistakes.value,
            nativeLanguage = profile.value.nativeLanguage,
            questionCount = 10,
            prioritizeMistakes = false,
        )
        _quizSession.value = QuizSessionState(
            quizType = "DAILY_ARENA",
            questions = questions,
        )
    }

    fun startMistakeDnaReviewQuiz() {
        val questions = SrsAndDnaEngine.generateQuizQuestions(
            phrases = allPhrases.value,
            mistakes = mistakes.value,
            nativeLanguage = profile.value.nativeLanguage,
            questionCount = 5,
            prioritizeMistakes = true,
        )
        _quizSession.value = QuizSessionState(
            quizType = "MISTAKE_DNA",
            questions = questions,
        )
    }

    fun answerQuizOption(optionIndex: Int) {
        val session = _quizSession.value ?: return
        if (session.selectedOptionIndex != null || session.finished) return
        val currentQ = session.questions.getOrNull(session.currentIndex) ?: return
        val isCorrect = optionIndex == currentQ.correctIndex
        _quizSession.value = session.copy(
            selectedOptionIndex = optionIndex,
            correctCount = if (isCorrect) session.correctCount + 1 else session.correctCount,
            wrongPhraseIds = if (isCorrect) session.wrongPhraseIds else session.wrongPhraseIds + currentQ.phraseId,
        )
    }

    fun advanceQuizQuestion() {
        val session = _quizSession.value ?: return
        val nextIdx = session.currentIndex + 1
        if (nextIdx >= session.questions.size) {
            val total = session.questions.size.coerceAtLeast(1)
            val scorePercent = ((session.correctCount * 100.0) / total).toInt()
            val finishedState = session.copy(finished = true)
            _quizSession.value = finishedState
            viewModelScope.launch {
                repository.completeQuiz(
                    userId = currentUserId,
                    quizType = session.quizType,
                    scorePercent = scorePercent,
                    correctCount = session.correctCount,
                    totalQuestions = total,
                    targetedPhraseIds = session.questions.map { it.phraseId },
                    wrongPhraseIds = session.wrongPhraseIds,
                )
            }
        } else {
            _quizSession.value = session.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
            )
        }
    }

    fun closeQuizSession() {
        _quizSession.value = null
    }

    fun recordMissionStep(mission: SurvivalMission, stepCompletedCount: Int) {
        viewModelScope.launch {
            repository.saveMissionStepProgress(
                userId = currentUserId,
                missionId = mission.id,
                completedSteps = stepCompletedCount,
                totalSteps = mission.steps.size,
                xpReward = mission.xpReward,
            )
        }
    }

    fun recordWrongMissionAttempt(expectedHangul: String) {
        val matched = allPhrases.value.firstOrNull { it.hangul == expectedHangul }
        if (matched != null) {
            viewModelScope.launch {
                repository.recordMistake(currentUserId, matched)
            }
        }
    }

    fun evaluateMissionVoice(spokenKorean: String, expectedKorean: String, scenarioTitle: String) {
        viewModelScope.launch {
            _isEvaluatingSpeech.value = true
            _speechEvalResult.value = null
            if (!isOnline.value) {
                val simpleMatch = spokenKorean.replace(" ", "").contains(expectedKorean.take(3).replace(" ", ""))
                _speechEvalResult.value = SpeechEvalResult(
                    accuracyScore = if (simpleMatch) 88 else 72,
                    feedbackEnglish = "Offline voice check cached for cloud sync.",
                    feedbackBengali = "অফলাইন মোডে সংরক্ষিত হয়েছে; নেট ফিরে এলে সিঙ্ক হবে।",
                    passed = true,
                )
                _isEvaluatingSpeech.value = false
                return@launch
            }
            val result = geminiRepo.evaluateMissionSpeech(spokenKorean, expectedKorean, scenarioTitle)
            result.onSuccess { eval ->
                _speechEvalResult.value = eval
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Voice evaluation unavailable."
            }
            _isEvaluatingSpeech.value = false
        }
    }

    fun clearSpeechEval() {
        _speechEvalResult.value = null
    }

    fun toggleSocialMode(mode: SocialMode) {
        _socialMode.value = mode
    }

    fun decodeCustomSocialPhrase(input: String) {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _isDecodingPhrase.value = true
            val res = geminiRepo.decodeSocialPhrase(trimmed)
            res.onSuccess { decoded ->
                _aiDecodedResult.value = decoded
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Unable to decode phrase right now."
            }
            _isDecodingPhrase.value = false
        }
    }

    fun updateTutorScenario(scenario: String) {
        _tutorScenario.value = scenario
    }

    fun sendTutorMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        val userMsg = AiChatMessage(
            id = "user_${System.currentTimeMillis()}",
            isUser = true,
            koreanText = trimmed,
            bufferedOffline = !isOnline.value,
        )
        _tutorMessages.value = _tutorMessages.value + userMsg

        if (!isOnline.value) {
            bufferedOfflineMessages.add(trimmed)
            _statusBanner.value = "Network re-connecting… message buffered"
            _aiTutorState.value = AiTutorUiState.Error("Offline: Message buffered and will send automatically when connected.")
            return
        }

        viewModelScope.launch {
            _aiTutorState.value = AiTutorUiState.Loading
            val res = geminiRepo.sendTutorMessage(
                userMessage = trimmed,
                scenarioContext = _tutorScenario.value,
                history = _tutorMessages.value,
            )
            res.onSuccess { reply ->
                _tutorMessages.value = _tutorMessages.value + reply
                _aiTutorState.value = AiTutorUiState.Idle
            }.onFailure { err ->
                _aiTutorState.value = AiTutorUiState.Error(err.localizedMessage ?: "AI Tutor request failed.")
            }
        }
    }

    fun selectLiveVoiceOption(option: LiveVoiceOption) {
        liveVoiceManager.selectVoice(option)
    }

    fun startLiveVoiceConversation() {
        if (!isOnline.value) {
            _statusBanner.value = "Internet connection required for real-time Gemini Live voice."
            return
        }
        audioHelper.stopListening()
        liveVoiceManager.startLiveConversation(
            scenario = _tutorScenario.value,
            nativeLanguage = profile.value.nativeLanguage,
        )
    }

    fun stopLiveVoiceConversation() {
        liveVoiceManager.stopLiveConversation()
    }

    fun sendLiveQuickPrompt(prompt: String) {
        liveVoiceManager.sendQuickPrompt(prompt)
    }

    fun clearLiveTranscripts() {
        liveVoiceManager.clearTranscripts()
    }

    fun suggestCustomWord(
        rawQuery: String,
        hangulOverride: String,
        englishOverride: String,
        bengaliOverride: String,
        category: String,
    ) {
        viewModelScope.launch {
            if (hangulOverride.isNotBlank() && englishOverride.isNotBlank() && bengaliOverride.isNotBlank()) {
                repository.addSuggestedPhrase(
                    userId = currentUserId,
                    hangul = hangulOverride,
                    romanization = "",
                    english = englishOverride,
                    bengali = bengaliOverride,
                    category = category,
                )
                _statusBanner.value = "Added '$hangulOverride' to Dictionary & Flashcards!"
            } else if (isOnline.value && rawQuery.isNotBlank()) {
                val res = geminiRepo.translateSuggestedWord(rawQuery)
                res.onSuccess { map ->
                    repository.addSuggestedPhrase(
                        userId = currentUserId,
                        hangul = map["hangul"].orEmpty().ifBlank { rawQuery },
                        romanization = map["romanization"].orEmpty(),
                        english = map["english"].orEmpty().ifBlank { rawQuery },
                        bengali = map["bengali"].orEmpty().ifBlank { rawQuery },
                        category = category,
                    )
                    _statusBanner.value = "AI translated & saved '${map["hangul"]}'!"
                }.onFailure {
                    _statusBanner.value = "Could not auto-translate. Fill all 3 fields manually."
                }
            } else if (!isOnline.value && rawQuery.isNotBlank()) {
                _statusBanner.value = "Offline — please fill Korean, English & Bengali fields manually."
            } else {
                _statusBanner.value = "Enter a phrase or fill Korean, English & Bengali fields."
            }
        }
    }

    fun updateLanguage(language: NativeLanguage) {
        viewModelScope.launch { repository.updateLanguagePreference(currentUserId, language) }
    }

    fun updateDailyGoal(goalXp: Int) {
        viewModelScope.launch { repository.updateDailyGoal(currentUserId, goalXp) }
    }

    fun toggleBiometricLock(enabled: Boolean) {
        viewModelScope.launch { repository.updateBiometricEnabled(currentUserId, enabled) }
    }

    fun toggleReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateReminderEnabled(currentUserId, enabled)
            if (enabled) {
                StreakReminderScheduler.schedule24HourReminder(appContext)
            } else {
                StreakReminderScheduler.cancelReminder(appContext)
            }
        }
    }

    fun sendTestStreakNotification() {
        StreakReminderScheduler.sendImmediatePreviewReminder(appContext)
        _statusBanner.value = "Daily streak reminder notification triggered!"
    }

    fun forceManualSync() {
        viewModelScope.launch {
            if (currentUserId == HangulMateRepository.GUEST_USER_ID) {
                _statusBanner.value = "Guest mode saves offline locally. Sign in with Google in Settings to sync cloud!"
                return@launch
            }
            repository.flushPendingSyncQueue(currentUserId)
            _statusBanner.value = if (isOnline.value) "Synced with Cloud Firestore" else "Offline — changes safely cached locally"
        }
    }

    suspend fun clearLocalBeforeSignOut() {
        repository.clearLocalUserCache()
    }

    override fun onCleared() {
        super.onCleared()
        liveVoiceManager.stopLiveConversation()
        audioHelper.shutdown()
    }

    companion object {
        fun factory(
            context: Context,
            userId: String,
            displayName: String,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val appCtx = context.applicationContext
                return MainViewModel(
                    appContext = appCtx,
                    currentUserId = userId,
                    initialDisplayName = displayName,
                    repository = HangulMateRepository(appCtx),
                    geminiRepo = GeminiTutorRepository(),
                    adminRepository = AdminRepository(appCtx),
                    audioHelper = AudioHelper(appCtx),
                ) as T
            }
        }
    }
}
