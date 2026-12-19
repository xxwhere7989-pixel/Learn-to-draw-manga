package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.DifficultyChip
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SkillProgressBar
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed

data class BootcampDayTask(
    val day: Int,
    val week: Int,
    val category: String,
    val title: String,
    val drill: String,
    val targetLessonId: String? = null,
)

private val bootcamp30Days = listOf(
    // Week 1: Line control & Perspective
    BootcampDayTask(1, 1, "إحماء", "ثقة الخط وحركة الكتف", "صفحة خطوط متوازية ودوائر سريعة بدون تقطيع.", "les_line_weight"),
    BootcampDayTask(2, 1, "تحبير", "تنويع سماكة G-Pen", "طبّق قاعدة: سميك في الظل ورفيع في الضوء.", "les_line_weight"),
    BootcampDayTask(3, 1, "منظور", "مكعبات بمنظور نقطة واحدة", "ارسم 12 مكعباً حول خط الأفق بنقطة تلاشي واحدة.", "les_persp_1pt"),
    BootcampDayTask(4, 1, "منظور", "غرفة نوم بسيطة", "ابنِ سرير ونافذة وطاولة متجهة لنقطة واحدة.", "les_persp_1pt"),
    BootcampDayTask(5, 1, "منظور", "منظور النقطتين للشوارع", "مبنيان متقاطعان مع نوافذ ولافتات يابانية.", "les_persp_2pt"),
    BootcampDayTask(6, 1, "منظور", "زاوية Aori / Fukan", "ناطحات سحاب بمنظور ثلاثي النقاط درامي.", "les_persp_3pt"),
    BootcampDayTask(7, 1, "مراجعة", "تحدّي الأسبوع الأول", "أعد رسم مشهد شارع في لوحة G-Pen وقيّمه.", "les_persp_2pt"),
    // Week 2: Head, Eyes & Expressions
    BootcampDayTask(8, 2, "وجوه", "كرة لوميس والمحاور", "ارسم 8 كرات مع تدوير خطي الحاجب والمنتصف.", "les_loomis_head"),
    BootcampDayTask(9, 2, "وجوه", "زوايا الرأس الخمس", "أمامي، 3/4، جانبي، Aori سفلي، وFukan علوي.", "les_loomis_head"),
    BootcampDayTask(10, 2, "عيون", "بناء عين المانجا", "كرة العين، الجفن السميك، ولمعة الإضاءة.", "les_manga_eyes"),
    BootcampDayTask(11, 2, "تعبيرات", "6 مشاعر متناقضة", "فرح، غضب، صدمة، حزن، سخرية، وتركيز.", "les_manga_eyes"),
    BootcampDayTask(12, 2, "شعر", "دوامة انسياب الشعر", "حدد الدوامة الحمراء واسحب خصل عريضة ورفيعة.", "les_hair_flow"),
    BootcampDayTask(13, 2, "وجوه", "شخصية أصلية #1", "صمّم وجه بطل قصتك بزوايا مختلفة.", "les_loomis_head"),
    BootcampDayTask(14, 2, "مراجعة", "تحدّي الأسبوع الثاني", "ارفع لوحة تعبيرات وجه للمصحّح الذكي.", "les_manga_eyes"),
    // Week 3: Body, Hands & Action
    BootcampDayTask(15, 3, "تشريح", "مقياس 7 رؤوس الكامل", "حدد صندوق الصدر والحوض والركب باللون الأزرق.", "les_body_proportions"),
    BootcampDayTask(16, 3, "حركة", "خط الحركة S-Curve", "10 اسكتشات جيستشر سريعة مدة دقيقتين.", "les_line_of_action"),
    BootcampDayTask(17, 3, "تشريح", "الذراعان والساقان", "استبدل الخطوط بأسطوانات ثلاثية الأبعاد.", "les_body_proportions"),
    BootcampDayTask(18, 3, "أيدٍ", "تشريح اليد بـ 4 وضعيات", "قبضة، كف مفتوح، إشارة سبابة، ومسك القلم.", "les_body_proportions"),
    BootcampDayTask(19, 3, "ملابس", "نقاط الشدّ والطيات", "ارسم جاكيت يلتف حول الذراع المنثنية.", "les_clothing_folds"),
    BootcampDayTask(20, 3, "قتال", "وضعية قفز هجومية", "توازن مركز الثقل مع ميل الكتفين عكس الحوض.", "les_line_of_action"),
    BootcampDayTask(21, 3, "مراجعة", "تحدّي الأسبوع الثالث", "ارسم بطلك بوضعية قتالية كاملة الملابس.", "les_line_of_action"),
    // Week 4: Lighting, Backgrounds & First Manga Page
    BootcampDayTask(22, 4, "تظليل", "مصدر الضوء والظل الحاد", "جرب الإضاءة الجانبية والسفلية في مختبر الإضاءة.", "les_line_weight"),
    BootcampDayTask(23, 4, "تظليل", "درجات Kakeami والسكرينتون", "اصنع شريط تدرج من 10٪ حتى السواد Beta.", "les_panels_inking"),
    BootcampDayTask(24, 4, "خلفيات", "غرفة مدرسة يابانية", "نوافذ ومقاعد بمنظور متوازن وتفاصيل خفيفة.", "les_backgrounds_interior"),
    BootcampDayTask(25, 4, "إخراج", "مسار القراءة الياباني", "رتب 4 بانلز من اليمين إلى اليسار بسلاسة.", "les_panels_inking"),
    BootcampDayTask(26, 4, "Name", "كتابة مشهد من صفحة واحدة", "استخدم مصمّم Name لصياغة الحوارات واللقطات.", "les_panels_inking"),
    BootcampDayTask(27, 4, "تخطيط", "المسودة الزرقاء للصفحة", "ارسم المسودة الكاملة فوق إطارات B4.", "les_panels_inking"),
    BootcampDayTask(28, 4, "تحبير", "تحبير الشخصيات والبانلز", "نوع سماكة G-Pen وأضف خطوط السرعة.", "les_panels_inking"),
    BootcampDayTask(29, 4, "لمسات", "إضافة السكرينتون والـ Beta", "افصل البطل عن الخلفية بالتباين القوي.", "les_panels_inking"),
    BootcampDayTask(30, 4, "تخرّج", "صفحة المانجا الأولى!", "ارفع صفحتك النهائية للتقييم واحتفل برتبتك!", "les_panels_inking"),
)

@Composable
fun TrainingPlanScreen(
    completedDays: Map<Int, Boolean>,
    onToggleDay: (Int, Boolean) -> Unit,
    onOpenLesson: (String) -> Unit,
    onPracticeInSketchpad: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var selectedWeek by remember { mutableIntStateOf(1) }
    val doneCount = completedDays.values.count { it }
    val pct = (doneCount * 100) / 30
    val weekTasks = bootcamp30Days.filter { it.week == selectedWeek }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("bootcamp_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مخيم الـ 30 يوماً للاحتراف",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "خطة عملية من الصفر حتى رسم أول صفحة مانجا كاملة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SkillProgressBar(
                        label = "إنجاز المخيم: $doneCount / 30 يوماً",
                        score = pct,
                        barColor = JadeSuccess,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (1..4).forEach { week ->
                        val active = selectedWeek == week
                        Surface(
                            onClick = { selectedWeek = week },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) VermilionRed else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "الأسبوع $week",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(weekTasks, key = { it.day }) { task ->
                    val done = completedDays[task.day] == true
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (done) JadeSuccess.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                        containerColor = if (done) JadeSuccess.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                IconButton(
                                    onClick = { onToggleDay(task.day, !done) },
                                    modifier = Modifier.testTag("bootcamp_check_day_${task.day}"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (done) JadeSuccess else DraftingBlue.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "إكمال اليوم ${task.day}",
                                            tint = if (done) Color.White else DraftingBlue,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "اليوم ${task.day}: ${task.title}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                    Text(
                                        text = task.drill,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                DifficultyChip(label = task.category, accentColor = if (done) JadeSuccess else VermilionRed)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (task.targetLessonId != null) {
                                    Surface(
                                        onClick = { onOpenLesson(task.targetLessonId) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                            Text("فيديو الدرس", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                                Surface(
                                    onClick = { onPracticeInSketchpad("اليوم ${task.day} (${task.title}): ${task.drill}") },
                                    shape = RoundedCornerShape(8.dp),
                                    color = VermilionRed.copy(alpha = 0.12f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(16.dp), tint = VermilionRed)
                                        Text("تدرّب في اللوحة", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = VermilionRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
