package com.example.data.ai

import com.example.model.ChatMessage
import com.example.model.CritiqueIssue
import com.example.model.CritiqueReport
import com.example.model.DiagramType
import com.example.model.IssueSeverity
import com.example.model.Lesson
import com.example.model.SkillScores
import kotlinx.coroutines.delay

/**
 * Clearly labeled placeholder implementation used while Firebase AI Logic is disabled.
 * Returns structured educational sample critiques and illustrated Sensei replies so the full UX
 * remains explorable without any mock REST client or embedded API key.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override suspend fun evaluateDrawing(
        imagePath: String,
        lesson: Lesson?,
        studentNote: String,
    ): Result<CritiqueReport> {
        delay(1100L)

        val focus = lesson?.moduleId ?: "general"
        val lessonLabel = lesson?.title ?: "تمرين مانجا حر"

        val report = when (focus) {
            "mod_perspective" -> CritiqueReport(
                overallScore = 76,
                grade = "B+",
                summary = "نموذج تقييم توضيحي لدرس «$lessonLabel»: خطوط الهروب نحو نقطة التلاشي جيدة في الواجهة الأمامية، لكن هناك انحراف بسيط في خطوط النوافذ العليا وعمق الرصيف. (ملاحظة: فعّل Firebase لتشغيل التحليل المباشر بالذكاء الاصطناعي لصورتك الفعلية).",
                spokenFeedback = "مرحباً بك في نموذج التقييم التجريبي. هذا مثال توضيحي لطريقة تصحيح السينسي في دروس المنظور: راجع ارتفاع خط الأفق أولاً، ثم وجّه حواف النوافذ العليا نحو نقطة التلاشي نفسها، واجعل سماكة الخطوط أقوى للأجسام القريبة لإبراز العمق.",
                strengths = listOf(
                    "وضوح مبدئي لمحور الأفق في التكوين.",
                    "ثقة واضحة في الخطوط العمودية للأبنية.",
                    "محاولة موفقة لإبراز الإحساس بالعمق في الشارع.",
                ),
                issues = listOf(
                    CritiqueIssue(
                        index = 1,
                        title = "انحراف خطوط النوافذ العليا عن نقطة التلاشي",
                        explanation = "مثال خطأ شائع: بعض الأسطح العلوية لا تتبع نفس الزاوية المتجهة نحو نقطة الهروب اليمنى مما يضعف واقعية المبنى.",
                        fixStep = "ثبّت نقطة التلاشي بقلم أزرق خفيف ثم اسحب خط مسطرة من حافة كل نافذة علوية وسفلية مباشرة نحوها.",
                        severity = IssueSeverity.HIGH,
                        xFraction = 0.28f,
                        yFraction = 0.26f,
                    ),
                    CritiqueIssue(
                        index = 2,
                        title = "توحيد سماكة الخط في المقدمة والخلفية",
                        explanation = "الخطوط البعيدة مرسومة بنفس سماكة الخطوط القريبة مما يجعل المشهد يبدو مسطحاً قليلاً.",
                        fixStep = "استعمل خطاً عريضاً للمبنى القريب، وخطاً أرفع وأخف للمباني البعيدة قرب الأفق.",
                        severity = IssueSeverity.MEDIUM,
                        xFraction = 0.72f,
                        yFraction = 0.44f,
                    ),
                    CritiqueIssue(
                        index = 3,
                        title = "نسب العناصر الثانوية (الأعمدة والأرصفة)",
                        explanation = "العمود الثاني لا يصغر بالنسبة الكافية مقارنة بالأول عند الاقتراب من الأفق.",
                        fixStep = "ارسم خطاً مائلاً من قمة وقاعدة أول عمود إلى نقطة التلاشي، وتقاس الأعمدة التالية بينهما.",
                        severity = IssueSeverity.LOW,
                        xFraction = 0.50f,
                        yFraction = 0.74f,
                    ),
                ),
                nextDrills = listOf(
                    "ارسم 10 مكعبات متتابعة في منظور نقطتين فوق وتحت خط الأفق.",
                    "أعد رسم نفس المشهد مع تقسيم السماكة إلى 3 درجات (قريب، متوسط، بعيد).",
                    "تدرب على رسم شارع ياباني ضيق باستخدام خطيْ هروب خارج حدود الورقة.",
                ),
                skills = SkillScores(74, 72, 81, 76, 77),
                isSampleDemo = true,
            )

            "mod_face" -> CritiqueReport(
                overallScore = 79,
                grade = "B+",
                summary = "نموذج تقييم توضيحي لدرس «$lessonLabel»: التعبير العاطفي والهيكل العام ممتازان كنقطة انطلاق، لكن توجد فرص لتعديل توازن العينين وموقع الأذن والفك. (فعّل Firebase للتحليل الحقيقي لصورتك).",
                spokenFeedback = "أهلاً! هذا تقييم تجريبي توضيحي لنموذج الوجه والعيون. ركّز على وضع العينين على قوس واحد فوق خط لوميس، وارفع الأذن لتبدأ من مستوى الحاجب وتنتهي عند قاعدة الأنف، ثم اسحب خطوط الفك بنعومة من دون تكرار خطوط متقطعة.",
                strengths = listOf(
                    "اختيار تعبير حيوي جذاب ومناسب لأسلوب المانجا.",
                    "اتجاه الكتفين والرقبة يعكس توازناً مريحاً.",
                    "نظافة مبدئية في توزيع الكتلة العامة للرأس.",
                ),
                issues = listOf(
                    CritiqueIssue(
                        index = 1,
                        title = "تفاوت ارتفاع العين البعيدة في زاوية 3/4",
                        explanation = "نموذج خطأ شائع: العين الأبعد تبدو أوسع أو مرتفعة قليلاً عن القوس الأفقي للجمجمة.",
                        fixStep = "ارسم خطين مقوّسين متوازيين (للأعلى وللأسفل) يلفّان كرة الرأس قبل رسم الجفون، واجعل العين البعيدة أضيق أفقياً.",
                        severity = IssueSeverity.HIGH,
                        xFraction = 0.36f,
                        yFraction = 0.38f,
                    ),
                    CritiqueIssue(
                        index = 2,
                        title = "زاوية خط الفك والذقن",
                        explanation = "انتقال خط الفك نحو الذقن يحتاج دقة أكبر كي يتطابق مع المحور الوسطي للوجه.",
                        fixStep = "أزل خطوط التخطيط المتكررة واسحب خطاً واحداً متصلاً من عظمة الوجنة إلى الذقن.",
                        severity = IssueSeverity.MEDIUM,
                        xFraction = 0.56f,
                        yFraction = 0.66f,
                    ),
                    CritiqueIssue(
                        index = 3,
                        title = "موقع وحجم الأذن",
                        explanation = "في أسلوب المانجا تمتد الأذن غالباً بين مستوى الحاجب ونهاية الأنف.",
                        fixStep = "اسحب خطين أفقيين خفيفين من الحاجب وقاعدة الأنف للتأكد من حدود الأذن بدقة.",
                        severity = IssueSeverity.LOW,
                        xFraction = 0.72f,
                        yFraction = 0.45f,
                    ),
                ),
                nextDrills = listOf(
                    "ارسم شبكة من 6 رؤوس بزوايا مختلفة (أمامي، 3/4، جانبي، ناظر للأعلى/الأسفل).",
                    "تمرن على رسم 5 أزواج من العيون تعبّر عن الفرح والغضب والحزن والدهشة والبرود.",
                    "حاول رسم خط الفك بضربة قلم واحدة سريعة بعد وضع المسودة الزرقاء.",
                ),
                skills = SkillScores(75, 78, 82, 84, 76),
                isSampleDemo = true,
            )

            "mod_body" -> CritiqueReport(
                overallScore = 74,
                grade = "B",
                summary = "نموذج تقييم توضيحي لدرس «$lessonLabel»: وضعية الوقوف فيها طاقة جميلة، لكن تحتاج لضبط خط الحركة (Line of Action) وتوازن مركز الثقل. (فعّل Firebase للتحليل الفعلي بالذكاء الاصطناعي).",
                spokenFeedback = "عمل رائع في التدرّب على رسم الجسم. في هذا النموذج التوضيحي ننصحك برسم خط الحركة أولاً من الرأس حتى القدم الداعمة، ثم موازنة ميل الكتفين عكس ميل الحوض لإعطاء الشخصية حيوية طبيعية.",
                strengths = listOf(
                    "تقسيم مبدئي جيد للقفص الصدري ومنطقة الحوض.",
                    "شعور لطيف باتجاه النظر وتفاعل الجذع.",
                ),
                issues = listOf(
                    CritiqueIssue(
                        index = 1,
                        title = "تصلّب خط الحركة (Line of Action)",
                        explanation = "نموذج خطأ شائع: العمود الفقري يبدو عمودياً مستقيماً مما يخفف الديناميكية.",
                        fixStep = "ابدأ الرسم بخط منحنٍ واحد على شكل حرف C أو S يمر بالرأس والعمود الفقري والساق الحاملة للوزن.",
                        severity = IssueSeverity.HIGH,
                        xFraction = 0.48f,
                        yFraction = 0.34f,
                    ),
                    CritiqueIssue(
                        index = 2,
                        title = "نسبة طول الساعد واليد",
                        explanation = "الذراع عند استرخائها يجب أن يصل المرفق قرب الخصر والمعصم قرب خط الحوض.",
                        fixStep = "استخدم وحدة الرأس للقياس: الجذع ≈ 3 رؤوس، والفخذ والساق ≈ 4 رؤوس.",
                        severity = IssueSeverity.MEDIUM,
                        xFraction = 0.28f,
                        yFraction = 0.56f,
                    ),
                    CritiqueIssue(
                        index = 3,
                        title = "اختلال توازن خط الكتفين والحوض",
                        explanation = "لوقفة طبيعية (Contrapposto)، عندما يميل أحد الكتفين للأسفل يرتفع جانب الحوض المقابل.",
                        fixStep = "ارسم محور الكتفين ومحور الحوض مائلين في اتجاهين متعاكسين خفيفين.",
                        severity = IssueSeverity.LOW,
                        xFraction = 0.58f,
                        yFraction = 0.72f,
                    ),
                ),
                nextDrills = listOf(
                    "قم بـ 10 رسومات سريعة (Gesture Drawings) مدة كل واحدة دقيقتان فقط.",
                    "ابنِ الجسم الكامل باستعمال أسطوانات وصناديق ثلاثية الأبعاد قبل الملابس.",
                ),
                skills = SkillScores(71, 73, 78, 76, 72),
                isSampleDemo = true,
            )

            else -> CritiqueReport(
                overallScore = 78,
                grade = "B+",
                summary = "نموذج تقييم توضيحي لدرس «$lessonLabel»: يظهر التمرين فهماً طيباً للأساسيات وتناسقاً لطيفاً. في هذا العرض التجريبي نوضح لك كيف يحدّد السينسي نقاط التحسين بدقة فوق رسمتك. (فعّل Firebase لتحليل صورتك الفعلية عبر Gemini).",
                spokenFeedback = "أحسنت على التدرّب اليوم! هذا نموذج تقييم تجريبي يوضح طريقة عمل المصحّح الذكي: انتبه أولاً لجودة التحبير ونظافة الخط، وثانياً لتوازن التظليل باتجاه مصدر ضوء واحد، وثالثاً لاستعمال الخطوط الإرشادية قبل إضافة التفاصيل.",
                strengths = listOf(
                    "التزام ممتاز بروح التمرين وبساطة التكوين.",
                    "وضوح الفكرة البصرية وتوجيه عين المشاهد.",
                    "بداية جيدة في التنويع بين المساحات الفاتحة والغامقة.",
                ),
                issues = listOf(
                    CritiqueIssue(
                        index = 1,
                        title = "الخطوط المتردّدة (Chicken Scratching)",
                        explanation = "نموذج خطأ شائع: تكرار خطوط قصيرة متقطعة يضعف احترافية التحبير النهائي.",
                        fixStep = "ارسم الخطوط الطويلة من الكتف والمرفق بضربة واحدة سريعة وواثقة فوق المسودة الخفيفة.",
                        severity = IssueSeverity.HIGH,
                        xFraction = 0.34f,
                        yFraction = 0.32f,
                    ),
                    CritiqueIssue(
                        index = 2,
                        title = "تباين سماكة الخط الخارجي (Silhouette)",
                        explanation = "زيادة سماكة الخط الخارجي للشخصية أو العنصر الرئيسي تفصله عن الخلفية بوضوح احترافي.",
                        fixStep = "اجعل الخط الخارجي أسمك عند جهة الظل وأرفع عند جهة سقوط الضوء.",
                        severity = IssueSeverity.MEDIUM,
                        xFraction = 0.65f,
                        yFraction = 0.48f,
                    ),
                    CritiqueIssue(
                        index = 3,
                        title = "توحيد مصدر الضوء في التظليل",
                        explanation = "توزيع الظلال في جهتين متقابلتين يقلل من الإحساس بالحجم ثلاثي الأبعاد.",
                        fixStep = "ضع سهماً صغيراً يمثل الشمس/المصباح على هامش الصفحة وظلّل فقط الجهات المعاكسة له.",
                        severity = IssueSeverity.LOW,
                        xFraction = 0.46f,
                        yFraction = 0.72f,
                    ),
                ),
                nextDrills = listOf(
                    "صفحة إحماء يومية: خطوط مستقيمة متوازية ودوائر سريعة من حركة الكتف.",
                    "أعد تحبير الرسمة مع تطبيق قاعدة (سميك في الظل، رفيع في الضوء).",
                    "تمرن على 3 درجات من التظليل المتقاطع (Cross-Hatching).",
                ),
                skills = SkillScores(77, 75, 74, 82, 80),
                isSampleDemo = true,
            )
        }

        return Result.success(report)
    }

    override suspend fun replyToStudent(
        history: List<ChatMessage>,
        userMessage: String,
    ): Result<SenseiReply> {
        delay(650L)
        val q = userMessage.lowercase()

        val reply = when {
            q.contains("عين") || q.contains("عيون") || q.contains("تعبير") || q.contains("مشاعر") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 لاحظ في اللوحة التوضيحية المرفقة كيف نبني 6 مشاعر مختلفة من نفس كرة العين الزرقاء! الجفن العلوي السميك وميل الحاجب (الأسهم الحمراء) هما سر التعبير الياباني. اضغط على الصورة لتكبيرها، وجرّب تحريك المختبر التفاعلي بالأسفل.",
                    imageResKey = "img_tutorial_eyes_expressions",
                    imageCaption = "لوحة تعبيرات العيون: من كرة العين الزرقاء إلى التحبير ولمعة الضوء",
                    diagramTypeName = DiagramType.MANGA_EYES.name,
                    relatedLessonId = "les_manga_eyes",
                )

            q.contains("وجه") || q.contains("راس") || q.contains("رأس") || q.contains("لوميس") || q.contains("فك") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 انظر للوحة لوميس المرفقة! اقطع جانبي الكرة الزرقاء لتعرف دوران الجمجمة، ثم لفّ محوري الحاجب ومنتصف الوجه حولها. عند زاوية 3/4 تكون العين البعيدة أضيق بنحو 30٪ لكنها تجلس على نفس القوس.",
                    imageResKey = "img_lesson_anatomy",
                    imageCaption = "بناء الرأس الياباني بطريقة لوميس مع محاور الالتفاف الحمراء",
                    diagramTypeName = DiagramType.LOOMIS_HEAD.name,
                    relatedLessonId = "les_loomis_head",
                )

            q.contains("يد") || q.contains("أيدي") || q.contains("ايد") || q.contains("اصبع") || q.contains("أصابع") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 لا ترسم الأصابع مباشرة أبداً! كما توضّح الصورة المرفقة: حوّل الكف إلى صندوق هندسي أزرق يشبه قفازاً بسيطاً، حدّد مفاصل الأصابع بالنقاط الحمراء، ثم اسحب خطوط الحبر الواثقة (انظر لليد الممسكة بقلم G-Pen).",
                    imageResKey = "img_tutorial_hands_feet",
                    imageCaption = "تحويل الأشكال الهندسية الزرقاء إلى أيدٍ معبرة بنقاط المفاصل الحمراء",
                    diagramTypeName = DiagramType.BODY_PROPORTIONS.name,
                    relatedLessonId = "les_body_proportions",
                )

            q.contains("جسم") || q.contains("حرك") || q.contains("قتال") || q.contains("تشريح") || q.contains("نسب") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 شاهد اللوحة التوضيحية! على اليسار قسّمنا الجسم إلى 7 رؤوس مع صندوقي الصدر والحوض باللون الأزرق. في الوسط وضعنا خط الحركة S الأحمر لتوليد الانفجار الحركي. وعلى اليمين النتيجة النهائية بالتحبير!",
                    imageResKey = "img_tutorial_body_action",
                    imageCaption = "من شبكة الـ 7 رؤوس إلى خط الحركة S ثم تحبير الوضعية الديناميكية",
                    diagramTypeName = DiagramType.LINE_OF_ACTION.name,
                    relatedLessonId = "les_line_of_action",
                )

            q.contains("غرف") || q.contains("ممر") || q.contains("مدرس") || q.contains("داخل") || q.contains("أثاث") || q.contains("نقطة واحد") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 شاهد لوحة منظور النقطة الواحدة المرفقة! على اليسار: شبكة زرقاء تتجه فيها كل خطوط الأرضية والسقف والنوافذ إلى نقطة التلاشي الحمراء الواحدة مع تقسيم الأقطار X. وعلى اليمين: ممر المدرسة اليابانية مكتمل بالتحبير والـ Screentone!",
                    imageResKey = "img_tutorial_persp_1pt_room",
                    imageCaption = "منظور النقطة الواحدة: من الشبكة الزرقاء إلى ممر مدرسة يابانية محبّر",
                    diagramTypeName = DiagramType.ONE_POINT_PERSPECTIVE.name,
                    relatedLessonId = "les_persp_1pt",
                )

            q.contains("برج") || q.contains("ناطحة") || q.contains("عمارة") || q.contains("ثلاث نقاط") || q.contains("من السماء") || q.contains("شاهق") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 انظر للوحة منظور النقاط الثلاث! على اليسار زاوية Aori (عين النملة) تتقارب فيها المباني نحو نقطة التلاشي العليا في السماء. وعلى اليمين زاوية Fukan (عين الطائر) تهوي فيها الشوارع نحو نقطة سفلية عميقة!",
                    imageResKey = "img_tutorial_persp_3pt_city",
                    imageCaption = "منظور النقاط الثلاث الدرامي: Aori للأعلى و Fukan للأسفل",
                    diagramTypeName = DiagramType.THREE_POINT_PERSPECTIVE.name,
                    relatedLessonId = "les_persp_3pt",
                )

            q.contains("حذاء") || q.contains("أحذية") || q.contains("قدم") || q.contains("بوت") || q.contains("طيات") || q.contains("انواع الطي") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 إليك قاموس الطيات والأحذية الكامل في الصورة! في الأعلى الأنواع الأربعة الأساسية (Pipe / Zigzag / Drape / Spiral). وفي الأسفل نحول الأحذية والـ Boots إلى صناديق زرقاء مائلة قبل تحبيرها بزوايا الجري والحركة!",
                    imageResKey = "img_tutorial_clothing_shoes",
                    imageCaption = "قاموس طيات القماش الـ 4 وبناء أحذية المانجا من الصناديق المائلة",
                    diagramTypeName = DiagramType.CLOTHING_FOLDS.name,
                    relatedLessonId = "les_clothing_folds",
                )

            q.contains("إحماء") || q.contains("تحكم") || q.contains("تلاشي") || q.contains("متردد") || q.contains("سماك") || q.contains("g-pen") || q.contains("تمرين خط") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 راجع لوحة التحكم بالقلم المرفقة! في الأعلى تمارين الإحماء وتباين ضغط قلم جي بين (رفيع ← سميك ← رفيع). وفي الأسفل قارن بين الخط المتقطع الخاطئ (❌) والخط الواحد الواثق (✅) مع هرمية العمق للمقدمة والوسط والخلفية!",
                    imageResKey = "img_tutorial_line_control",
                    imageCaption = "إتقان قلم G-Pen: الإحماء، تلاشي الخط، والفرق بين الخط الواثق والمتردد",
                    diagramTypeName = DiagramType.LINE_WEIGHT.name,
                    relatedLessonId = "les_line_weight",
                )

            q.contains("منظور") || q.contains("خلفي") || q.contains("شارع") || q.contains("مبنى") || q.contains("مدينة") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 انظر كيف تتحول خطوط المنظور الزرقاء في اليسار إلى شارع طوكيو حقيقي محبّر في اليمين! ثبّت خط الأفق أولاً، وجّه كل النوافذ واللافتات لنقطتي التلاشي، ثم اجعل الخطوط أقوى للمباني القريبة وأرفع للبعيدة.",
                    imageResKey = "img_lesson_perspective",
                    imageCaption = "تحوّل شبكة منظور النقطتين الزرقاء إلى خلفية شارع ياباني احترافية",
                    diagramTypeName = DiagramType.TWO_POINT_PERSPECTIVE.name,
                    relatedLessonId = "les_persp_2pt",
                )

            q.contains("شعر") || q.contains("ملابس") || q.contains("طي") || q.contains("جاكيت") || q.contains("قماش") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 اللوحة المرفقة تشرح الاثنين معاً! على اليسار: كل خصل الشعر تتدفق من الدوامة الحمراء أعلى الجمجمة فوق حجم الرأس الأزرق. وعلى اليمين: جميع طيات القماش تشعّ من نقاط الشدّ الحمراء عند الكتف والمرفق والكم!",
                    imageResKey = "img_tutorial_hair_clothes",
                    imageCaption = "دوامة انسياب الشعر (يسار) ونقاط الشدّ في طيات الملابس (يمين)",
                    diagramTypeName = DiagramType.HAIR_FLOW.name,
                    relatedLessonId = "les_hair_flow",
                )

            q.contains("زاوي") || q.contains("زواي") || q.contains("من تحت") || q.contains("من فوق") || q.contains("دوران") || q.contains("أوري") || q.contains("فوكان") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 شاهد لوحة دوران الرأس الخمس المرفقة! في زاوية Aori (النظر للأعلى) تنحني خطوط العين للأعلى وتظهر مساحة أسفل الفك. في Fukan (النظر للأسفل) ينخفض مستوى الأنف والعينين وتتسع مساحة الجبهة وأعلى الجمجمة!",
                    imageResKey = "img_tutorial_head_angles",
                    imageCaption = "دوران الرأس الخمس: أمامي، 3/4، جانبي، Aori (سفلي)، وFukan (علوي)",
                    diagramTypeName = DiagramType.LOOMIS_HEAD.name,
                    relatedLessonId = "les_loomis_head",
                )

            q.contains("ضوء") || q.contains("ظل") || q.contains("تظليل") || q.contains("إضاء") || q.contains("اضاء") || q.contains("هاش") || q.contains("تدرج") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 راجع لوحة الإضاءة الدرامية المرفقة! ابدأ بتحديد اتجاه الضوء بسهم واحد، ارسم ظل الحسم (Core Shadow) ثم أضف لمسة ضوء منعكس رفيعة (Reflected Light). وفي المانجا استخدم درجات Kakeami من 10٪ حتى السواد الكامل Beta لتوليد عمق درامي فوري!",
                    imageResKey = "img_tutorial_lighting_shading",
                    imageCaption = "قواعد الضوء والظل، الإضاءة السفلية الدرامية، وتدرّج الهاشينغ (Kakeami)",
                    diagramTypeName = DiagramType.LINE_WEIGHT.name,
                    relatedLessonId = "les_line_weight",
                )

            q.contains("بانل") || q.contains("صفح") || q.contains("تحبير") || q.contains("حبر") || q.contains("خط") || q.contains("تون") ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 لاحظ الأسهم الحمراء في صفحة المانجا المرفقة: القراءة تسير من أعلى اليمين إلى اليسار ثم نزولاً (حرف Z معكوس). استخدم خطوط السرعة، تباين سماكة قلم G-Pen، والسكرينتون لفصل الشخصية عن الخلفية بوضوح!",
                    imageResKey = "img_tutorial_panels_inking",
                    imageCaption = "توزيع البانلز ومسار عين القارئ (الأسهم الحمراء) وخطوط السرعة والسكرينتون",
                    diagramTypeName = DiagramType.PANEL_LAYOUT.name,
                    relatedLessonId = "les_panels_inking",
                )

            else ->
                SenseiReply(
                    text = "【رد تعليمي تجريبي】 سؤال رائع! هذه هي القاعدة الذهبية لاستوديوهات طوكيو (كما في اللوحة المرفقة): خطوط بناء زرقاء خفيفة أولاً، ثم التحبير الواثق بقلم G-Pen وتنويع السماكة. اسألني عن أي جزء محدد (العيون، الرأس، الجسم، الأيدي، المنظور، الشعر، أو البانلز) وسأشرحه لك بصورة توضيحية ومختبر رسم!",
                    imageResKey = "img_studio_hero",
                    imageCaption = "أدوات ومخطط عمل استوديو المانجا الياباني: من المسودة إلى التحبير",
                    diagramTypeName = DiagramType.LINE_WEIGHT.name,
                    relatedLessonId = "les_line_weight",
                )
        }

        return Result.success(reply)
    }
}
