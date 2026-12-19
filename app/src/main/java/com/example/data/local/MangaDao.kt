package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MangaDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entry: LessonProgressEntity)

    @Query("SELECT * FROM critique_submissions ORDER BY createdAt DESC")
    fun observeCritiques(): Flow<List<CritiqueSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCritique(submission: CritiqueSubmissionEntity): Long

    @Query("DELETE FROM critique_submissions WHERE id = :id")
    suspend fun deleteCritique(id: Long)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearChatHistory()

    @Query("SELECT * FROM practice_logs ORDER BY createdAt DESC")
    fun observePracticeLogs(): Flow<List<PracticeLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticeLog(log: PracticeLogEntity): Long

    @Query("SELECT * FROM bootcamp_days")
    fun observeBootcampDays(): Flow<List<BootcampDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBootcampDay(day: BootcampDayEntity)
}
