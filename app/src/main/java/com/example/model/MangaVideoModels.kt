package com.example.model

import com.example.data.curriculum.CurriculumVisuals
import com.example.ui.components.SenseiMood

data class VideoScene(
    val stageIndex: Int, // Maps cleanly to LessonVideoCanvas stages 0..3
    val durationMs: Long,
    val badgeTitle: String,
    val shortTabTitle: String,
    val artTerm: String,
    val subtitle: String,
    val spokenScript: String,
    val mood: SenseiMood = SenseiMood.TALKING,
    val preferReferencePlate: Boolean = false,
    val referenceImageRes: Int? = null,
)

data class MangaVideoScript(
    val lessonId: String,
    val diagramType: DiagramType,
    val scenes: List<VideoScene>,
) {
    val totalDurationMs: Long get() = scenes.sumOf { it.durationMs }

    /** Maps global elapsed time to (sceneIndex, localProgress 0f..1f). */
    fun resolveAt(elapsedMs: Long): Pair<Int, Float> {
        var acc = 0L
        val clamped = elapsedMs.coerceIn(0L, totalDurationMs)
        scenes.forEachIndexed { idx, scene ->
            val next = acc + scene.durationMs
            if (clamped < next || idx == scenes.lastIndex) {
                val local = ((clamped - acc).toFloat() / scene.durationMs.toFloat()).coerceIn(0f, 1f)
                return idx to local
            }
            acc = next
        }
        return scenes.lastIndex to 1f
    }

    fun startMsOfScene(index: Int): Long =
        scenes.take(index.coerceIn(0, scenes.size)).sumOf { it.durationMs }
}

/**
 * Generates deep, structured 5-minute (05:00 exact / 300,000 ms) masterclass scripts for every lesson.
 * Alternates between live stroke-by-stroke Canvas playback and high-resolution textbook reference plates
 * while Animated Sensei Ren narrates smoothly across 6 focused studio chapters.
 */
object MangaVideoScripts {
    fun forLesson(lesson: Lesson): MangaVideoScript {
        val plates = CurriculumVisuals.platesFor(lesson)
        val plateAt: (Int) -> Int = { idx ->
            plates.getOrNull(idx % plates.size.coerceAtLeast(1))?.imageRes
                ?: CurriculumVisuals.primaryPlateFor(lesson)
        }
        val primaryPlate = plateAt(0)

        val sec0 = lesson.sections.getOrNull(0)
        val sec1 = lesson.sections.getOrNull(1) ?: sec0
        val sec2 = lesson.sections.getOrNull(2) ?: sec1
        val mist = lesson.sections.firstNotNullOfOrNull { it.commonMistake }
            ?: "التسرّع نحو التفاصيل والتحبير قبل تثبيت المسودة الهندسية الخفيفة."
        val tip = lesson.sections.firstNotNullOfOrNull { it.proTip }
            ?: "اقلب الورقة أو استخدم المرآة بعد كل مرحلة لاكتشاف أي خلل في التوازن فوراً."

        val (ch2Term, ch3Term, ch4Term) = termsFor(lesson.diagramType)

        val scenes = listOf(
            // 00:00 - 00:45 (45s): Intro with Pro Reference Plate
            VideoScene(
                stageIndex = 0,
                durationMs = 45_000L,
                badgeTitle = "الفصل 1: مقدمة الدرس",
                shortTabTitle = "مقدمة",
                artTerm = "導入 • Intro",
                subtitle = lesson.summary,
                spokenScript = "مرحباً بك في استوديو مانجا سينسي! في هذا الدرس الكامل الممتد لخمس دقائق سنتقن معاً موضوع ${lesson.title}. ${lesson.senseiIntro} راقب اللوحة التوضيحية أمامك، خذ ورقتك وقلمك الأزرق، وركّز معي خطوة بخطوة حتى تحصل على نتيجة بمستوى رسّامي اليابان المحترفين.",
                mood = SenseiMood.EXCITED,
                preferReferencePlate = true,
                referenceImageRes = primaryPlate,
            ),
            // 00:45 - 01:35 (50s): Construction in Blue Pencil (Canvas)
            VideoScene(
                stageIndex = 0,
                durationMs = 50_000L,
                badgeTitle = "الفصل 2: البناء الهندسي",
                shortTabTitle = "بناء",
                artTerm = ch2Term,
                subtitle = sec0?.heading ?: "نبدأ دائماً بالمسودة الزرقاء الخفيفة قبل أي تفاصيل.",
                spokenScript = "الآن نبدأ الفصل الثاني: البناء الهندسي والمسودة الزرقاء. ${sec0?.content.orEmpty()} لاحظ في الرسم المتحرك كيف نضع الخطوط التوجيهية الزرقاء بخفة وبدون ضغط قوي على الورقة؛ فالمسودة ليست لتبدو جميلة، بل لحساب الكتل والأبعاد بثقة كاملة قبل التحبير.",
                mood = SenseiMood.POINTING,
                preferReferencePlate = false,
                referenceImageRes = plateAt(1),
            ),
            // 01:35 - 02:30 (55s): Proportions & Axes (Canvas)
            VideoScene(
                stageIndex = 1,
                durationMs = 55_000L,
                badgeTitle = "الفصل 3: النسب والمحاور",
                shortTabTitle = "نسب",
                artTerm = ch3Term,
                subtitle = sec1?.heading ?: "نثبّت المحاور الحمراء للاتجاه والتوازن الدقيق.",
                spokenScript = "ننتقل للفصل الثالث: النسب والمحاور السرية. ${sec1?.content.orEmpty()} ركّز جيداً على الخطوط الحمراء الإرشادية التي تظهر أمامك الآن؛ هذه المحاور هي السر الذي يفصل بين الرسم العشوائي والرسم المتوازن ثلاثي الأبعاد. تحقّق من المسافات ببطء قبل الانتقال إلى مرحلة الحبر.",
                mood = SenseiMood.TALKING,
                preferReferencePlate = false,
                referenceImageRes = plateAt(2),
            ),
            // 02:30 - 03:20 (50s): G-Pen Inking & Line Weight (Canvas)
            VideoScene(
                stageIndex = 2,
                durationMs = 50_000L,
                badgeTitle = "الفصل 4: التحبير و G-Pen",
                shortTabTitle = "تحبير",
                artTerm = ch4Term,
                subtitle = "ضربة واثقة من الكتف: سميك في الظل ورفيع في الضوء.",
                spokenScript = "حان وقت الفصل الرابع: التحبير الاحترافي بقلم جي بين. ${sec2?.content.orEmpty()} لاحظ كيف يتحرك سنّ القلم بسلاسة؛ اضغط بلطف في مناطق الظل والانحناءات القريبة من الكاميرا، ثم ارفع يدك بسرعة لتنتهي الخطوط بطرف حاد ونظيف. لا تعد رسم الخط نفسه مرات قصيرة متقطعة، بل اسحبه بثقة من حركة المرفق والكتف.",
                mood = SenseiMood.POINTING,
                preferReferencePlate = false,
                referenceImageRes = plateAt(3),
            ),
            // 03:20 - 04:10 (50s): Common Mistakes & Pro Correction (Reference Plate!)
            VideoScene(
                stageIndex = 2,
                durationMs = 50_000L,
                badgeTitle = "الفصل 5: الأخطاء وتصحيحها",
                shortTabTitle = "تصحيح",
                artTerm = "添削 • Critique",
                subtitle = "خطأ شائع: $mist",
                spokenScript = "في الفصل الخامس نتوقف عند أهم الأخطاء الشائعة التي يقع فيها المبتدئون وكيف تصحّحها كمحترف. الخطأ الأبرز في هذا الدرس هو: $mist والحل العملي السريع من الاستوديو: $tip راجع اللوحة المرجعية المكبّرة أمامك وقارنها بمحاولتك الحالية قبل المتابعة.",
                mood = SenseiMood.THINKING,
                preferReferencePlate = true,
                referenceImageRes = plateAt(4),
            ),
            // 04:10 - 05:00 (50s): Final Polish, Japanese Finishing & Assignment (Reference Plate!)
            VideoScene(
                stageIndex = 3,
                durationMs = 50_000L,
                badgeTitle = "الفصل 6: اللمسات والواجب",
                shortTabTitle = "الواجب",
                artTerm = "仕上げ • Final",
                subtitle = "واجبك العملي: ${lesson.assignment.title}",
                spokenScript = "وأخيراً الفصل السادس: اللمسات النهائية وواجبك التطبيقي! أضف تباين السواد في الظلال القوية ونظّف الخطوط الزائدة لتحصل على لوحة مانجا جاهزة للنشر. الآن دورك للتطبيق العملي: ${lesson.assignment.title}. ${lesson.assignment.description} بعد الانتهاء، التقط صورة لرسمتك أو ارسمها داخل لوحة جي بين وأرسلها لي في المصحّح الذكي لأراجعها معك!",
                mood = SenseiMood.EXCITED,
                preferReferencePlate = true,
                referenceImageRes = plates.lastOrNull()?.imageRes ?: primaryPlate,
            ),
        )

        return MangaVideoScript(
            lessonId = lesson.id,
            diagramType = lesson.diagramType,
            scenes = scenes,
        )
    }

    private fun termsFor(type: DiagramType): Triple<String, String, String> = when (type) {
        DiagramType.LINE_WEIGHT -> Triple("下書き • Blue Base", "強弱 • Pressure", "線幅 • G-Pen Ink")
        DiagramType.ONE_POINT_PERSPECTIVE -> Triple("地平線 • Horizon", "等間隔 • X-Division", "一点透視 • Final Ink")
        DiagramType.TWO_POINT_PERSPECTIVE -> Triple("二点透視 • LVP/RVP", "配置 • Window Line", "奥行き • Street Ink")
        DiagramType.THREE_POINT_PERSPECTIVE -> Triple("三点透視 • Zenith", "見上げ • Low Angle", "迫力 • Hero Tower")
        DiagramType.LOOMIS_HEAD -> Triple("球体 • Loomis Ball", "十字線 • Face Cross", "輪郭 • Jaw & Line")
        DiagramType.MANGA_EYES -> Triple("眼球 • Eyeball", "瞳 • Iris & Brow", "まつ毛 • Highlights")
        DiagramType.BODY_PROPORTIONS -> Triple("頭身 • 7-Head Grid", "箱体 • Torso Box", "素体 • Mannequin")
        DiagramType.LINE_OF_ACTION -> Triple("重心線 • S-Curve", "勢い • Force Axis", "動感 • Action Ink")
        DiagramType.HAIR_FLOW -> Triple("つむじ • Hair Crown", "ボリューム • Volume", "毛束 • Ink Locks")
        DiagramType.CLOTHING_FOLDS -> Triple("支点 • Anchor Dots", "重力 • Gravity Line", "シワ • Cloth Ink")
        DiagramType.BACKGROUNDS_INTERIOR -> Triple("背景 • Horizon", "三層 • 3 Layers", "光影 • Depth Ink")
        DiagramType.PANEL_LAYOUT -> Triple("断ち切り • Trim", "視線誘導 • Eye Flow", "コマ割り • Final")
    }
}
