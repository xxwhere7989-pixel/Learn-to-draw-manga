package com.example.model

enum class DiagramType {
    LINE_WEIGHT,
    ONE_POINT_PERSPECTIVE,
    TWO_POINT_PERSPECTIVE,
    THREE_POINT_PERSPECTIVE,
    LOOMIS_HEAD,
    MANGA_EYES,
    BODY_PROPORTIONS,
    LINE_OF_ACTION,
    HAIR_FLOW,
    CLOTHING_FOLDS,
    BACKGROUNDS_INTERIOR,
    PANEL_LAYOUT,
}

enum class DifficultyLevel(val arabicLabel: String, val xpReward: Int) {
    BEGINNER("مبتدئ", 100),
    INTERMEDIATE("متوسط", 160),
    ADVANCED("متقدّم", 220),
    MASTER("احترافي", 300),
}

enum class IssueSeverity(val arabicLabel: String) {
    HIGH("أولوية عالية"),
    MEDIUM("تحسين مهم"),
    LOW("لمسة إضافية"),
}

data class MangaModule(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val levelTag: String,
    val imageRes: Int? = null,
)

data class VisualPlate(
    val imageRes: Int,
    val caption: String,
)

data class LessonSection(
    val heading: String,
    val content: String,
    val proTip: String? = null,
    val commonMistake: String? = null,
    val illustrationRes: Int? = null,
    val illustrationCaption: String? = null,
)

data class Assignment(
    val title: String,
    val description: String,
    val estimatedMinutes: Int,
    val checklist: List<String>,
    val targetSkillFocus: String,
)

data class Lesson(
    val id: String,
    val moduleId: String,
    val orderInModule: Int,
    val title: String,
    val summary: String,
    val difficulty: DifficultyLevel,
    val durationMinutes: Int,
    val diagramType: DiagramType,
    val imageRes: Int? = null,
    val senseiIntro: String,
    val sections: List<LessonSection>,
    val assignment: Assignment,
    val galleryPlates: List<VisualPlate> = emptyList(),
)

data class CritiqueIssue(
    val index: Int,
    val title: String,
    val explanation: String,
    val fixStep: String,
    val severity: IssueSeverity,
    /** Normalized coordinates on the uploaded drawing (0f..1f). */
    val xFraction: Float,
    val yFraction: Float,
)

data class SkillScores(
    val proportions: Int,
    val perspective: Int,
    val lineQuality: Int,
    val dynamics: Int,
    val shading: Int,
)

data class CritiqueReport(
    val overallScore: Int,
    val grade: String,
    val summary: String,
    val spokenFeedback: String,
    val strengths: List<String>,
    val issues: List<CritiqueIssue>,
    val nextDrills: List<String>,
    val skills: SkillScores,
    val isSampleDemo: Boolean = true,
)

data class SavedCritique(
    val id: Long,
    val lessonId: String?,
    val lessonTitle: String,
    val imagePath: String,
    val studentNote: String,
    val report: CritiqueReport,
    val createdAt: Long,
)

data class ChatMessage(
    val id: Long = 0,
    val isFromUser: Boolean,
    val text: String,
    val isSampleDemo: Boolean = false,
    val imageResKey: String? = null,
    val imageCaption: String? = null,
    val diagramTypeName: String? = null,
    val relatedLessonId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

data class MangakaRank(
    val title: String,
    val japaneseKanji: String,
    val minXp: Int,
    val maxXp: Int,
    val badgeDescription: String,
)

val MangakaRanks = listOf(
    MangakaRank("مبتدئ القلم", "入門", 0, 299, "بدأت رحلتك مع الأساسيات والخطوط الواثقة."),
    MangakaRank("متدرب الاستوديو", "見習", 300, 699, "تفهم المنظور الأساسي وبناء الوجه بنسب متوازنة."),
    MangakaRank("رسّام مساعد", "助手", 700, 1299, "ترسم الأجسام والحركة والخلفيات بثقة ودقة."),
    MangakaRank("مانجاكا صاعد", "新鋭", 1300, 1999, "أعمالك جاهزة للتحبير والإخراج الاحترافي."),
    MangakaRank("مانجاكا محترف", "巨匠", 2000, 99999, "إتقان كامل لأسلوب المانجا اليابانية الأصيلة."),
)

fun rankForXp(xp: Int): MangakaRank =
    MangakaRanks.lastOrNull { xp >= it.minXp } ?: MangakaRanks.first()
