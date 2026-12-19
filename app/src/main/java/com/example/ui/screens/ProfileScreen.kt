package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.voice.VoicePreset
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PracticeLogEntity
import com.example.model.Lesson
import com.example.model.MangaModule
import com.example.model.MangakaRanks
import com.example.model.SavedCritique
import com.example.model.SkillScores
import com.example.model.rankForXp
import com.example.ui.components.HankoBadge
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.SkillRadarChart
import com.example.ui.components.WeeklyActivityHeatmap
import com.example.ui.components.calculateStreakDays
import com.example.ui.components.gradeColor
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    modules: List<MangaModule>,
    allLessons: List<Lesson>,
    lessonProgress: Map<String, LessonProgressEntity>,
    savedCritiques: List<SavedCritique>,
    practiceLogs: List<PracticeLogEntity>,
    bootcampDaysDone: Int,
    totalXp: Int,
    isDarkTheme: Boolean,
    autoSpeakSensei: Boolean,
    voicePreset: VoicePreset,
    selectedVoiceLabel: String,
    speechRate: Float,
    speechPitch: Float,
    onToggleDarkTheme: () -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onSelectVoicePreset: (VoicePreset) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onSpeechPitchChange: (Float) -> Unit,
    onTestVoice: () -> Unit,
    onOpenSavedCritique: (SavedCritique) -> Unit,
    onDeleteCritique: (SavedCritique) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rank = rankForXp(totalXp)
    val dateFormat = SimpleDateFormat("d MMM yyyy", Locale("ar"))
    val streakDays = calculateStreakDays(practiceLogs)
    val totalMinutes = practiceLogs.sumOf { it.minutesSpent }
    val avgSkills = if (savedCritiques.isEmpty()) {
        SkillScores(proportions = 42, perspective = 38, lineQuality = 45, dynamics = 36, shading = 32)
    } else {
        SkillScores(
            proportions = savedCritiques.map { it.report.skills.proportions }.average().toInt(),
            perspective = savedCritiques.map { it.report.skills.perspective }.average().toInt(),
            lineQuality = savedCritiques.map { it.report.skills.lineQuality }.average().toInt(),
            dynamics = savedCritiques.map { it.report.skills.dynamics }.average().toInt(),
            shading = savedCritiques.map { it.report.skills.shading }.average().toInt(),
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                MangaPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HankoBadge(
                            label = rank.japaneseKanji,
                            containerColor = MaterialTheme.colorScheme.primary,
                            size = 58.dp,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = rank.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = rank.badgeDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            )
                            Text(
                                text = "$totalXp نقطة خبرة • ${savedCritiques.size} رسمة مقيّمة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Live Pentagonal Skill Radar Chart + 7-Day Studio Activity Heatmap
            item {
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeaderRow(title = "رادار مهارات المانجاكا")
                        Text(
                            text = if (savedCritiques.isEmpty()) {
                                "مستوى مبدئي — ارفع أول رسمة في المصحّح لتحديث الرادار بدرجاتك الفعلية."
                            } else {
                                "متوسط تقييماتك المحفوظة عبر ${savedCritiques.size} رسمة مقيّمة."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SkillRadarChart(skills = avgSkills)
                    }
                }
            }

            item {
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeaderRow(title = "نشاط التدريب الأسبوعي")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VermilionRed.copy(alpha = 0.12f))
                                    .padding(10.dp),
                            ) {
                                Column {
                                    Text("$streakDays يوم", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = VermilionRed)
                                    Text("سلسلة الالتزام", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DraftingBlue.copy(alpha = 0.12f))
                                    .padding(10.dp),
                            ) {
                                Column {
                                    Text("$totalMinutes دقيقة", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = DraftingBlue)
                                    Text("إجمالي التدريب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(JadeSuccess.copy(alpha = 0.12f))
                                    .padding(10.dp),
                            ) {
                                Column {
                                    Text("$bootcampDaysDone/30", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = JadeSuccess)
                                    Text("مخيم الاحتراف", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        WeeklyActivityHeatmap(logs = practiceLogs)
                    }
                }
            }

            // Rank Roadmap
            item {
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeaderRow(title = "مسارك إلى المانجاكا المحترف")
                        MangakaRanks.forEach { r ->
                            val reached = totalXp >= r.minXp
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                HankoBadge(
                                    label = r.japaneseKanji,
                                    containerColor = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (reached) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 34.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = r.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${r.minXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (reached) {
                                    Text(
                                        text = "مكتسب ✓",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = JadeSuccess,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Module Mastery Bars
            item {
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionHeaderRow(title = "إتقان المحاور الستة")
                        modules.forEachIndexed { idx, mod ->
                            val modLessons = allLessons.filter { it.moduleId == mod.id }
                            val done = modLessons.count { lessonProgress[it.id]?.isCompleted == true }
                            val pct = if (modLessons.isEmpty()) 0 else (done * 100) / modLessons.size
                            val barColor = when (idx % 3) {
                                0 -> MaterialTheme.colorScheme.primary
                                1 -> DraftingBlue
                                else -> JadeSuccess
                            }
                            SkillProgressBar(
                                label = mod.title,
                                score = pct,
                                barColor = barColor,
                            )
                        }
                    }
                }
            }

            // Critique Portfolio Gallery
            item {
                SectionHeaderRow(title = "معرض رسوماتك المقيّمة (${savedCritiques.size})")
            }

            if (savedCritiques.isEmpty()) {
                item {
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Draw,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = "لم ترفع أي رسمة بعد",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "اذهب إلى تبويب «المصحّح» وارفع أول واجب ليُحفظ هنا مع تقرير الأخطاء والدرجة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(savedCritiques, key = { it.id }) { item ->
                    MangaPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSavedCritique(item) }
                            .testTag("portfolio_item_${item.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                AsyncImage(
                                    model = File(item.imagePath),
                                    contentDescription = item.lessonTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = item.lessonTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = dateFormat.format(Date(item.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${item.report.overallScore}/100 • ${item.report.issues.size} ملاحظات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = gradeColor(item.report.grade),
                                )
                            }
                            HankoBadge(
                                label = item.report.grade,
                                containerColor = gradeColor(item.report.grade),
                                size = 38.dp,
                            )
                            IconButton(
                                onClick = { onDeleteCritique(item) },
                                modifier = Modifier.testTag("delete_critique_${item.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف التقييم",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Studio Preferences
            item {
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeaderRow(title = "إعدادات الاستوديو والصوت")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null)
                                Text("الوضع الليلي للاستوديو", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { onToggleDarkTheme() },
                                modifier = Modifier.testTag("toggle_dark_theme_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null)
                                Text("قراءة التقييم تلقائياً بصوت السينسي", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(
                                checked = autoSpeakSensei,
                                onCheckedChange = onToggleAutoSpeak,
                                modifier = Modifier.testTag("toggle_auto_speak_switch"),
                            )
                        }

                        Text(
                            text = "محرّك الصوت النشط: $selectedVoiceLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = DraftingBlue,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            VoicePreset.entries.forEach { preset ->
                                val active = voicePreset == preset
                                Surface(
                                    onClick = { onSelectVoicePreset(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) VermilionRed else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_preset_${preset.name.lowercase()}"),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = preset.arabicLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null)
                                Text(
                                    text = "سرعة صوت السينسي: ${String.format(Locale.US, "%.2fx", speechRate)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Slider(
                                value = speechRate,
                                onValueChange = onSpeechRateChange,
                                valueRange = 0.7f..1.4f,
                                modifier = Modifier.testTag("speech_rate_slider"),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "نعومة وطبقة الصوت (Pitch): ${String.format(Locale.US, "%.2f", speechPitch)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Slider(
                                value = speechPitch,
                                onValueChange = onSpeechPitchChange,
                                valueRange = 0.8f..1.2f,
                                modifier = Modifier.testTag("speech_pitch_slider"),
                            )
                        }

                        Surface(
                            onClick = onTestVoice,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_voice_button"),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "▶ اختبر صوت سينسي رين الآن",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
