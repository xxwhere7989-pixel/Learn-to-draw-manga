package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CritiqueIssue
import com.example.model.IssueSeverity
import com.example.model.Lesson
import com.example.model.SavedCritique
import com.example.ui.components.AiDemoNoticeBanner
import com.example.ui.components.CritiqueAnnotationImage
import com.example.ui.components.DifficultyChip
import com.example.ui.components.HankoBadge
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SkillProgressBar
import com.example.ui.components.SpeakButton
import com.example.ui.components.gradeColor
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed
import com.example.viewmodel.CritiqueUiState
import java.io.File

@Composable
fun CritiqueScreen(
    allLessons: List<Lesson>,
    draftImagePath: String?,
    draftLessonId: String?,
    draftNote: String,
    critiqueState: CritiqueUiState,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    isListening: Boolean,
    voiceStatusMessage: String?,
    onDrawingPicked: (android.net.Uri) -> Unit,
    onSelectLesson: (String?) -> Unit,
    onNoteChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onReset: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStartVoiceNote: () -> Unit,
    onStopVoiceNote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showPins by remember { mutableStateOf(true) }
    var showGrid by remember { mutableStateOf(false) }
    var selectedIssueIndex by remember { mutableStateOf<Int?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedIssueIndex = null
            onDrawingPicked(uri)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceNote()
    }

    val triggerMicInput = {
        if (isListening) {
            onStopVoiceNote()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                onStartVoiceNote()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "المصحّح الذكي للرسومات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "ارفع صورة رسمتك أو واجبك، وسيقوم سينسي رين بفحصها وتحديد الأخطاء بدقة بدبابيس تفاعلية مع توجيه صوتي ونصي.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                AiDemoNoticeBanner()
            }

            when (critiqueState) {
                is CritiqueUiState.ShowingResult -> {
                    val saved = critiqueState.critique
                    val report = saved.report
                    val speakTag = "critique_${saved.id}"

                    item {
                        CritiqueAnnotationImage(
                            imagePath = saved.imagePath,
                            issues = report.issues,
                            selectedIssueIndex = selectedIssueIndex,
                            showPins = showPins,
                            showProportionGrid = showGrid,
                            onPinSelected = { idx ->
                                selectedIssueIndex = if (selectedIssueIndex == idx) null else idx
                            },
                            onTogglePins = { showPins = !showPins },
                            onToggleGrid = { showGrid = !showGrid },
                        )
                    }

                    // Overall Score + Voice Feedback Card
                    item {
                        MangaPanelCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    HankoBadge(
                                        label = report.grade,
                                        containerColor = gradeColor(report.grade),
                                        size = 56.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "الدرجة: ${report.overallScore} / 100",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            if (report.isSampleDemo) {
                                                DifficultyChip(
                                                    label = "نموذج تجريبي",
                                                    accentColor = DraftingBlue,
                                                )
                                            }
                                        }
                                        Text(
                                            text = saved.lessonTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Text(
                                    text = report.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )

                                SpeakButton(
                                    isActive = isSpeaking && activeUtteranceTag == speakTag,
                                    label = "استمع لتقييم السينسي بالصوت",
                                    onClick = { onSpeakText(report.spokenFeedback.ifBlank { report.summary }, speakTag) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "critique_speak_feedback_button",
                                )
                            }
                        }
                    }

                    // 5-Skill Breakdown
                    item {
                        MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SectionHeaderRow(title = "تحليل المهارات الخمس")
                                SkillProgressBar("النسب والتشريح", report.skills.proportions, MaterialTheme.colorScheme.primary)
                                SkillProgressBar("المنظور والعمق", report.skills.perspective, DraftingBlue)
                                SkillProgressBar("جودة الخط والتحبير", report.skills.lineQuality, MaterialTheme.colorScheme.secondary)
                                SkillProgressBar("الديناميكية والحركة", report.skills.dynamics, JadeSuccess)
                                SkillProgressBar("التظليل والتفاصيل", report.skills.shading, Color(0xFFD9820B))
                            }
                        }
                    }

                    // Pinpointed Mistakes List
                    item {
                        SectionHeaderRow(title = "الأخطاء المكتشفة (${report.issues.size})")
                    }

                    items(report.issues, key = { it.index }) { issue ->
                        val isHighlighted = selectedIssueIndex == issue.index
                        IssueDetailCard(
                            issue = issue,
                            isHighlighted = isHighlighted,
                            isSpeaking = isSpeaking && activeUtteranceTag == "issue_${saved.id}_${issue.index}",
                            onClick = { selectedIssueIndex = issue.index },
                            onSpeak = {
                                onSpeakText(
                                    "ملاحظة رقم ${issue.index}: ${issue.title}. ${issue.explanation}. طريقة التصحيح: ${issue.fixStep}",
                                    "issue_${saved.id}_${issue.index}",
                                )
                            },
                        )
                    }

                    // Strengths
                    if (report.strengths.isNotEmpty()) {
                        item {
                            MangaPanelCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = JadeSuccess.copy(alpha = 0.08f),
                                borderColor = JadeSuccess.copy(alpha = 0.4f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = JadeSuccess,
                                        )
                                        Text(
                                            text = "نقاط القوة في رسمتك",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    report.strengths.forEach { s ->
                                        Text(
                                            text = "• $s",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Next Practice Drills
                    if (report.nextDrills.isNotEmpty()) {
                        item {
                            MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FitnessCenter,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "تمارين مقترحة لتطوير مستواك",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                    report.nextDrills.forEach { d ->
                                        Text(
                                            text = "• $d",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Evaluate Another Drawing
                    item {
                        OutlinedButton(
                            onClick = {
                                selectedIssueIndex = null
                                onReset()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("critique_new_drawing_button"),
                        ) {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("تقييم رسمة جديدة", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                else -> {
                    // Upload / Draft Flow
                    item {
                        MangaPanelCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_drawing_card"),
                            borderColor = if (draftImagePath != null) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            },
                        ) {
                            if (draftImagePath != null) {
                                Column {
                                    AsyncImage(
                                        model = File(draftImagePath),
                                        contentDescription = stringResource(R.string.upload_drawing_desc),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3f),
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "تم اختيار صورة واجبك بنجاح",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = JadeSuccess,
                                        )
                                        Text(
                                            text = "تغيير الصورة",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.UploadFile,
                                            contentDescription = stringResource(R.string.upload_drawing_desc),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                    Text(
                                        text = "اضغط لرفع صورة رسمتك من المعرض",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "صوّر ورقة الواجب بإضاءة واضحة، ثم اخترها من هنا عبر منتقي الصور الآمن.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhotoLibrary,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = "اختيار صورة",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Target Lesson Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "ما هو التمرين الذي رسمته؟ (اختياري)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = draftLessonId == null,
                                        onClick = { onSelectLesson(null) },
                                        label = { Text("تمرين حر") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                                items(allLessons, key = { it.id }) { lesson ->
                                    FilterChip(
                                        selected = draftLessonId == lesson.id,
                                        onClick = { onSelectLesson(lesson.id) },
                                        label = { Text(lesson.title, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    // Student Voice / Text Note
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "اسأل السينسي عن نقطة معيّنة في رسمتك",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = triggerMicInput,
                                    modifier = Modifier.testTag("critique_mic_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isListening) VermilionRed else MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                            contentDescription = stringResource(R.string.mic_input_desc),
                                            tint = if (isListening) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = voiceStatusMessage != null) {
                                voiceStatusMessage?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draftNote,
                                onValueChange = onNoteChange,
                                placeholder = {
                                    Text("مثال: أحس أن العين البعيدة أو خطوط المبنى فيها خطأ...")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("critique_note_input"),
                                shape = RoundedCornerShape(12.dp),
                                minLines = 2,
                                maxLines = 4,
                            )
                        }
                    }

                    // Error State
                    if (critiqueState is CritiqueUiState.Error) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = critiqueState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }
                    }

                    // Analyze Action Button
                    item {
                        val isAnalyzing = critiqueState is CritiqueUiState.Analyzing
                        Button(
                            onClick = onAnalyze,
                            enabled = !isAnalyzing && draftImagePath != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("analyze_drawing_button"),
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = "سينسي رين يفحص رسمتك الآن...",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "بدء التصحيح الذكي والتقييم الصوتي",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }

                    // Sensei encouragement footer
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sensei_avatar),
                                contentDescription = stringResource(R.string.sensei_avatar_desc),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape),
                            )
                            Text(
                                text = "كل مانجاكا محترف بدأ بأخطاء بسيطة؛ المهم أن تراها بوضوح وتصلحها في التمرين التالي!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IssueDetailCard(
    issue: CritiqueIssue,
    isHighlighted: Boolean,
    isSpeaking: Boolean,
    onClick: () -> Unit,
    onSpeak: () -> Unit,
) {
    val severityColor = when (issue.severity) {
        IssueSeverity.HIGH -> VermilionRed
        IssueSeverity.MEDIUM -> Color(0xFFD9820B)
        IssueSeverity.LOW -> DraftingBlue
    }

    MangaPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("critique_issue_card_${issue.index}"),
        containerColor = if (isHighlighted) {
            severityColor.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        borderColor = if (isHighlighted) severityColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        borderWidth = if (isHighlighted) 2.dp else 1.25.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HankoBadge(
                    label = issue.index.toString(),
                    containerColor = severityColor,
                    size = 32.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = issue.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    DifficultyChip(
                        label = issue.severity.arabicLabel,
                        accentColor = severityColor,
                    )
                }
            }

            Text(
                text = "الملاحظة: ${issue.explanation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = JadeSuccess.copy(alpha = 0.10f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "كيف تصلحها: ${issue.fixStep}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp),
                )
            }

            SpeakButton(
                isActive = isSpeaking,
                label = "استمع لشرح التصحيح",
                onClick = onSpeak,
                testTag = "speak_issue_${issue.index}",
            )
        }
    }
}
