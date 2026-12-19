package com.example.data.curriculum

import com.example.R
import com.example.model.DiagramType
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.VisualPlate

/**
 * Curated 13-plate Japanese manga artbook library mapped to every lesson topic AND
 * smart keyword-based matching so EVERY section and word inside a lesson displays
 * a diverse, closely matched high-resolution tutorial illustration.
 */
object CurriculumVisuals {

    fun primaryPlateFor(lesson: Lesson): Int = when (lesson.diagramType) {
        DiagramType.LINE_WEIGHT -> R.drawable.img_tutorial_line_control
        DiagramType.ONE_POINT_PERSPECTIVE -> R.drawable.img_tutorial_persp_1pt_room
        DiagramType.TWO_POINT_PERSPECTIVE -> R.drawable.img_lesson_perspective
        DiagramType.THREE_POINT_PERSPECTIVE -> R.drawable.img_tutorial_persp_3pt_city
        DiagramType.BACKGROUNDS_INTERIOR -> R.drawable.img_tutorial_persp_1pt_room
        DiagramType.LOOMIS_HEAD -> R.drawable.img_tutorial_head_angles
        DiagramType.MANGA_EYES -> R.drawable.img_tutorial_eyes_expressions
        DiagramType.BODY_PROPORTIONS -> R.drawable.img_tutorial_body_action
        DiagramType.LINE_OF_ACTION -> R.drawable.img_tutorial_body_action
        DiagramType.HAIR_FLOW -> R.drawable.img_tutorial_hair_clothes
        DiagramType.CLOTHING_FOLDS -> R.drawable.img_tutorial_clothing_shoes
        DiagramType.PANEL_LAYOUT -> R.drawable.img_tutorial_panels_inking
    }

    /** Returns 4–5 diverse unique plates per lesson for galleries and 5-minute video chapters. */
    fun platesFor(lesson: Lesson): List<VisualPlate> = when (lesson.diagramType) {
        DiagramType.LINE_WEIGHT -> listOf(
            VisualPlate(R.drawable.img_tutorial_line_control, "تمارين الإحماء وتباين ضغط قلم G-Pen ومقارنة الخط الواثق بالمتردد"),
            VisualPlate(R.drawable.img_studio_hero, "مكتب وأدوات التحبير اليابانية وتجهيز ورق المانجا"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "التحكم بكثافة التهشير المتقاطع (Kakeami) من 10٪ حتى السواد الكامل Beta"),
            VisualPlate(R.drawable.img_tutorial_hands_feet, "وضعية الإمساك الصحيحة بقلم G-Pen وتنويع سماكة الأصابع"),
            VisualPlate(R.drawable.img_tutorial_panels_inking, "فصل المقدمة والوسط والخلفية عبر سماكة الخط والـ Screentone"),
        )

        DiagramType.ONE_POINT_PERSPECTIVE -> listOf(
            VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "من شبكة منظور النقطة الواحدة الزرقاء إلى ممر مدرسة يابانية محبّر بالسكرينتون"),
            VisualPlate(R.drawable.img_lesson_perspective, "الانتقال من النقطة الواحدة إلى منظور النقطتين للشوارع اليابانية"),
            VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "استكشاف زوايا Aori و Fukan الدرامية فوق ناطحات السحاب"),
            VisualPlate(R.drawable.img_tutorial_panels_inking, "توظيف الخلفية الداخلية داخل بانلز المانجا بوضوح"),
        )

        DiagramType.TWO_POINT_PERSPECTIVE -> listOf(
            VisualPlate(R.drawable.img_lesson_perspective, "تحويل خطوط منظور النقطتين الزرقاء إلى شارع طوكيو حقيقي محبّر"),
            VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "تقسيم النوافذ والأبواب بالتساوي باستخدام الأقطار (X)"),
            VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "إضافة نقطة التلاشي الثالثة للحصول على لقطة مدينة شاهقة"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "تظليل الواجهات المتعامدة بالظل القاسي والتهشير لولادة الحجم"),
        )

        DiagramType.THREE_POINT_PERSPECTIVE -> listOf(
            VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "منظور النقاط الثلاث: زاوية Aori (للأعلى) و Fukan (للأسفل) بين ناطحات السحاب"),
            VisualPlate(R.drawable.img_lesson_perspective, "أساس نقطتي التلاشي الأفقيتين قبل إضافة نقطة السماء/الأرض"),
            VisualPlate(R.drawable.img_tutorial_head_angles, "مطابقة دوران رأس الشخصية مع زاوية كاميرا المشهد (Aori / Fukan)"),
            VisualPlate(R.drawable.img_tutorial_body_action, "توظيف المنظور الدرامي في وضعيات القفز والقتال الملحمية"),
        )

        DiagramType.BACKGROUNDS_INTERIOR -> listOf(
            VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "تحويل ممر المدرسة اليابانية من شبكة التخطيط إلى خلفية مكتملة بالإضاءة"),
            VisualPlate(R.drawable.img_lesson_perspective, "بناء تفاصيل النوافذ واللافتات المتناغمة مع نقطتي التلاشي"),
            VisualPlate(R.drawable.img_tutorial_line_control, "هرمية سماكة الخط: مقدمة سميكة، وسط متوسط، خلفية رفيعة"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "توزيع ضوء النوافذ والظلال والسكرينتون داخل الغرف"),
        )

        DiagramType.LOOMIS_HEAD -> listOf(
            VisualPlate(R.drawable.img_tutorial_head_angles, "دوران الرأس الخمس: أمامي، 3/4، جانبي، Aori سفلي، وFukan علوي"),
            VisualPlate(R.drawable.img_lesson_anatomy, "تفصيل كرة لوميس وقطع الجانبين ومحاور دوران الوجه"),
            VisualPlate(R.drawable.img_tutorial_eyes_expressions, "تثبيت العيون على قوس الجمجمة لصناعة 6 تعبيرات حيوية"),
            VisualPlate(R.drawable.img_tutorial_hair_clothes, "بناء حجم الشعر فوق حدود الجمجمة بدقة"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "إسقاط الظل الحاد Beta على نصف الوجه لعمق درامي"),
        )

        DiagramType.MANGA_EYES -> listOf(
            VisualPlate(R.drawable.img_tutorial_eyes_expressions, "6 تعبيرات مانجا كاملة من كرة العين الزرقاء حتى التحبير ولمعة الضوء"),
            VisualPlate(R.drawable.img_tutorial_head_angles, "انحناء وموقع العينين عبر زوايا الرأس الخمس"),
            VisualPlate(R.drawable.img_lesson_anatomy, "موضع العينين المتوازن داخل وجه لوميس بزاوية 3/4"),
            VisualPlate(R.drawable.img_tutorial_line_control, "ضربة الجفن العلوي السميكة والتلاشي الرفيع للرموش"),
        )

        DiagramType.BODY_PROPORTIONS -> listOf(
            VisualPlate(R.drawable.img_tutorial_body_action, "مقياس الـ 7 رؤوس مع صندوقي الصدر والحوض وتحويلها لوضعية قتالية"),
            VisualPlate(R.drawable.img_tutorial_hands_feet, "بناء الأيدي بـ 4 وضعيات من الصناديق الهندسية إلى الحبر النهائي"),
            VisualPlate(R.drawable.img_tutorial_clothing_shoes, "بناء الأحذية والقدمين من الصناديق المائلة بزوايا الحركة"),
            VisualPlate(R.drawable.img_tutorial_head_angles, "تناسق الرأس والرقبة مع الكتفين عبر مختلف الزوايا"),
        )

        DiagramType.LINE_OF_ACTION -> listOf(
            VisualPlate(R.drawable.img_tutorial_body_action, "تطبيق خط الحركة المنحني (S-Curve) الأحمر لولادة وضعية قفز ملحمية"),
            VisualPlate(R.drawable.img_tutorial_clothing_shoes, "انحناء الأحذية وتطاير الملابس مع اتجاه الاندفاع والوزن"),
            VisualPlate(R.drawable.img_tutorial_hands_feet, "تفاصيل القبضة والأيدي المعبرة لإكمال طاقة الحركة"),
            VisualPlate(R.drawable.img_tutorial_panels_inking, "دمج وضعية القتال مع خطوط السرعة Shuchu-sen داخل البانل"),
        )

        DiagramType.HAIR_FLOW -> listOf(
            VisualPlate(R.drawable.img_tutorial_hair_clothes, "دوامة انسياب الشعر الحمراء فوق الجمجمة وتوازن الخصل العريضة والرفيعة"),
            VisualPlate(R.drawable.img_tutorial_head_angles, "تغيّر تدفق الشعر عبر دوران الرأس وزوايا Aori و Fukan"),
            VisualPlate(R.drawable.img_lesson_anatomy, "ربط خصل المقدمة مع الحواجب وملامح الوجه"),
            VisualPlate(R.drawable.img_tutorial_line_control, "سحب أطراف الخصل الحادة بضربة قلم G-Pen متلاشية"),
        )

        DiagramType.CLOTHING_FOLDS -> listOf(
            VisualPlate(R.drawable.img_tutorial_clothing_shoes, "قاموس الطيات الـ 4 (Pipe / Zigzag / Drape / Spiral) + الأحذية والقدمين"),
            VisualPlate(R.drawable.img_tutorial_hair_clothes, "نقاط الشدّ الحمراء عند الكتف والمرفق والكم وتشكّل الطيات حولها"),
            VisualPlate(R.drawable.img_tutorial_body_action, "كيف تلتف الملابس وتتحرك مع الجذع والأطراف في وضعية القتال"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "تظليل تجاويف القماش بالـ Beta والتهشير المتقاطع"),
        )

        DiagramType.PANEL_LAYOUT -> listOf(
            VisualPlate(R.drawable.img_tutorial_panels_inking, "توزيع البانلز ومسار عين القارئ (الأسهم الحمراء) وخطوط السرعة والسكرينتون"),
            VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "تصميم بانل افتتاحي تأسيسي بمشهد داخلي واسع"),
            VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "بانل ذروة سينمائي بمنظور ثلاثي النقاط درامي"),
            VisualPlate(R.drawable.img_tutorial_lighting_shading, "إضافة التباين العالي والظلال القاسية لإبراز اللحظة الحاسمة"),
            VisualPlate(R.drawable.img_studio_hero, "تجهيز صفحة المانجا وأدوات التحبير في الاستوديو الياباني"),
        )
    }

    /**
     * Keyword-aware visual plate picker so EVERY SINGLE section inside EVERY lesson
     * renders its own distinct, content-matched high-resolution illustration.
     */
    fun plateForSection(lesson: Lesson, section: LessonSection, sectionIndex: Int): VisualPlate {
        section.illustrationRes?.let { res ->
            return VisualPlate(res, section.illustrationCaption ?: section.heading)
        }
        val text = "${section.heading} ${section.content}".lowercase()
        val matched = when {
            text.contains("حذاء") || text.contains("أحذية") || text.contains("قدم") || text.contains("بوت") ->
                VisualPlate(R.drawable.img_tutorial_clothing_shoes, "بناء الأحذية والقدمين وطيات القماش من الأشكال الهندسية")

            text.contains("طي") || text.contains("قماش") || text.contains("جاكيت") || text.contains("ملابس") || text.contains("كم ") ->
                if (sectionIndex % 2 == 0) {
                    VisualPlate(R.drawable.img_tutorial_clothing_shoes, "أنواع الطيات الأربعة: أنبوبية، متعرّجة، متدلية، وحلزونية")
                } else {
                    VisualPlate(R.drawable.img_tutorial_hair_clothes, "نقاط الشدّ الحمراء عند الكتف والمرفق وتدفق الطيات")
                }

            text.contains("يد") || text.contains("أيدي") || text.contains("اصبع") || text.contains("أصابع") || text.contains("قبضة") ->
                VisualPlate(R.drawable.img_tutorial_hands_feet, "تشريح اليد بـ 4 وضعيات مع مفاصل الأصابع الحمراء")

            text.contains("عين") || text.contains("عيون") || text.contains("بؤبؤ") || text.contains("قزحية") || text.contains("جفن") || text.contains("تعبير") ->
                VisualPlate(R.drawable.img_tutorial_eyes_expressions, "تعبيرات العيون الـ 6: من كرة العين الزرقاء حتى اللمعة النهائية")

            text.contains("زاوية") || text.contains("دوران") || text.contains("أوري") || text.contains("aori") || text.contains("fukan") || text.contains("ثلاث نقاط") ->
                if (lesson.moduleId == "mod_perspective") {
                    VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "منظور النقاط الثلاث الدرامي (Aori من الأسفل و Fukan من الأعلى)")
                } else {
                    VisualPlate(R.drawable.img_tutorial_head_angles, "زوايا دوران الرأس الخمس مع محاور الالتفاف الزرقاء والحمراء")
                }

            text.contains("غرف") || text.contains("ممر") || text.contains("داخل") || text.contains("مدرس") || text.contains("أثاث") || text.contains("نقطة واحدة") ->
                VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "منظور النقطة الواحدة للمساحات الداخلية والممرات اليابانية")

            text.contains("شارع") || text.contains("مبن") || text.contains("نقطتين") || text.contains("نوافذ") || text.contains("مدينة") ->
                VisualPlate(R.drawable.img_lesson_perspective, "تحوّل منظور النقطتين من الخطوط الزرقاء إلى شارع ياباني محبّر")

            text.contains("لوميس") || text.contains("جمجم") || text.contains("فك") || text.contains("ذقن") ->
                VisualPlate(R.drawable.img_lesson_anatomy, "بناء الرأس الياباني بطريقة لوميس مع محاور الوجه")

            text.contains("شعر") || text.contains("دوام") || text.contains("خصل") ->
                VisualPlate(R.drawable.img_tutorial_hair_clothes, "دوامة انسياب الشعر فوق الجمجمة وتوزيع الخصل العريضة والرفيعة")

            text.contains("ضوء") || text.contains("ظل") || text.contains("تظليل") || text.contains("تهشير") || text.contains("kakeami") || text.contains("beta") ->
                VisualPlate(R.drawable.img_tutorial_lighting_shading, "توزيع الضوء والظل الحاد Beta وتدرّج التهشير المتقاطع Kakeami")

            text.contains("سماك") || text.contains("إحماء") || text.contains("تلاشي") || text.contains("متردد") || text.contains("كتف") || text.contains("قلم") ->
                VisualPlate(R.drawable.img_tutorial_line_control, "ضغط قلم G-Pen وتدرّج سماكة الخط ومقارنة الخط الواثق بالمتقطع")

            text.contains("حرك") || text.contains("s-curve") || text.contains("قتال") || text.contains("سبع رؤوس") || text.contains("توازن") ->
                VisualPlate(R.drawable.img_tutorial_body_action, "مقياس 7 رؤوس وخط الحركة S-Curve للوضعيات القتالية")

            text.contains("بانل") || text.contains("كوما") || text.contains("فقاع") || text.contains("سرع") || text.contains("سكرينتون") || text.contains("قراءة") ->
                VisualPlate(R.drawable.img_tutorial_panels_inking, "إخراج البانلز ومسار عين القارئ الياباني وخطوط السرعة")

            else -> {
                val gallery = platesFor(lesson)
                gallery[sectionIndex % gallery.size]
            }
        }
        return matched
    }
}
