package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.curriculum.MangaCurriculum
import com.example.ui.components.calculateStreakDays
import com.example.ui.screens.CritiqueScreen
import com.example.ui.screens.GestureTimerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.LightLabScreen
import com.example.ui.screens.NameComposerScreen
import com.example.ui.screens.ProGuideScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PromptForgeScreen
import com.example.ui.screens.SenseiChatScreen
import com.example.ui.screens.SketchpadScreen
import com.example.model.MangaVisualAtlas
import com.example.ui.screens.TrainingPlanScreen
import com.example.ui.screens.VisualAtlasScreen
import com.example.viewmodel.AppTab
import com.example.viewmodel.MangaViewModel
import com.example.viewmodel.StudioTool

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.LESSONS, R.string.nav_lessons, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_lessons"),
    NavDestination(AppTab.CRITIQUE, R.string.nav_critique, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_critique"),
    NavDestination(AppTab.SENSEI, R.string.nav_sensei, Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver, "nav_sensei"),
    NavDestination(AppTab.PROFILE, R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
)

@Composable
fun MangaSenseiApp(viewModel: MangaViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val openLessonId by viewModel.openLessonId.collectAsStateWithLifecycle()
    val activeTool by viewModel.activeTool.collectAsStateWithLifecycle()
    val activeSketchPrompt by viewModel.activeSketchPrompt.collectAsStateWithLifecycle()
    val activeAtlasCategory by viewModel.activeAtlasCategory.collectAsStateWithLifecycle()
    val selectedModuleFilter by viewModel.selectedModuleFilter.collectAsStateWithLifecycle()
    val lessonProgress by viewModel.lessonProgress.collectAsStateWithLifecycle()
    val savedCritiques by viewModel.savedCritiques.collectAsStateWithLifecycle()
    val practiceLogs by viewModel.practiceLogs.collectAsStateWithLifecycle()
    val bootcampDays by viewModel.bootcampDays.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val totalXp by viewModel.totalXp.collectAsStateWithLifecycle()
    val streakDays = remember(practiceLogs) { calculateStreakDays(practiceLogs) }
    val bootcampDaysDone = remember(bootcampDays) { bootcampDays.values.count { it } }
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val autoSpeakSensei by viewModel.autoSpeakSensei.collectAsStateWithLifecycle()

    val draftImagePath by viewModel.draftImagePath.collectAsStateWithLifecycle()
    val draftLessonId by viewModel.draftLessonId.collectAsStateWithLifecycle()
    val draftNote by viewModel.draftNote.collectAsStateWithLifecycle()
    val critiqueState by viewModel.critiqueState.collectAsStateWithLifecycle()
    val isSendingChat by viewModel.isSendingChat.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()

    val isSpeaking by viewModel.voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val activeUtteranceTag by viewModel.voiceManager.activeUtteranceTag.collectAsStateWithLifecycle()
    val isListening by viewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val voiceStatusMessage by viewModel.voiceManager.voiceStatusMessage.collectAsStateWithLifecycle()
    val speechRate by viewModel.voiceManager.speechRate.collectAsStateWithLifecycle()
    val speechPitch by viewModel.voiceManager.speechPitch.collectAsStateWithLifecycle()
    val voicePreset by viewModel.voiceManager.voicePreset.collectAsStateWithLifecycle()
    val selectedVoiceLabel by viewModel.voiceManager.selectedVoiceLabel.collectAsStateWithLifecycle()

    // Auto-speak latest Sensei chat reply when preference is enabled
    var lastSpokenMsgCount by remember { mutableIntStateOf(chatMessages.size) }
    LaunchedEffect(chatMessages.size, autoSpeakSensei) {
        if (chatMessages.size > lastSpokenMsgCount) {
            val latest = chatMessages.lastOrNull()
            if (autoSpeakSensei && latest != null && !latest.isFromUser) {
                viewModel.voiceManager.speak(latest.text, tag = "msg_${latest.id}")
            }
        }
        lastSpokenMsgCount = chatMessages.size
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp
        val activeLesson = openLessonId?.let { MangaCurriculum.lessonById(it) }
        val isFullScreenOverlay = activeLesson != null || activeTool != null

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            when {
                activeTool != null -> when (activeTool!!) {
                    StudioTool.SKETCHPAD -> SketchpadScreen(
                        initialPrompt = activeSketchPrompt,
                        onBack = viewModel::closeTool,
                        onExportAndCritique = viewModel::exportSketchToCritique,
                        modifier = contentModifier,
                    )

                    StudioTool.LIGHT_LAB -> LightLabScreen(
                        isSpeaking = isSpeaking,
                        activeUtteranceTag = activeUtteranceTag,
                        onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.GESTURE_TIMER -> GestureTimerScreen(
                        isSpeaking = isSpeaking,
                        activeUtteranceTag = activeUtteranceTag,
                        onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                        onPracticeInSketchpad = { prompt -> viewModel.openTool(StudioTool.SKETCHPAD, prompt) },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.PROMPT_FORGE -> PromptForgeScreen(
                        onPracticePrompt = { prompt -> viewModel.openTool(StudioTool.SKETCHPAD, prompt) },
                        onAskSenseiPrompt = viewModel::askSenseiFromPrompt,
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.PRO_GUIDE -> ProGuideScreen(
                        isSpeaking = isSpeaking,
                        activeUtteranceTag = activeUtteranceTag,
                        onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.NAME_COMPOSER -> NameComposerScreen(
                        onOpenInSketchpad = { prompt -> viewModel.openTool(StudioTool.SKETCHPAD, prompt) },
                        onLogStoryboardSession = { title ->
                            viewModel.logStudioActivity("storyboard", title, minutes = 15, xp = 35)
                        },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.TRAINING_PLAN -> TrainingPlanScreen(
                        completedDays = bootcampDays,
                        onToggleDay = viewModel::toggleBootcampDay,
                        onOpenLesson = viewModel::openLesson,
                        onPracticeInSketchpad = { prompt -> viewModel.openTool(StudioTool.SKETCHPAD, prompt) },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )

                    StudioTool.VISUAL_ATLAS -> VisualAtlasScreen(
                        initialCategory = activeAtlasCategory,
                        isSpeaking = isSpeaking,
                        activeUtteranceTag = activeUtteranceTag,
                        onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                        onPracticeInSketchpad = { prompt -> viewModel.openTool(StudioTool.SKETCHPAD, prompt) },
                        onBack = viewModel::closeTool,
                        modifier = contentModifier,
                    )
                }

                activeLesson != null -> {
                    LessonDetailScreen(
                        lesson = activeLesson,
                        isCompleted = lessonProgress[activeLesson.id]?.isCompleted == true,
                        isSpeaking = isSpeaking,
                        activeUtteranceTag = activeUtteranceTag,
                        onBack = viewModel::closeLesson,
                        onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                        onStopSpeech = viewModel.voiceManager::stopSpeaking,
                        onToggleComplete = { viewModel.toggleLessonCompleted(activeLesson) },
                        onUploadAssignment = { viewModel.jumpToCritiqueForLesson(activeLesson.id) },
                        onOpenAtlas = {
                            viewModel.openAtlas(MangaVisualAtlas.categoryForDiagram(activeLesson.diagramType))
                        },
                        modifier = contentModifier,
                    )
                }

                else -> {
                    Crossfade(
                        targetState = selectedTab,
                        label = "tabCrossfade",
                        modifier = contentModifier,
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                allLessons = viewModel.allLessons,
                                lessonProgress = lessonProgress,
                                savedCritiques = savedCritiques,
                                totalXp = totalXp,
                                streakDays = streakDays,
                                bootcampDaysDone = bootcampDaysDone,
                                isSpeaking = isSpeaking,
                                activeUtteranceTag = activeUtteranceTag,
                                onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                                onOpenLesson = viewModel::openLesson,
                                onOpenTool = { tool -> viewModel.openTool(tool) },
                                onOpenLessonsTab = { viewModel.selectTab(AppTab.LESSONS) },
                                onOpenCritiqueTab = { viewModel.selectTab(AppTab.CRITIQUE) },
                                onOpenSenseiTab = { viewModel.selectTab(AppTab.SENSEI) },
                                onOpenSavedCritique = viewModel::openSavedCritique,
                            )

                            AppTab.LESSONS -> LessonsScreen(
                            modules = viewModel.modules,
                            allLessons = viewModel.allLessons,
                            lessonProgress = lessonProgress,
                            selectedModuleFilter = selectedModuleFilter,
                            onSelectModuleFilter = viewModel::setModuleFilter,
                            onOpenLesson = viewModel::openLesson,
                        )

                        AppTab.CRITIQUE -> CritiqueScreen(
                            allLessons = viewModel.allLessons,
                            draftImagePath = draftImagePath,
                            draftLessonId = draftLessonId,
                            draftNote = draftNote,
                            critiqueState = critiqueState,
                            isSpeaking = isSpeaking,
                            activeUtteranceTag = activeUtteranceTag,
                            isListening = isListening,
                            voiceStatusMessage = voiceStatusMessage,
                            onDrawingPicked = viewModel::onDrawingPicked,
                            onSelectLesson = viewModel::setDraftLesson,
                            onNoteChange = viewModel::setDraftNote,
                            onAnalyze = viewModel::analyzeCurrentDrawing,
                            onReset = viewModel::resetCritiqueDraft,
                            onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                            onStartVoiceNote = {
                                viewModel.voiceManager.startListening { spoken ->
                                    val merged = if (draftNote.isBlank()) spoken else "$draftNote $spoken"
                                    viewModel.setDraftNote(merged)
                                }
                            },
                            onStopVoiceNote = viewModel.voiceManager::stopListening,
                        )

                        AppTab.SENSEI -> SenseiChatScreen(
                            messages = chatMessages,
                            isSending = isSendingChat,
                            chatError = chatError,
                            isSpeaking = isSpeaking,
                            activeUtteranceTag = activeUtteranceTag,
                            isListening = isListening,
                            voiceStatusMessage = voiceStatusMessage,
                            onSendMessage = viewModel::sendSenseiMessage,
                            onClearChat = viewModel::clearChat,
                            onOpenLesson = viewModel::openLesson,
                            onSpeakText = { text, tag -> viewModel.voiceManager.speak(text, tag) },
                            onStartListening = {
                                viewModel.voiceManager.startListening { spoken ->
                                    viewModel.sendSenseiMessage(spoken)
                                }
                            },
                            onStopListening = viewModel.voiceManager::stopListening,
                        )

                        AppTab.PROFILE -> ProfileScreen(
                            modules = viewModel.modules,
                            allLessons = viewModel.allLessons,
                            lessonProgress = lessonProgress,
                            savedCritiques = savedCritiques,
                            practiceLogs = practiceLogs,
                            bootcampDaysDone = bootcampDaysDone,
                            totalXp = totalXp,
                            isDarkTheme = isDarkTheme,
                            autoSpeakSensei = autoSpeakSensei,
                            voicePreset = voicePreset,
                            selectedVoiceLabel = selectedVoiceLabel,
                            speechRate = speechRate,
                            speechPitch = speechPitch,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onToggleAutoSpeak = viewModel::setAutoSpeakSensei,
                            onSelectVoicePreset = viewModel.voiceManager::applyPreset,
                            onSpeechRateChange = viewModel.voiceManager::setSpeechRate,
                            onSpeechPitchChange = viewModel.voiceManager::setSpeechPitch,
                            onTestVoice = {
                                viewModel.voiceManager.speak(
                                    "أهلاً بك يا بطل المانجا! أنا سينسي رين، وسأرافقك في دروس الرسم خطوة بخطوة بصوت هادئ وسلس.",
                                    tag = "voice_test",
                                )
                            },
                            onOpenSavedCritique = viewModel::openSavedCritique,
                            onDeleteCritique = viewModel::deleteCritique,
                        )
                    }
                }
            }
            }
        }

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    navDestinations.forEach { dest ->
                        val isSelected = selectedTab == dest.tab && !isFullScreenOverlay
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    mainContent(Modifier.fillMaxSize())
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (!isFullScreenOverlay) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            navDestinations.forEach { dest ->
                                val isSelected = selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                mainContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}
