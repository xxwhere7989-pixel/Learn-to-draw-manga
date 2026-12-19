package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.data.ai.AiRepository
import com.example.data.curriculum.MangaCurriculum
import com.example.data.local.BootcampDayEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CritiqueSubmissionEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MangaDao
import com.example.data.local.PracticeLogEntity
import com.example.model.ChatMessage
import com.example.model.CritiqueIssue
import com.example.model.CritiqueReport
import com.example.model.IssueSeverity
import com.example.model.Lesson
import com.example.model.SavedCritique
import com.example.model.SkillScores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MangaRepository(
    private val context: Context,
    private val dao: MangaDao,
    val aiRepository: AiRepository,
) {
    val lessonProgress: Flow<Map<String, LessonProgressEntity>> =
        dao.observeLessonProgress().map { list -> list.associateBy { it.lessonId } }

    val savedCritiques: Flow<List<SavedCritique>> =
        dao.observeCritiques().map { list -> list.map { it.toDomain() } }

    val chatMessages: Flow<List<ChatMessage>> =
        dao.observeChatMessages().map { list ->
            list.map {
                ChatMessage(
                    id = it.id,
                    isFromUser = it.isFromUser,
                    text = it.text,
                    isSampleDemo = it.isSampleDemo,
                    imageResKey = it.imageResKey,
                    imageCaption = it.imageCaption,
                    diagramTypeName = it.diagramTypeName,
                    relatedLessonId = it.relatedLessonId,
                    timestamp = it.timestamp,
                )
            }
        }

    val practiceLogs: Flow<List<PracticeLogEntity>> = dao.observePracticeLogs()

    val bootcampDays: Flow<Map<Int, Boolean>> =
        dao.observeBootcampDays().map { list -> list.associate { it.dayNumber to it.isCompleted } }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun logPractice(
        category: String,
        title: String,
        minutesSpent: Int,
        xpEarned: Int,
    ) {
        dao.insertPracticeLog(
            PracticeLogEntity(
                dateKey = todayKey(),
                category = category,
                title = title,
                minutesSpent = minutesSpent.coerceAtLeast(1),
                xpEarned = xpEarned.coerceAtLeast(0),
            )
        )
    }

    suspend fun toggleBootcampDay(dayNumber: Int, completed: Boolean) {
        dao.upsertBootcampDay(
            BootcampDayEntity(
                dayNumber = dayNumber,
                isCompleted = completed,
                completedAt = if (completed) System.currentTimeMillis() else 0L,
            )
        )
        if (completed) {
            logPractice(
                category = "bootcamp",
                title = "اليوم $dayNumber من مخيم الـ 30 يوماً",
                minutesSpent = 20,
                xpEarned = 50,
            )
        }
    }

    suspend fun toggleLessonCompletion(lesson: Lesson, completed: Boolean) {
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lesson.id,
                isCompleted = completed,
                earnedXp = if (completed) lesson.difficulty.xpReward else 0,
                completedAt = if (completed) System.currentTimeMillis() else 0L,
            )
        )
        if (completed) {
            logPractice(
                category = "lesson",
                title = lesson.title,
                minutesSpent = lesson.durationMinutes,
                xpEarned = lesson.difficulty.xpReward,
            )
        }
    }

    suspend fun copyPickedImageToInternalStorage(sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val drawingsDir = File(context.filesDir, "drawings").apply { mkdirs() }
                val destFile = File(drawingsDir, "manga_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: error("تعذّر قراءة الصورة المختارة.")
                destFile.absolutePath
            }
        }

    suspend fun saveBitmapToInternalStorage(bitmap: Bitmap): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val drawingsDir = File(context.filesDir, "drawings").apply { mkdirs() }
                val destFile = File(drawingsDir, "sketch_${System.currentTimeMillis()}.png")
                FileOutputStream(destFile).use { output ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, output)
                }
                destFile.absolutePath
            }
        }

    suspend fun evaluateAndSaveDrawing(
        imagePath: String,
        lesson: Lesson?,
        studentNote: String,
    ): Result<SavedCritique> {
        val result = aiRepository.evaluateDrawing(imagePath, lesson, studentNote)
        return result.map { report ->
            val entity = CritiqueSubmissionEntity(
                lessonId = lesson?.id,
                lessonTitle = lesson?.title ?: "تمرين مانجا حر",
                imagePath = imagePath,
                studentNote = studentNote.trim(),
                reportJson = report.toJsonString(),
                overallScore = report.overallScore,
                createdAt = System.currentTimeMillis(),
            )
            val id = dao.insertCritique(entity)
            SavedCritique(
                id = id,
                lessonId = entity.lessonId,
                lessonTitle = entity.lessonTitle,
                imagePath = entity.imagePath,
                studentNote = entity.studentNote,
                report = report,
                createdAt = entity.createdAt,
            )
        }
    }

    suspend fun deleteCritique(critique: SavedCritique) = withContext(Dispatchers.IO) {
        dao.deleteCritique(critique.id)
        runCatching { File(critique.imagePath).delete() }
    }

    suspend fun sendSenseiMessage(
        history: List<ChatMessage>,
        userText: String,
    ): Result<Unit> {
        val clean = userText.trim()
        if (clean.isEmpty()) return Result.success(Unit)
        dao.insertChatMessage(
            ChatMessageEntity(
                isFromUser = true,
                text = clean,
                isSampleDemo = false,
            )
        )
        return aiRepository.replyToStudent(history, clean).map { reply ->
            dao.insertChatMessage(
                ChatMessageEntity(
                    isFromUser = false,
                    text = reply.text,
                    isSampleDemo = !aiRepository.isLiveAiEnabled,
                    imageResKey = reply.imageResKey,
                    imageCaption = reply.imageCaption,
                    diagramTypeName = reply.diagramTypeName,
                    relatedLessonId = reply.relatedLessonId,
                )
            )
            Unit
        }
    }

    suspend fun clearChat() {
        dao.clearChatHistory()
    }

    suspend fun ensureWelcomeMessage() {
        // Welcome message is handled gracefully in UI when chat is empty.
    }

    fun allLessons(): List<Lesson> = MangaCurriculum.allLessons

    private fun CritiqueReport.toJsonString(): String {
        val obj = JSONObject()
        obj.put("overallScore", overallScore)
        obj.put("grade", grade)
        obj.put("summary", summary)
        obj.put("spokenFeedback", spokenFeedback)
        obj.put("isSampleDemo", isSampleDemo)
        obj.put("strengths", JSONArray(strengths))
        obj.put("nextDrills", JSONArray(nextDrills))
        obj.put(
            "skills",
            JSONObject().apply {
                put("proportions", skills.proportions)
                put("perspective", skills.perspective)
                put("lineQuality", skills.lineQuality)
                put("dynamics", skills.dynamics)
                put("shading", skills.shading)
            }
        )
        obj.put(
            "issues",
            JSONArray().apply {
                issues.forEach { issue ->
                    put(
                        JSONObject().apply {
                            put("index", issue.index)
                            put("title", issue.title)
                            put("explanation", issue.explanation)
                            put("fixStep", issue.fixStep)
                            put("severity", issue.severity.name)
                            put("xFraction", issue.xFraction.toDouble())
                            put("yFraction", issue.yFraction.toDouble())
                        }
                    )
                }
            }
        )
        return obj.toString()
    }

    private fun CritiqueSubmissionEntity.toDomain(): SavedCritique {
        val report = runCatching {
            val obj = JSONObject(reportJson)
            val strengthsArr = obj.optJSONArray("strengths") ?: JSONArray()
            val drillsArr = obj.optJSONArray("nextDrills") ?: JSONArray()
            val issuesArr = obj.optJSONArray("issues") ?: JSONArray()
            val skillsObj = obj.optJSONObject("skills") ?: JSONObject()

            val issues = (0 until issuesArr.length()).map { i ->
                val item = issuesArr.getJSONObject(i)
                val sevName = item.optString("severity", IssueSeverity.MEDIUM.name)
                val severity = IssueSeverity.entries.firstOrNull { it.name == sevName }
                    ?: IssueSeverity.MEDIUM
                CritiqueIssue(
                    index = item.optInt("index", i + 1),
                    title = item.optString("title"),
                    explanation = item.optString("explanation"),
                    fixStep = item.optString("fixStep"),
                    severity = severity,
                    xFraction = item.optDouble("xFraction", 0.5).toFloat().coerceIn(0.08f, 0.92f),
                    yFraction = item.optDouble("yFraction", 0.5).toFloat().coerceIn(0.08f, 0.92f),
                )
            }

            CritiqueReport(
                overallScore = obj.optInt("overallScore", overallScore),
                grade = obj.optString("grade", "B"),
                summary = obj.optString("summary"),
                spokenFeedback = obj.optString("spokenFeedback"),
                strengths = (0 until strengthsArr.length()).map { strengthsArr.getString(it) },
                issues = issues,
                nextDrills = (0 until drillsArr.length()).map { drillsArr.getString(it) },
                skills = SkillScores(
                    proportions = skillsObj.optInt("proportions", overallScore),
                    perspective = skillsObj.optInt("perspective", overallScore),
                    lineQuality = skillsObj.optInt("lineQuality", overallScore),
                    dynamics = skillsObj.optInt("dynamics", overallScore),
                    shading = skillsObj.optInt("shading", overallScore),
                ),
                isSampleDemo = obj.optBoolean("isSampleDemo", true),
            )
        }.getOrElse {
            CritiqueReport(
                overallScore = overallScore,
                grade = "B",
                summary = "تقرير محفوظ.",
                spokenFeedback = "",
                strengths = emptyList(),
                issues = emptyList(),
                nextDrills = emptyList(),
                skills = SkillScores(overallScore, overallScore, overallScore, overallScore, overallScore),
                isSampleDemo = true,
            )
        }

        return SavedCritique(
            id = id,
            lessonId = lessonId,
            lessonTitle = lessonTitle,
            imagePath = imagePath,
            studentNote = studentNote,
            report = report,
            createdAt = createdAt,
        )
    }
}
