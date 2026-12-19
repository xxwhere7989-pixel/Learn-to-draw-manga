package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MangaRepository
import com.example.data.curriculum.MangaCurriculum
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PracticeLogEntity
import com.example.model.AtlasCategory
import com.example.model.ChatMessage
import com.example.model.Lesson
import com.example.model.MangaModule
import com.example.model.SavedCritique
import com.example.voice.VoiceManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    HOME("home"),
    LESSONS("lessons"),
    CRITIQUE("critique"),
    SENSEI("sensei"),
    PROFILE("profile"),
}

enum class StudioTool {
    SKETCHPAD,
    LIGHT_LAB,
    GESTURE_TIMER,
    PROMPT_FORGE,
    PRO_GUIDE,
    NAME_COMPOSER,
    TRAINING_PLAN,
    VISUAL_ATLAS,
}

sealed interface CritiqueUiState {
    data object Idle : CritiqueUiState
    data object Analyzing : CritiqueUiState
    data class ShowingResult(val critique: SavedCritique) : CritiqueUiState
    data class Error(val message: String) : CritiqueUiState
}

class MangaViewModel(
    private val repository: MangaRepository,
    val voiceManager: VoiceManager,
) : ViewModel() {

    val modules: List<MangaModule> = MangaCurriculum.modules
    val allLessons: List<Lesson> = MangaCurriculum.allLessons
    val isLiveAiEnabled: Boolean = repository.aiRepository.isLiveAiEnabled

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _openLessonId = MutableStateFlow<String?>(null)
    val openLessonId: StateFlow<String?> = _openLessonId.asStateFlow()

    private val _activeTool = MutableStateFlow<StudioTool?>(null)
    val activeTool: StateFlow<StudioTool?> = _activeTool.asStateFlow()

    private val _activeSketchPrompt = MutableStateFlow<String?>(null)
    val activeSketchPrompt: StateFlow<String?> = _activeSketchPrompt.asStateFlow()

    private val _activeAtlasCategory = MutableStateFlow<AtlasCategory?>(null)
    val activeAtlasCategory: StateFlow<AtlasCategory?> = _activeAtlasCategory.asStateFlow()

    private val _selectedModuleFilter = MutableStateFlow<String?>(null)
    val selectedModuleFilter: StateFlow<String?> = _selectedModuleFilter.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _autoSpeakSensei = MutableStateFlow(false)
    val autoSpeakSensei: StateFlow<Boolean> = _autoSpeakSensei.asStateFlow()

    // Critique draft state
    private val _draftImagePath = MutableStateFlow<String?>(null)
    val draftImagePath: StateFlow<String?> = _draftImagePath.asStateFlow()

    private val _draftLessonId = MutableStateFlow<String?>(null)
    val draftLessonId: StateFlow<String?> = _draftLessonId.asStateFlow()

    private val _draftNote = MutableStateFlow("")
    val draftNote: StateFlow<String> = _draftNote.asStateFlow()

    private val _critiqueState = MutableStateFlow<CritiqueUiState>(CritiqueUiState.Idle)
    val critiqueState: StateFlow<CritiqueUiState> = _critiqueState.asStateFlow()

    private val _isSendingChat = MutableStateFlow(false)
    val isSendingChat: StateFlow<Boolean> = _isSendingChat.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    val lessonProgress: StateFlow<Map<String, LessonProgressEntity>> =
        repository.lessonProgress.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap(),
        )

    val savedCritiques: StateFlow<List<SavedCritique>> =
        repository.savedCritiques.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val chatMessages: StateFlow<List<ChatMessage>> =
        repository.chatMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val practiceLogs: StateFlow<List<PracticeLogEntity>> =
        repository.practiceLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val bootcampDays: StateFlow<Map<Int, Boolean>> =
        repository.bootcampDays.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap(),
        )

    val totalXp: StateFlow<Int> =
        combine(lessonProgress, bootcampDays) { progress, days ->
            progress.values.sumOf { it.earnedXp } + days.values.count { it } * 50
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedCount: StateFlow<Int> =
        lessonProgress.map { progress ->
            progress.values.count { it.isCompleted }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun selectTab(tab: AppTab) {
        _openLessonId.value = null
        _activeTool.value = null
        _selectedTab.value = tab
    }

    fun openLesson(lessonId: String) {
        voiceManager.stopSpeaking()
        _activeTool.value = null
        _openLessonId.value = lessonId
    }

    fun closeLesson() {
        voiceManager.stopSpeaking()
        _openLessonId.value = null
    }

    fun openTool(tool: StudioTool, prompt: String? = null) {
        voiceManager.stopSpeaking()
        _openLessonId.value = null
        _activeSketchPrompt.value = prompt
        if (tool != StudioTool.VISUAL_ATLAS) {
            _activeAtlasCategory.value = null
        }
        _activeTool.value = tool
    }

    fun openAtlas(category: AtlasCategory? = null) {
        voiceManager.stopSpeaking()
        _openLessonId.value = null
        _activeAtlasCategory.value = category
        _activeTool.value = StudioTool.VISUAL_ATLAS
    }

    fun closeTool() {
        voiceManager.stopSpeaking()
        _activeTool.value = null
    }

    suspend fun exportSketchToCritique(bitmap: android.graphics.Bitmap, note: String) {
        repository.saveBitmapToInternalStorage(bitmap)
            .onSuccess { path ->
                repository.logPractice("sketch", "تمرين لوحة G-Pen", minutesSpent = 12, xpEarned = 30)
                _draftImagePath.value = path
                _draftLessonId.value = null
                _draftNote.value = note
                _critiqueState.value = CritiqueUiState.Idle
                _activeTool.value = null
                _selectedTab.value = AppTab.CRITIQUE
            }
            .onFailure { err ->
                _critiqueState.value = CritiqueUiState.Error(
                    err.localizedMessage ?: "تعذّر حفظ الرسمة."
                )
            }
    }

    fun askSenseiFromPrompt(promptText: String) {
        voiceManager.stopSpeaking()
        _activeTool.value = null
        _selectedTab.value = AppTab.SENSEI
        sendSenseiMessage(promptText)
    }

    fun toggleBootcampDay(dayNumber: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleBootcampDay(dayNumber, completed)
        }
    }

    fun logStudioActivity(category: String, title: String, minutes: Int, xp: Int = 25) {
        viewModelScope.launch {
            repository.logPractice(category, title, minutes, xp)
        }
    }

    fun setModuleFilter(moduleId: String?) {
        _selectedModuleFilter.value = moduleId
    }

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setAutoSpeakSensei(enabled: Boolean) {
        _autoSpeakSensei.value = enabled
    }

    fun toggleLessonCompleted(lesson: Lesson) {
        val current = lessonProgress.value[lesson.id]?.isCompleted == true
        viewModelScope.launch {
            repository.toggleLessonCompletion(lesson, !current)
        }
    }

    fun jumpToCritiqueForLesson(lessonId: String) {
        voiceManager.stopSpeaking()
        _draftLessonId.value = lessonId
        _critiqueState.value = CritiqueUiState.Idle
        _openLessonId.value = null
        _selectedTab.value = AppTab.CRITIQUE
    }

    fun openSavedCritique(critique: SavedCritique) {
        voiceManager.stopSpeaking()
        _draftImagePath.value = critique.imagePath
        _draftLessonId.value = critique.lessonId
        _draftNote.value = critique.studentNote
        _critiqueState.value = CritiqueUiState.ShowingResult(critique)
        _selectedTab.value = AppTab.CRITIQUE
    }

    fun setDraftLesson(lessonId: String?) {
        _draftLessonId.value = lessonId
    }

    fun setDraftNote(note: String) {
        _draftNote.value = note
    }

    fun resetCritiqueDraft() {
        voiceManager.stopSpeaking()
        _draftImagePath.value = null
        _draftNote.value = ""
        _critiqueState.value = CritiqueUiState.Idle
    }

    fun onDrawingPicked(uri: Uri) {
        viewModelScope.launch {
            repository.copyPickedImageToInternalStorage(uri)
                .onSuccess { path ->
                    _draftImagePath.value = path
                    _critiqueState.value = CritiqueUiState.Idle
                }
                .onFailure { err ->
                    _critiqueState.value = CritiqueUiState.Error(
                        err.localizedMessage ?: "تعذّر تحميل الصورة المختارة."
                    )
                }
        }
    }

    fun analyzeCurrentDrawing() {
        val path = _draftImagePath.value
        if (path.isNullOrBlank()) {
            _critiqueState.value = CritiqueUiState.Error("اختر صورة رسمتك أولاً قبل بدء التصحيح.")
            return
        }
        val lesson = _draftLessonId.value?.let { MangaCurriculum.lessonById(it) }
        val note = _draftNote.value

        viewModelScope.launch {
            _critiqueState.value = CritiqueUiState.Analyzing
            try {
                repository.evaluateAndSaveDrawing(path, lesson, note)
                    .onSuccess { saved ->
                        _critiqueState.value = CritiqueUiState.ShowingResult(saved)
                        if (_autoSpeakSensei.value && saved.report.spokenFeedback.isNotBlank()) {
                            voiceManager.speak(saved.report.spokenFeedback, tag = "critique_${saved.id}")
                        }
                    }
                    .onFailure { err ->
                        _critiqueState.value = CritiqueUiState.Error(
                            err.localizedMessage ?: "تعذّر إتمام التقييم حالياً."
                        )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _critiqueState.value = CritiqueUiState.Error(
                    e.localizedMessage ?: "حدث خطأ غير متوقع."
                )
            }
        }
    }

    fun deleteCritique(critique: SavedCritique) {
        viewModelScope.launch {
            repository.deleteCritique(critique)
            val current = _critiqueState.value
            if (current is CritiqueUiState.ShowingResult && current.critique.id == critique.id) {
                _critiqueState.value = CritiqueUiState.Idle
            }
        }
    }

    fun sendSenseiMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isSendingChat.value) return
        viewModelScope.launch {
            _isSendingChat.value = true
            _chatError.value = null
            try {
                val history = chatMessages.value
                repository.sendSenseiMessage(history, trimmed)
                    .onSuccess {
                        if (_autoSpeakSensei.value) {
                            // Speak latest assistant message once observed by UI, or fetch shortly
                        }
                    }
                    .onFailure { err ->
                        _chatError.value = err.localizedMessage ?: "تعذّر إرسال الرسالة."
                    }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSendingChat.value = false
            }
        }
    }

    fun clearChat() {
        voiceManager.stopSpeaking()
        viewModelScope.launch { repository.clearChat() }
    }

    override fun onCleared() {
        voiceManager.release()
        super.onCleared()
    }
}

class MangaViewModelFactory(
    private val repository: MangaRepository,
    private val voiceManager: VoiceManager,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MangaViewModel::class.java)) {
            return MangaViewModel(repository, voiceManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
