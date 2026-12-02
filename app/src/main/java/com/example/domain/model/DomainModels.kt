package com.example.domain.model

enum class NativeLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    BN("BN", "বাংলা (Bengali)");

    companion object {
        fun fromCode(code: String): NativeLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class MistakeCategory(val code: String, val title: String, val bengaliTitle: String) {
    HONORIFICS("HONORIFICS", "Honorifics (존댓말)", "সম্মানসূচক ভাষা"),
    PARTICLES("PARTICLES", "Particles (조사)", "ব্যাকরণ পার্টিকেল"),
    SURVIVAL("SURVIVAL", "Survival Vocab", "দৈনন্দিন শব্দ"),
    NUMBERS("NUMBERS", "Numbers & Money", "সংখ্যা ও টাকা");

    companion object {
        fun fromCode(code: String): MistakeCategory =
            entries.firstOrNull { it.code == code } ?: SURVIVAL
    }
}

enum class SrsRating(val code: String, val label: String) {
    NEW("NEW", "New"),
    HARD("HARD", "Hard"),
    GOOD("GOOD", "Good"),
    EASY("EASY", "Easy");

    companion object {
        fun fromCode(code: String): SrsRating =
            entries.firstOrNull { it.code == code } ?: NEW
    }
}

enum class SocialMode(val label: String, val hangulTag: String) {
    FORMAL("Campus Formal", "존댓말"),
    CASUAL("Casual Friends", "반말")
}

data class SurvivalPhrase(
    val id: String,
    val hangul: String,
    val casualHangul: String,
    val romanization: String,
    val english: String,
    val bengali: String,
    val category: String,
    val mistakeCategory: MistakeCategory,
    val etiquetteNote: String,
    val isCustom: Boolean = false,
    val isSentence: Boolean = false,
)

data class FlashcardProgressState(
    val phraseId: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val lastRating: SrsRating = SrsRating.NEW,
    val nextReviewEpochMs: Long = 0L,
    val mastered: Boolean = false,
)

data class FlashcardItem(
    val phrase: SurvivalPhrase,
    val progress: FlashcardProgressState,
)

data class MistakeItem(
    val id: String,
    val phraseId: String,
    val hangul: String,
    val english: String,
    val bengali: String,
    val category: MistakeCategory,
    val errorCount: Int,
    val resolved: Boolean,
)

data class MissionStep(
    val stepIndex: Int,
    val npcRole: String,
    val npcHangul: String,
    val npcRomanization: String,
    val npcEnglish: String,
    val npcBengali: String,
    val expectedHangul: String,
    val expectedRomanization: String,
    val expectedEnglish: String,
    val expectedBengali: String,
    val choices: List<MissionChoice>,
    val culturalTip: String,
)

data class MissionChoice(
    val hangul: String,
    val romanization: String,
    val english: String,
    val bengali: String,
    val isCorrect: Boolean,
    val feedback: String,
)

data class SurvivalMission(
    val id: String,
    val title: String,
    val koreanLocation: String,
    val subtitle: String,
    val bengaliSubtitle: String,
    val difficulty: String,
    val xpReward: Int,
    val steps: List<MissionStep>,
)

data class MissionProgressState(
    val missionId: String,
    val completedSteps: Int,
    val totalSteps: Int,
    val completed: Boolean,
    val xpEarned: Int,
)

data class EtiquetteTip(
    val id: String,
    val title: String,
    val koreanTerm: String,
    val summary: String,
    val bengaliSummary: String,
    val doList: List<String>,
    val avoidList: List<String>,
)

data class QuizQuestion(
    val id: String,
    val promptHangul: String,
    val promptSubtext: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val phraseId: String,
    val category: MistakeCategory,
    val englishMeaning: String,
    val bengaliMeaning: String,
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val koreanText: String,
    val romanization: String = "",
    val englishSubtitle: String = "",
    val bengaliSubtitle: String = "",
    val grammarTip: String = "",
    val quickReplies: List<String> = emptyList(),
    val bufferedOffline: Boolean = false,
)

data class AiDecodedResult(
    val formalKorean: String,
    val casualKorean: String,
    val romanizationFormal: String,
    val romanizationCasual: String,
    val englishMeaning: String,
    val bengaliMeaning: String,
    val etiquetteNote: String,
)

data class SpeechEvalResult(
    val accuracyScore: Int,
    val feedbackEnglish: String,
    val feedbackBengali: String,
    val passed: Boolean,
)

enum class UserRole(val code: String, val label: String) {
    USER("USER", "Learner"),
    ADMIN("ADMIN", "Admin");

    companion object {
        fun fromCode(code: String): UserRole =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: USER
    }
}

enum class AccountStatus(val code: String, val label: String) {
    ACTIVE("ACTIVE", "Active"),
    DEACTIVATED("DEACTIVATED", "Deactivated");

    companion object {
        fun fromCode(code: String): AccountStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

data class UserProfileData(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Scholar",
    val role: UserRole = UserRole.USER,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val nativeLanguage: NativeLanguage = NativeLanguage.BN,
    val xpPoints: Int = 0,
    val dailyStreak: Int = 1,
    val dailyGoalXp: Int = 100,
    val lastStudyDayKst: String = "",
    val dnaScore: Int = 100,
    val biometricEnabled: Boolean = false,
    val reminderEnabled: Boolean = true,
    val completedMissionsCount: Int = 0,
    val masteredFlashcardsCount: Int = 0,
    val quizzesCompletedCount: Int = 0,
    val registrationEpochMs: Long = 0L,
    val lastLoginEpochMs: Long = 0L,
    val lastActivityEpochMs: Long = 0L,
)

data class AdminQuizRecord(
    val id: String,
    val quizType: String,
    val scorePercent: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val xpEarned: Int,
    val createdEpochMs: Long,
)

data class AdminUserDetailBundle(
    val flashcards: List<FlashcardProgressState> = emptyList(),
    val missions: List<MissionProgressState> = emptyList(),
    val mistakes: List<MistakeItem> = emptyList(),
    val quizResults: List<AdminQuizRecord> = emptyList(),
    val suggestedPhrases: List<SurvivalPhrase> = emptyList(),
)

enum class SyncStatus {
    SYNCED,
    SYNCING,
    OFFLINE_CACHED,
    GUEST_LOCAL,
}

