package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.ChatMessage
import com.example.model.DiagramType
import com.example.model.VisualPlate
import com.example.ui.components.AiDemoNoticeBanner
import com.example.ui.components.AnimatedSenseiActor
import com.example.ui.components.DifficultyChip
import com.example.ui.components.FullscreenPlateLightbox
import com.example.ui.components.InteractiveLessonDiagram
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SenseiMood
import com.example.ui.components.SpeakButton
import com.example.ui.components.TutorialPlateCard
import com.example.ui.components.resolveTutorialDrawable
import com.example.ui.theme.VermilionRed

private val quickQuestions = listOf(
    "شلون أرسم الأحذية وأنواع الطيات؟",
    "اشرح لي منظور النقطة الواحدة لغرفة وممر",
    "اشرح لي زوايا الرأس الخمس Aori و Fukan",
    "شلون أظلل بالضوء والظل والـ Kakeami؟",
    "اشرح لي رسم العيون والتعبيرات بالصور",
    "شلون أرسم اليد والأصابع بسهولة؟",
    "اشرح لي منظور النقطتين للشوارع",
    "كيف أرسم خط الحركة والجسم؟",
    "سرّ انسياب الشعر وطيات الملابس؟",
    "كيف أوزّع البانلز في صفحة المانجا؟",
)

@Composable
fun SenseiChatScreen(
    messages: List<ChatMessage>,
    isSending: Boolean,
    chatError: String?,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    isListening: Boolean,
    voiceStatusMessage: String?,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onSpeakText: (String, String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var zoomedPlate by remember { mutableStateOf<VisualPlate?>(null) }
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartListening()
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    zoomedPlate?.let { plate ->
        FullscreenPlateLightbox(
            imageRes = plate.imageRes,
            caption = plate.caption,
            onDismiss = { zoomedPlate = null },
        )
    }

    val toggleMic = {
        if (isListening) {
            onStopListening()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) onStartListening() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Sensei Header Card
            MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AnimatedSenseiActor(
                        isSpeaking = isSpeaking,
                        mood = when {
                            isListening -> SenseiMood.THINKING
                            isSpeaking -> SenseiMood.TALKING
                            else -> SenseiMood.IDLE
                        },
                        size = 54.dp,
                        showMoodChip = true,
                        onInteractSpeak = { line -> onSpeakText(line, "chat_sensei_tap") },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سينسي رين — يتفاعل بالصوت والصور",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = when {
                                isListening -> "يستمع إلى سؤالك الصوتي الآن..."
                                isSpeaking -> "يتحدّث ويشرح الآن..."
                                else -> "اسأله بالصوت أو الكتابة وسيرسل لك لوحة توضيحية ومخططاً!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isListening || isSpeaking) VermilionRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("clear_chat_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "مسح المحادثة",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            AiDemoNoticeBanner()

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (messages.isEmpty()) {
                    item {
                        MangaPanelCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "أهلاً بك في مكتبي! اسألني عن أي موضوع بالمانجا (العيون، الوجه، الأيدي، الجسم، المنظور، الشعر، الملابس، أو البانلز)، وسأجيبك بصورة مرجعية قابلة للتكبير ومخطط خطوات تفاعلي وشرح صوتي!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                TutorialPlateCard(
                                    imageRes = R.drawable.img_tutorial_eyes_expressions,
                                    caption = "مثال: اطلب من السينسي شرح العيون أو الأيدي أو المنظور وسيرفق لك اللوحة المناسبة",
                                    imageHeight = 140.dp,
                                    onClick = {
                                        zoomedPlate = VisualPlate(
                                            R.drawable.img_tutorial_eyes_expressions,
                                            "تعبيرات العيون من البناء الأزرق إلى التحبير"
                                        )
                                    },
                                )
                                SpeakButton(
                                    isActive = isSpeaking && activeUtteranceTag == "sensei_welcome",
                                    label = "استمع للترحيب",
                                    onClick = {
                                        onSpeakText(
                                            "أهلاً بك في استوديو مانجا سينسي! اسألني بالصوت أو الكتابة وسأشرح لك كل خطوة بالصور والمخططات التفاعلية.",
                                            "sensei_welcome",
                                        )
                                    },
                                )
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            isSpeaking = isSpeaking && activeUtteranceTag == "msg_${msg.id}",
                            onSpeak = { onSpeakText(msg.text, "msg_${msg.id}") },
                            onZoomPlate = { zoomedPlate = it },
                            onOpenLesson = onOpenLesson,
                        )
                    }
                }

                if (isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp),
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "سينسي رين يجهّز الشرح والصورة التوضيحية...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Quick Question Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickQuestions) { q ->
                    Surface(
                        onClick = { onSendMessage(q) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Text(
                            text = q,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            maxLines = 1,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = voiceStatusMessage != null || chatError != null) {
                Text(
                    text = voiceStatusMessage ?: chatError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (chatError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }

            // Input Row with Mic + Text + Send
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = toggleMic,
                    modifier = Modifier.testTag("sensei_mic_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isListening) VermilionRed else MaterialTheme.colorScheme.secondaryContainer
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.mic_input_desc),
                            tint = if (isListening) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("اسأل السينسي وسيرد بالصورة والشرح...") },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensei_chat_input"),
                )

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isSending,
                    modifier = Modifier.testTag("sensei_send_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال",
                            tint = if (inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onZoomPlate: (VisualPlate) -> Unit,
    onOpenLesson: (String) -> Unit,
) {
    val isUser = message.isFromUser
    val plateRes = resolveTutorialDrawable(message.imageResKey)
    val diagramType = message.diagramTypeName?.let { name ->
        DiagramType.entries.firstOrNull { it.name == name }
    }
    var showInlineDiagram by remember(message.id) { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = if (isUser) 290.dp else 340.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 4.dp else 16.dp,
                bottomEnd = if (isUser) 16.dp else 4.dp,
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!isUser && message.isSampleDemo) {
                    DifficultyChip(
                        label = "رد تعليمي تجريبي مصوّر",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                    )
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                )

                // Attached Tutorial Illustration Plate (tap to pinch-zoom fullscreen!)
                if (!isUser && plateRes != null) {
                    val caption = message.imageCaption ?: "لوحة توضيحية من سينسي رين"
                    TutorialPlateCard(
                        imageRes = plateRes,
                        caption = caption,
                        imageHeight = 165.dp,
                        onClick = { onZoomPlate(VisualPlate(plateRes, caption)) },
                    )
                }

                // Expandable Inline Interactive Diagram
                if (!isUser && diagramType != null) {
                    Surface(
                        onClick = { showInlineDiagram = !showInlineDiagram },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Draw,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (showInlineDiagram) "إخفاء المخطط التفاعلي" else "ارسمها لي خطوة بخطوة (تفاعلي)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    AnimatedVisibility(visible = showInlineDiagram) {
                        InteractiveLessonDiagram(diagramType = diagramType)
                    }
                }

                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SpeakButton(
                            isActive = isSpeaking,
                            label = "استمع",
                            onClick = onSpeak,
                        )
                        message.relatedLessonId?.let { lessonId ->
                            Surface(
                                onClick = { onOpenLesson(lessonId) },
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = "فيديو الدرس",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                    )
                                    Spacer(modifier = Modifier.size(2.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
