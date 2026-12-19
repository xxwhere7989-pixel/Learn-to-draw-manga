package com.example.data.ai

import com.example.model.ChatMessage
import com.example.model.CritiqueReport
import com.example.model.Lesson

data class SenseiReply(
    val text: String,
    val imageResKey: String? = null,
    val imageCaption: String? = null,
    val diagramTypeName: String? = null,
    val relatedLessonId: String? = null,
)

/**
 * Single seam for all AI critique and mentor chat calls.
 * Currently backed by [PlaceholderAiRepository] because Firebase setup was declined.
 * Enabling Firebase allows swapping this cleanly with a live Firebase AI Logic implementation.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun evaluateDrawing(
        imagePath: String,
        lesson: Lesson?,
        studentNote: String,
    ): Result<CritiqueReport>

    suspend fun replyToStudent(
        history: List<ChatMessage>,
        userMessage: String,
    ): Result<SenseiReply>
}
