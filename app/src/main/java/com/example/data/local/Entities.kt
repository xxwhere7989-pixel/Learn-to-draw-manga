package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val isCompleted: Boolean,
    val earnedXp: Int,
    val completedAt: Long,
)

@Entity(tableName = "critique_submissions")
data class CritiqueSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: String?,
    val lessonTitle: String,
    val imagePath: String,
    val studentNote: String,
    val reportJson: String,
    val overallScore: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isFromUser: Boolean,
    val text: String,
    val isSampleDemo: Boolean,
    val imageResKey: String? = null,
    val imageCaption: String? = null,
    val diagramTypeName: String? = null,
    val relatedLessonId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "practice_logs")
data class PracticeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String, // yyyy-MM-dd
    val category: String, // lesson | gesture | sketch | storyboard | critique
    val title: String,
    val minutesSpent: Int,
    val xpEarned: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bootcamp_days")
data class BootcampDayEntity(
    @PrimaryKey val dayNumber: Int,
    val isCompleted: Boolean,
    val completedAt: Long,
)
