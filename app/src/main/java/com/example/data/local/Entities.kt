package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_phrases")
data class CachedPhraseEntity(
    @PrimaryKey val id: String,
    val hangul: String,
    val casualHangul: String,
    val romanization: String,
    val english: String,
    val bengali: String,
    val category: String,
    val mistakeCategory: String,
    val etiquetteNote: String,
    val isCustom: Boolean = false,
    val isSentence: Boolean = false,
)

@Entity(tableName = "flashcard_progress")
data class LocalFlashcardProgressEntity(
    @PrimaryKey val phraseId: String,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    val lastRating: String,
    val nextReviewEpochMs: Long,
    val mastered: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "mistakes")
data class LocalMistakeEntity(
    @PrimaryKey val phraseId: String,
    val hangul: String,
    val english: String,
    val bengali: String,
    val category: String,
    val errorCount: Int,
    val resolved: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "mission_progress")
data class LocalMissionProgressEntity(
    @PrimaryKey val missionId: String,
    val completedSteps: Int,
    val totalSteps: Int,
    val completed: Boolean,
    val xpEarned: Int,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "pending_sync_queue")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val queueId: Long = 0L,
    val entityType: String,
    val entityId: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
)
