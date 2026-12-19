package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DifficultyChip
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SpeakButton
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed
import kotlinx.coroutines.delay

private val gestureDurations = listOf(
    30 to "30 ثانية",
    60 to "دقيقة",
    120 to "دقيقتان",
    300 to "5 دقائق",
    600 to "10 دقائق",
)

private val gestureDrills = listOf(
    "إحماء الخطوط: ارسم 20 خطاً مستقيماً متوازياً و10 دوائر سريعة من حركة الكتف فقط بدون تقطيع." to "إحماء",
    "وضعية هجومية (S-Curve): جسد يندفع للأمام حاملاً سيفاً — ركّز على خط الحركة قبل أي تفصيل!" to "حركة",
    "تعبير غضب وصدمة: ارسم نفس الوجه مرتين — واحدة بحواجب هابطة وظل Beta والأخرى بعيون متسعة." to "تعبيرات",
    "دراسة أيدٍ سريعة: ارسم 3 أيدٍ (قبضة، إشارة سبابة، كف مفتوح) باستعمال الصناديق الزرقاء." to "تشريح",
    "منظور زاوية Aori: بطل ينظر للأعلى من لقطة سفلية حادة وسط مبانٍ طويلة متلاشية." to "منظور",
    "انسياب الشعر والرياح: ارسم شعر شخصية يطير بقوة نحو اليسار مع طيات الجاكيت المتطابقة." to "ملابس",
    "إخراج بانل درامي: قسّم مربعاً إلى 3 بانلز تروي لحظة سماع خبر مفاجئ من اليمين لليسار." to "إخراج",
)

@Composable
fun GestureTimerScreen(
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onSpeakText: (String, String) -> Unit,
    onPracticeInSketchpad: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var selectedDuration by remember { mutableIntStateOf(120) }
    var remainingSeconds by remember { mutableIntStateOf(120) }
    var isRunning by remember { mutableStateOf(false) }
    var drillIndex by remember { mutableIntStateOf(0) }
    var completedCount by remember { mutableIntStateOf(0) }

    val currentDrill = gestureDrills[drillIndex % gestureDrills.size]
    val progress by animateFloatAsState(
        targetValue = if (selectedDuration > 0) remainingSeconds.toFloat() / selectedDuration else 0f,
        label = "timerArc",
    )

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning) {
            if (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds -= 1
                if (remainingSeconds == selectedDuration / 2 && selectedDuration >= 60) {
                    onSpeakText("منتصف الوقت! راجع خط الحركة والنسب الآن.", "timer_cue")
                }
            } else {
                isRunning = false
                completedCount += 1
                onSpeakText("انتهى الوقت! ألقِ القلم وتنفّس، عمل رائع.", "timer_done")
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = String.format("%02d:%02d", mins, secs)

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("timer_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مؤقّت الجيستشر والإحماء",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "سرّ رسامي اليابان لكسر الخوف من الورقة البيضاء",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JadeSuccess.copy(alpha = 0.14f),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(
                        text = "✓ $completedCount تمرين",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = JadeSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Duration Selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        gestureDurations.forEach { (sec, label) ->
                            val selected = selectedDuration == sec
                            Surface(
                                onClick = {
                                    isRunning = false
                                    selectedDuration = sec
                                    remainingSeconds = sec
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) DraftingBlue else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) DraftingBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Giant Timer Arc
                item {
                    val arcColor = when {
                        remainingSeconds == 0 -> JadeSuccess
                        remainingSeconds <= 10 -> VermilionRed
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = arcColor,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = arcColor,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = formatted,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 44.sp,
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = if (isRunning) "ارسم الآن!" else if (remainingSeconds == 0) "انتهت الجولة ✓" else "جاهز للبدء",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Controls
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                isRunning = false
                                remainingSeconds = selectedDuration
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .testTag("timer_reset_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة الوقت")
                        }
                        Button(
                            onClick = {
                                if (remainingSeconds == 0) remainingSeconds = selectedDuration
                                isRunning = !isRunning
                                if (isRunning) onSpeakText("ابدأ الآن! ${currentDrill.first}", "timer_start")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) DraftingBlue else VermilionRed,
                            ),
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("timer_play_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isRunning) "إيقاف مؤقت" else "ابدأ الجلسة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        IconButton(
                            onClick = {
                                isRunning = false
                                drillIndex += 1
                                remainingSeconds = selectedDuration
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .testTag("timer_next_drill_button"),
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "التمرين التالي")
                        }
                    }
                }

                // Current Drill Prompt Card
                item {
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                DifficultyChip(label = currentDrill.second, accentColor = VermilionRed)
                                Text(
                                    text = "تحدّي #${(drillIndex % gestureDrills.size) + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = currentDrill.first,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                textAlign = TextAlign.Start,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SpeakButton(
                                    isActive = isSpeaking && activeUtteranceTag == "timer_drill",
                                    label = "اقرأ التحدي",
                                    onClick = { onSpeakText(currentDrill.first, "timer_drill") },
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = { onPracticeInSketchpad(currentDrill.first) },
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.testTag("timer_open_sketchpad_button"),
                                ) {
                                    Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ارسمه الآن")
                                }
                            }
                        }
                    }
                }

                // Pro Habit Tip
                item {
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "لماذا يتدرب المحترفون يومياً بـ 10 دقائق فقط؟",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "الرسم المؤقّت يجبر عقلك على التقاط «الانسياب والطاقة» بدلاً من الانشغال بالتفاصيل الصغيرة المبكرة. دقيقة واحدة يومياً لـ 30 يوماً تصنع فرقاً أكبر من 10 ساعات متقطعة!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
