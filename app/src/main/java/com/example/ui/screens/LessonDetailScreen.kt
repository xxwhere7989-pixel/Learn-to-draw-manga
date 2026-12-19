package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumVisuals
import com.example.model.Lesson
import com.example.model.VisualPlate
import com.example.ui.components.DifficultyChip
import com.example.ui.components.FullscreenPlateLightbox
import com.example.ui.components.InteractiveLessonDiagram
import com.example.ui.components.MangaLessonVideoPlayer
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SpeakButton
import com.example.ui.components.TutorialPlateCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed

@Composable
fun LessonDetailScreen(
    lesson: Lesson,
    isCompleted: Boolean,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onBack: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStopSpeech: () -> Unit,
    onToggleComplete: () -> Unit,
    onUploadAssignment: () -> Unit,
    onOpenAtlas: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var showVideoPlayer by remember(lesson.id) { mutableStateOf(true) }
    var zoomedPlate by remember { mutableStateOf<VisualPlate?>(null) }
    val lessonPlates = remember(lesson.id) { CurriculumVisuals.platesFor(lesson) }

    val fullLessonNarration = buildString {
        append(lesson.title).append(". ")
        append(lesson.senseiIntro).append(" ")
        lesson.sections.forEach { sec ->
            append(sec.heading).append(". ").append(sec.content).append(" ")
        }
        append("والآن الواجب العملي: ").append(lesson.assignment.title).append(". ")
        append(lesson.assignment.description)
    }

    zoomedPlate?.let { plate ->
        FullscreenPlateLightbox(
            imageRes = plate.imageRes,
            caption = plate.caption,
            onDismiss = { zoomedPlate = null },
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar with Back
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back_desc),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DifficultyChip(
                                label = lesson.difficulty.arabicLabel,
                                accentColor = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${lesson.durationMinutes} دقيقة • +${lesson.difficulty.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Mode Switch: Animated Video Lesson vs Manual Step Lab
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = showVideoPlayer,
                        onClick = { showVideoPlayer = true },
                        label = { Text("فيديو الشرح بالأنيميشن") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                        ),
                        modifier = Modifier.testTag("lesson_mode_video_chip"),
                    )
                    FilterChip(
                        selected = !showVideoPlayer,
                        onClick = {
                            onStopSpeech()
                            showVideoPlayer = false
                        },
                        label = { Text("الخطوات اليدوية") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                        ),
                        modifier = Modifier.testTag("lesson_mode_lab_chip"),
                    )
                }
            }

            // Animated Video Player OR Manual Step Diagram
            item {
                if (showVideoPlayer) {
                    MangaLessonVideoPlayer(
                        lesson = lesson,
                        isSpeaking = isSpeaking,
                        onSpeakScene = onSpeakText,
                        onStopSpeech = onStopSpeech,
                        onOpenRelatedAtlas = onOpenAtlas,
                    )
                } else {
                    InteractiveLessonDiagram(diagramType = lesson.diagramType)
                }
            }

            // Rich Multi-Plate Visual Gallery ("الشرح بالصور التوضيحية")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        SectionHeaderRow(title = "اللوحات التوضيحية للدرس (${lessonPlates.size} صور)")
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(lessonPlates) { plate ->
                            TutorialPlateCard(
                                imageRes = plate.imageRes,
                                caption = plate.caption,
                                imageHeight = 165.dp,
                                modifier = Modifier.width(260.dp),
                                onClick = { zoomedPlate = plate },
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAtlas,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_open_atlas_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Collections,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تصفّح مئات الصور المتحركة لهذا الدرس (موسوعة 5,153 لوحة)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            // Sensei Voice Intro Card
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
                            Image(
                                painter = painterResource(id = R.drawable.img_sensei_avatar),
                                contentDescription = stringResource(R.string.sensei_avatar_desc),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "شرح سينسي رين بالصوت",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = lesson.senseiIntro,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        SpeakButton(
                            isActive = isSpeaking && activeUtteranceTag == "lesson_full_${lesson.id}",
                            label = "استمع للدرس كاملاً بصوت السينسي",
                            onClick = { onSpeakText(fullLessonNarration, "lesson_full_${lesson.id}") },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "lesson_speak_full_button",
                        )
                    }
                }
            }

            // Primary Educational Reference Plate (zoomable)
            lessonPlates.firstOrNull()?.let { firstPlate ->
                item {
                    TutorialPlateCard(
                        imageRes = firstPlate.imageRes,
                        caption = "لوحة مرجعية رئيسية: ${firstPlate.caption}",
                        imageHeight = 220.dp,
                        onClick = { zoomedPlate = firstPlate },
                    )
                }
            }

            // Deep Multi-Section Curriculum Content (with bespoke zoomable image per section!)
            itemsIndexed(lesson.sections) { idx, section ->
                val secTag = "lesson_${lesson.id}_sec_$idx"
                val sectionPlate = remember(lesson.id, idx) {
                    CurriculumVisuals.plateForSection(lesson, section, idx)
                }
                MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            SpeakButton(
                                isActive = isSpeaking && activeUtteranceTag == secTag,
                                label = "استمع",
                                onClick = { onSpeakText("${section.heading}. ${section.content}", secTag) },
                                testTag = "speak_section_$idx",
                            )
                        }

                        TutorialPlateCard(
                            imageRes = sectionPlate.imageRes,
                            caption = sectionPlate.caption,
                            imageHeight = 165.dp,
                            onClick = { zoomedPlate = sectionPlate },
                        )

                        Text(
                            text = section.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        section.proTip?.let { tip ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AmberGold.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "سرّ المحترفين: $tip",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        section.commonMistake?.let { mistake ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VermilionRed.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, VermilionRed.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = VermilionRed,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "خطأ شائع تجنّبه: $mistake",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Practical Assignment Card
            item {
                MangaPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "الواجب العملي للدرس",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = lesson.assignment.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Text(
                            text = lesson.assignment.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = "معايير التقييم (${lesson.assignment.estimatedMinutes} دقيقة):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            lesson.assignment.checklist.forEach { itemText ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Text(
                                        text = itemText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onUploadAssignment,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upload_assignment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "ارفع واجبك للتصحيح الذكي",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        OutlinedButton(
                            onClick = onToggleComplete,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (isCompleted) JadeSuccess else MaterialTheme.colorScheme.secondary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mark_lesson_complete_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isCompleted) JadeSuccess else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (isCompleted) "تم إكمال الدرس ✓" else "تحديد الدرس كمكتمل (+${lesson.difficulty.xpReward} XP)",
                                color = if (isCompleted) JadeSuccess else MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
