package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HangulMateDao {

    @Query("SELECT * FROM cached_phrases ORDER BY isCustom DESC, category ASC, isSentence ASC, id ASC")
    fun observeAllPhrases(): Flow<List<CachedPhraseEntity>>

    @Query("SELECT COUNT(*) FROM cached_phrases")
    suspend fun getPhraseCount(): Int

    @Query("SELECT COUNT(*) FROM cached_phrases WHERE isCustom = 0")
    suspend fun getBuiltInPhraseCount(): Int

    @Query("DELETE FROM cached_phrases WHERE isCustom = 0")
    suspend fun clearBuiltInPhrases()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhrases(phrases: List<CachedPhraseEntity>)

    @Query("SELECT * FROM cached_phrases WHERE id = :id LIMIT 1")
    suspend fun getPhraseById(id: String): CachedPhraseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhrase(phrase: CachedPhraseEntity)

    @Query("SELECT * FROM flashcard_progress")
    fun observeFlashcardProgress(): Flow<List<LocalFlashcardProgressEntity>>

    @Query("SELECT * FROM flashcard_progress WHERE phraseId = :phraseId LIMIT 1")
    suspend fun getFlashcardProgress(phraseId: String): LocalFlashcardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFlashcardProgress(progress: LocalFlashcardProgressEntity)

    @Query("SELECT * FROM mistakes ORDER BY resolved ASC, errorCount DESC")
    fun observeMistakes(): Flow<List<LocalMistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE phraseId = :phraseId LIMIT 1")
    suspend fun getMistakeByPhraseId(phraseId: String): LocalMistakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: LocalMistakeEntity)

    @Query("SELECT * FROM mission_progress")
    fun observeMissionProgress(): Flow<List<LocalMissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId LIMIT 1")
    suspend fun getMissionProgress(missionId: String): LocalMissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissionProgress(progress: LocalMissionProgressEntity)

    @Query("SELECT * FROM pending_sync_queue ORDER BY queueId ASC")
    fun observePendingSync(): Flow<List<PendingSyncEntity>>

    @Query("SELECT * FROM pending_sync_queue ORDER BY queueId ASC")
    suspend fun getAllPendingSync(): List<PendingSyncEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSync(item: PendingSyncEntity)

    @Query("DELETE FROM pending_sync_queue WHERE queueId = :queueId")
    suspend fun deletePendingSync(queueId: Long)

    @Query("DELETE FROM flashcard_progress")
    suspend fun clearFlashcardProgress()

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()

    @Query("DELETE FROM mission_progress")
    suspend fun clearMissionProgress()

    @Query("DELETE FROM pending_sync_queue")
    suspend fun clearPendingSync()
}
