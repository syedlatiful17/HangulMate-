package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreAdminUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Admin",
    val role: String = "ADMIN",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Scholar",
    val role: String = "USER",
    val accountStatus: String = "ACTIVE",
    val nativeLanguage: String = "BN",
    val xpPoints: Long = 0L,
    val dailyStreak: Long = 1L,
    val dailyGoalXp: Long = 100L,
    val lastStudyDayKst: String = "",
    val dnaScore: Long = 100L,
    val biometricEnabled: Boolean = false,
    val reminderEnabled: Boolean = true,
    val completedMissionsCount: Long = 0L,
    val masteredFlashcardsCount: Long = 0L,
    val quizzesCompletedCount: Long = 0L,
    @ServerTimestamp val registrationDate: Timestamp? = null,
    @ServerTimestamp val lastLoginAt: Timestamp? = null,
    @ServerTimestamp val lastActivityAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreFlashcardProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phraseId: String = "",
    val repetitions: Long = 0L,
    val intervalDays: Long = 0L,
    val easeFactor: Double = 2.5,
    val lastRating: String = "NEW",
    val nextReviewEpochMs: Long = 0L,
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreMistakeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phraseId: String = "",
    val hangul: String = "",
    val english: String = "",
    val bengali: String = "",
    val category: String = "SURVIVAL",
    val errorCount: Long = 1L,
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreMissionProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val missionId: String = "",
    val completedSteps: Long = 0L,
    val totalSteps: Long = 1L,
    val completed: Boolean = false,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreQuizResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizType: String = "DAILY_ARENA",
    val scorePercent: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreSuggestedPhrase(
    @DocumentId val id: String = "",
    val userId: String = "",
    val hangul: String = "",
    val romanization: String = "",
    val english: String = "",
    val bengali: String = "",
    val category: String = "Custom",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
