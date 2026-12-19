package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumVisuals
import com.example.data.local.LessonProgressEntity
import com.example.model.Lesson
import com.example.model.SavedCritique
import com.example.model.VisualPlate
import com.example.model.rankForXp
import com.example.ui.components.AiDemoNoticeBanner
import com.example.ui.components.AnimatedSenseiActor
import com.example.ui.components.DifficultyChip
import com.example.ui.components.FullscreenPlateLightbox
import com.example.ui.components.HankoBadge
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SenseiMood
import com.example.ui.components.SpeakButton
import com.example.ui.components.TutorialPlateCard
import com.example.ui.components.gradeColor
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import com.example.viewmodel.StudioTool

@Composable
fun HomeScreen(
    allLessons: List<Lesson>,
    lessonProgress: Map<String, LessonProgressEntity>,
    savedCritiques: List<SavedCritique>,
    totalXp: Int,
    streakDays: Int,
    bootcampDaysDone: Int,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onSpeakText: (String, String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenTool: (StudioTool) -> Unit,
    onOpenLessonsTab: () -> Unit,
    onOpenCritiqueTab: () -> Unit,
    onOpenSenseiTab: () -> Unit,
    onOpenSavedCritique: (SavedCritique) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rank = rankForXp(totalXp)
    val completedCount = lessonProgress.values.count { it.isCompleted }
    val nextLesson = allLessons.firstOrNull { lessonProgress[it.id]?.isCompleted != true }
        ?: allLessons.first()
    val avgScore = if (savedCritiques.isEmpty()) 0 else {
        savedCritiques.map { it.report.overallScore }.average().toInt()
    }
    val xpRange = (rank.maxXp - rank.minXp).coerceAtLeast(1)
    val xpFraction = ((totalXp - rank.minXp).toFloat() / xpRange).coerceIn(0.05f, 1f)
    val dailySenseiLine = "أهلاً يا بطل المانجا! قاعدة اليوم من استوديو طوكيو: ابدأ دائماً بالخطوط الإرشادية الزرقاء الخفيفة، فالتحبير الجميل يُبنى على أساس هندسي متوازن لا على الحظ."

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Editorial Hero Studio Card
            item {
                MangaPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                    cornerRadius = 18.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_hero),
                            contentDescription = stringResource(R.string.hero_banner_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            SumiInk.copy(alpha = 0.90f),
                                            SumiInk.copy(alpha = 0.65f),
                                            SumiInk.copy(alpha = 0.25f),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                HankoBadge(
                                    label = rank.japaneseKanji,
                                    containerColor = VermilionRed,
                                    size = 40.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "استوديو مانجا سينسي",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "رتبتك: ${rank.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF3ECE0),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (streakDays > 0) VermilionRed else Color.White.copy(alpha = 0.22f),
                                ) {
                                    Text(
                                        text = if (streakDays > 0) "🔥 $streakDays يوم" else "ابدأ سلسلتك",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "$totalXp نقطة خبرة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "$completedCount / ${allLessons.size} درس مكتمل",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFD8D3),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.25f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(xpFraction)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(VermilionRed)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickStatTile(
                        label = "الدروس",
                        value = "$completedCount/${allLessons.size}",
                        icon = Icons.Rounded.MenuBook,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    QuickStatTile(
                        label = "التقييمات",
                        value = "${savedCritiques.size}",
                        icon = Icons.Rounded.Draw,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    QuickStatTile(
                        label = "المتوسط",
                        value = if (avgScore > 0) "$avgScore%" else "--",
                        icon = Icons.Rounded.CheckCircle,
                        accent = Color(0xFF1B7F5A),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Pro Artist Studio Toolkit Hub (What every beginner & pro needs!)
            item {
                SectionHeaderRow(title = "مختبر أدوات المانجاكا")
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StudioToolTile(
                            title = "لوحة G-Pen الحيّة",
                            subtitle = "مسودة زرقاء • مرآة • B4",
                            icon = Icons.Rounded.Draw,
                            accent = VermilionRed,
                            onClick = { onOpenTool(StudioTool.SKETCHPAD) },
                            testTag = "tool_sketchpad_tile",
                            modifier = Modifier.weight(1f),
                        )
                        StudioToolTile(
                            title = "مختبر الإضاءة والظل",
                            subtitle = "Beta • سكرينتون • Kakeami",
                            icon = Icons.Rounded.LightMode,
                            accent = Color(0xFFD9820B),
                            onClick = { onOpenTool(StudioTool.LIGHT_LAB) },
                            testTag = "tool_light_lab_tile",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StudioToolTile(
                            title = "مؤقّت الجيستشر",
                            subtitle = "تحديات 30ث حتى 10د",
                            icon = Icons.Rounded.Timer,
                            accent = DraftingBlue,
                            onClick = { onOpenTool(StudioTool.GESTURE_TIMER) },
                            testTag = "tool_gesture_timer_tile",
                            modifier = Modifier.weight(1f),
                        )
                        StudioToolTile(
                            title = "مصنع الشخصيات",
                            subtitle = "ولّد أفكاراً ومشاهد",
                            icon = Icons.Rounded.Casino,
                            accent = JadeSuccess,
                            onClick = { onOpenTool(StudioTool.PROMPT_FORGE) },
                            testTag = "tool_prompt_forge_tile",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StudioToolTile(
                            title = "مصمّم صفحة Name",
                            subtitle = "كوما • فقاعات • تأثيرات",
                            icon = Icons.Rounded.ViewQuilt,
                            accent = Color(0xFF7C3AED),
                            onClick = { onOpenTool(StudioTool.NAME_COMPOSER) },
                            testTag = "tool_name_composer_tile",
                            modifier = Modifier.weight(1f),
                        )
                        StudioToolTile(
                            title = "مخيم 30 يوماً",
                            subtitle = "إنجازك: $bootcampDaysDone / 30 يوم",
                            icon = Icons.Rounded.CalendarMonth,
                            accent = Color(0xFF0F766E),
                            onClick = { onOpenTool(StudioTool.TRAINING_PLAN) },
                            testTag = "tool_training_plan_tile",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    MangaPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tool_visual_atlas_card"),
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        onClick = { onOpenTool(StudioTool.VISUAL_ATLAS) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VermilionRed),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Collections,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "موسوعة 5,153 صورة شرح ذكية",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = "5,140 مخططاً متحركاً (10 أقسام) + 13 لوحة فاخرة • أنيميشن وشرح ذكي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    MangaPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tool_pro_guide_card"),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                        onClick = { onOpenTool(StudioTool.PRO_GUIDE) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "دليل المانجاكا والمصطلحات اليابانية",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = "الريش (G-Pen / Maru) • مقاس B4 • قاموس Aori / Koma بالصوت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }

            // Speaking Sensei Card
            item {
                MangaPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AnimatedSenseiActor(
                                isSpeaking = isSpeaking && activeUtteranceTag == "home_sensei",
                                mood = if (isSpeaking && activeUtteranceTag == "home_sensei") SenseiMood.TALKING else SenseiMood.EXCITED,
                                size = 66.dp,
                                showMoodChip = true,
                                onInteractSpeak = { line -> onSpeakText(line, "home_sensei") },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "سينسي رين",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    DifficultyChip(
                                        label = "مدرّب ناطق",
                                        accentColor = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "نصيحة اليوم من الاستوديو",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Text(
                                text = dailySenseiLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SpeakButton(
                                isActive = isSpeaking && activeUtteranceTag == "home_sensei",
                                label = "استمع للسينسي",
                                onClick = { onSpeakText(dailySenseiLine, "home_sensei") },
                                modifier = Modifier.weight(1f),
                                testTag = "home_sensei_speak_button",
                            )
                            Surface(
                                onClick = onOpenSenseiTab,
                                modifier = Modifier.testTag("home_sensei_chat_button"),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "اسأله صوتياً",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary AI Critique Action
            item {
                MangaPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_critique_cta_card"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    onClick = onOpenCritiqueTab,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "صحّح رسمتك الآن",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "ارفع صورة واجبك لتحديد الأخطاء بدقة بدبابيس تفاعلية وتوجيه صوتي ونصي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Continue Learning Card
            item {
                SectionHeaderRow(
                    title = "واصل رحلتك للاحتراف",
                    actionLabel = "كل الدروس",
                    onActionClick = onOpenLessonsTab,
                )
                Spacer(modifier = Modifier.height(8.dp))
                MangaPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_continue_lesson_card"),
                    onClick = { onOpenLesson(nextLesson.id) },
                ) {
                    Column {
                        Image(
                            painter = painterResource(
                                id = CurriculumVisuals.primaryPlateFor(nextLesson)
                            ),
                            contentDescription = nextLesson.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        )
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DifficultyChip(
                                    label = nextLesson.difficulty.arabicLabel,
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                )
                                Text(
                                    text = "${nextLesson.durationMinutes} دقيقة • +${nextLesson.difficulty.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = nextLesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = nextLesson.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Button(
                                onClick = { onOpenLesson(nextLesson.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("continue_lesson_button"),
                            ) {
                                Text(
                                    text = "▶ شاهد فيديو الدرس (5 دقائق) والواجب",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            // Recent Critique Preview
            if (savedCritiques.isNotEmpty()) {
                item {
                    val latest = savedCritiques.first()
                    SectionHeaderRow(title = "آخر تقييم محفوظ")
                    Spacer(modifier = Modifier.height(8.dp))
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenSavedCritique(latest) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HankoBadge(
                                label = latest.report.grade,
                                containerColor = gradeColor(latest.report.grade),
                                size = 46.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = latest.lessonTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "النتيجة: ${latest.report.overallScore}/100 • ${latest.report.issues.size} ملاحظات تصحيحية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                var zoomedHomePlate by remember { mutableStateOf<VisualPlate?>(null) }
                val studioGallery = remember {
                    listOf(
                        VisualPlate(R.drawable.img_tutorial_line_control, "إتقان قلم G-Pen وتباين السماكة والخط الواثق"),
                        VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "منظور النقطة الواحدة: ممر مدرسة يابانية"),
                        VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "منظور النقاط الثلاث: أبراج Aori و Fukan"),
                        VisualPlate(R.drawable.img_tutorial_clothing_shoes, "قاموس الطيات الـ 4 وبناء الأحذية والـ Boots"),
                        VisualPlate(R.drawable.img_tutorial_head_angles, "زوايا دوران الرأس الـ5 (Aori / Fukan / 3/4)"),
                        VisualPlate(R.drawable.img_tutorial_lighting_shading, "الإضاءة الدرامية وتدرّج الـ Kakeami و Beta"),
                        VisualPlate(R.drawable.img_tutorial_eyes_expressions, "تعبيرات العيون الـ6 من البناء للتحبير"),
                        VisualPlate(R.drawable.img_tutorial_body_action, "مقياس 7 رؤوس وخط الحركة القتالي"),
                        VisualPlate(R.drawable.img_tutorial_hands_feet, "تشريح الأيدي بـ4 وضعيات ومفاصل حمراء"),
                        VisualPlate(R.drawable.img_tutorial_hair_clothes, "دوامة الشعر ونقاط شدّ الملابس"),
                        VisualPlate(R.drawable.img_tutorial_panels_inking, "إخراج البانلز ومسار القراءة والسكرينتون"),
                        VisualPlate(R.drawable.img_lesson_perspective, "منظور النقطتين للشوارع اليابانية"),
                        VisualPlate(R.drawable.img_lesson_anatomy, "بناء الرأس بطريقة لوميس"),
                    )
                }
                zoomedHomePlate?.let { plate ->
                    FullscreenPlateLightbox(
                        imageRes = plate.imageRes,
                        caption = plate.caption,
                        onDismiss = { zoomedHomePlate = null },
                    )
                }
                SectionHeaderRow(
                    title = "مكتبة اللوحات (13 فاخرة + 5,140 تفاعلية)",
                    actionLabel = "افتح الموسوعة",
                    onActionClick = { onOpenTool(StudioTool.VISUAL_ATLAS) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(studioGallery) { plate ->
                        TutorialPlateCard(
                            imageRes = plate.imageRes,
                            caption = plate.caption,
                            imageHeight = 140.dp,
                            modifier = Modifier.width(220.dp),
                            onClick = { zoomedHomePlate = plate },
                        )
                    }
                }
            }

            item {
                AiDemoNoticeBanner()
            }
        }
    }
}

@Composable
private fun QuickStatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    MangaPanelCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StudioToolTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    MangaPanelCard(
        modifier = modifier.testTag(testTag),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = accent.copy(alpha = 0.28f),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
