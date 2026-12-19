package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.data.curriculum.CurriculumVisuals
import com.example.model.Lesson
import com.example.model.MangaVideoScript
import com.example.model.MangaVideoScripts
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import java.util.Locale

private val speedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

/**
 * Upgraded 5-minute (05:00) Masterclass Lesson Video Player featuring:
 * - Animated interactive Sensei Ren presenter with live speaking equalizer & moods
 * - Dual visual modes blending stroke-by-stroke Canvas playback with Ken Burns pro reference plates
 * - 6 structured Arabic chapters (مقدمة، بناء، نسب، تحبير، تصحيح، الواجب)
 * - Smooth sentence-queued Arabic narration sync
 */
@Composable
fun MangaLessonVideoPlayer(
    lesson: Lesson,
    isSpeaking: Boolean,
    onSpeakScene: (String, String) -> Unit,
    onStopSpeech: () -> Unit,
    onOpenRelatedAtlas: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val script = remember(lesson.id) { MangaVideoScripts.forLesson(lesson) }
    var elapsedMs by remember(lesson.id) { mutableLongStateOf(0L) }
    var isPlaying by remember(lesson.id) { mutableStateOf(false) }
    var voiceEnabled by remember(lesson.id) { mutableStateOf(true) }
    var speedIdx by remember { mutableIntStateOf(1) } // 1.0x default
    var isFullscreen by remember { mutableStateOf(false) }
    var lastSpokenScene by remember(lesson.id) { mutableIntStateOf(-1) }
    var forceVisualMode by remember(lesson.id) { mutableStateOf<Boolean?>(null) } // null = auto blend

    val speed = speedOptions[speedIdx]
    val (sceneIdx, sceneProgress) = script.resolveAt(elapsedMs)
    val currentScene = script.scenes[sceneIdx]

    DisposableEffect(lesson.id) {
        onDispose { onStopSpeech() }
    }

    LaunchedEffect(isPlaying, speed, lesson.id) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrameNs = withFrameNanos { it }
        while (isPlaying) {
            val nowNs = withFrameNanos { it }
            val deltaMs = ((nowNs - lastFrameNs) / 1_000_000L).coerceIn(0L, 60L)
            lastFrameNs = nowNs
            val next = elapsedMs + (deltaMs * speed).toLong()
            if (next >= script.totalDurationMs) {
                elapsedMs = script.totalDurationMs
                isPlaying = false
            } else {
                elapsedMs = next
            }
        }
    }

    LaunchedEffect(isPlaying, sceneIdx, voiceEnabled, lesson.id) {
        if (isPlaying && voiceEnabled && sceneIdx != lastSpokenScene) {
            lastSpokenScene = sceneIdx
            onSpeakScene(currentScene.spokenScript, "video_${lesson.id}_s$sceneIdx")
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "markerPulse")
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseVal",
    )

    val togglePlay = {
        if (isPlaying) {
            isPlaying = false
            onStopSpeech()
        } else {
            if (elapsedMs >= script.totalDurationMs) {
                elapsedMs = 0L
                lastSpokenScene = -1
            }
            isPlaying = true
        }
    }

    val replay = {
        elapsedMs = 0L
        lastSpokenScene = -1
        isPlaying = true
    }

    val jumpToScene: (Int) -> Unit = { idx ->
        elapsedMs = script.startMsOfScene(idx)
        lastSpokenScene = -1
        if (isPlaying && voiceEnabled) {
            lastSpokenScene = idx
            onSpeakScene(script.scenes[idx].spokenScript, "video_${lesson.id}_s$idx")
        }
    }

    val playerBody: @Composable (Boolean) -> Unit = { expanded ->
        VideoPlayerSurface(
            lesson = lesson,
            script = script,
            elapsedMs = elapsedMs,
            sceneIdx = sceneIdx,
            sceneProgress = sceneProgress,
            isPlaying = isPlaying,
            isSpeaking = isSpeaking,
            voiceEnabled = voiceEnabled,
            speed = speed,
            pulsePhase = pulsePhase,
            isFullscreen = expanded,
            forceReferencePlate = forceVisualMode,
            onToggleVisualMode = {
                forceVisualMode = when (forceVisualMode) {
                    null -> true
                    true -> false
                    false -> null
                }
            },
            onTogglePlay = togglePlay,
            onReplay = replay,
            onSeek = { targetMs ->
                elapsedMs = targetMs
                val (newIdx, _) = script.resolveAt(targetMs)
                if (newIdx != lastSpokenScene) lastSpokenScene = -1
            },
            onJumpToScene = jumpToScene,
            onSenseiInteract = { line ->
                onSpeakScene(line, "video_sensei_tap_${lesson.id}")
            },
            onToggleVoice = {
                voiceEnabled = !voiceEnabled
                if (!voiceEnabled) onStopSpeech() else if (isPlaying) {
                    lastSpokenScene = sceneIdx
                    onSpeakScene(currentScene.spokenScript, "video_${lesson.id}_s$sceneIdx")
                }
            },
            onCycleSpeed = { speedIdx = (speedIdx + 1) % speedOptions.size },
            onToggleFullscreen = { isFullscreen = !isFullscreen },
            onOpenRelatedAtlas = onOpenRelatedAtlas,
        )
    }

    MangaPanelCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = SumiInk,
        borderColor = VermilionRed.copy(alpha = 0.45f),
        borderWidth = 1.5.dp,
        cornerRadius = 16.dp,
    ) {
        playerBody(false)
    }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SumiInk)
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SumiInk,
                    border = BorderStroke(1.dp, VermilionRed.copy(alpha = 0.5f)),
                ) {
                    playerBody(true)
                }
            }
        }
    }
}

@Composable
private fun VideoPlayerSurface(
    lesson: Lesson,
    script: MangaVideoScript,
    elapsedMs: Long,
    sceneIdx: Int,
    sceneProgress: Float,
    isPlaying: Boolean,
    isSpeaking: Boolean,
    voiceEnabled: Boolean,
    speed: Float,
    pulsePhase: Float,
    isFullscreen: Boolean,
    forceReferencePlate: Boolean?,
    onToggleVisualMode: () -> Unit,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onSeek: (Long) -> Unit,
    onJumpToScene: (Int) -> Unit,
    onSenseiInteract: (String) -> Unit,
    onToggleVoice: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenRelatedAtlas: (() -> Unit)?,
) {
    val currentScene = script.scenes[sceneIdx]
    val showPlate = forceReferencePlate ?: currentScene.preferReferencePlate
    val plateRes = currentScene.referenceImageRes ?: CurriculumVisuals.primaryPlateFor(lesson)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Video Viewport (blends Ken Burns pro plates + live Canvas strokes!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (isFullscreen) 1.5f else 1.38f)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .clickable(onClick = onTogglePlay)
                .testTag("video_player_viewport"),
        ) {
            AnimatedContent(
                targetState = showPlate to plateRes,
                transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(320)) },
                label = "videoVisualSwitch",
                modifier = Modifier.fillMaxSize(),
            ) { (usePlate, resId) ->
                if (usePlate) {
                    // Subtle cinematic Ken Burns pan/zoom on professional tutorial illustration
                    val kbScale = 1.02f + sceneProgress * 0.14f
                    val kbPanX = (sceneProgress - 0.5f) * 28f
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = currentScene.badgeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = kbScale
                                scaleY = kbScale
                                translationX = kbPanX
                            },
                    )
                } else {
                    // Animated stroke-by-stroke manga drawing playback
                    LessonVideoCanvas(
                        diagramType = script.diagramType,
                        stageIndex = currentScene.stageIndex,
                        stageProgress = sceneProgress,
                        isPlaying = isPlaying,
                        pulsePhase = pulsePhase,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Cinema-grade kinetic Shuchu-sen focus burst overlay when playing active scenes
            if (isPlaying && (currentScene.mood == SenseiMood.POINTING || currentScene.mood == SenseiMood.EXCITED)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val innerR = size.minDimension * (0.40f + 0.04f * sin(pulsePhase * PI * 2.0).toFloat())
                    val outerR = size.maxDimension * 0.72f
                    val alphaBase = 0.22f + 0.14f * sin(pulsePhase * PI * 2.0).toFloat()
                    for (k in 0 until 24) {
                        val ang = (2 * PI * k / 24 + pulsePhase * 0.25).toFloat()
                        drawLine(
                            color = VermilionRed.copy(alpha = if (k % 3 == 0) alphaBase else alphaBase * 0.55f),
                            start = Offset(cx + cos(ang) * innerR, cy + sin(ang) * innerR),
                            end = Offset(cx + cos(ang) * outerR, cy + sin(ang) * outerR),
                            strokeWidth = if (k % 3 == 0) 3.2f else 1.5f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            // Subtle cinematic top/bottom vignette progress bar right inside viewport
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.18f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(sceneProgress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(VermilionRed),
                )
            }

            // Top overlay: Stage badge, 5:00 Masterclass badge, and Visual Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SumiInk.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = RoundedCornerShape(6.dp), color = VermilionRed) {
                    Text(
                        text = currentScene.badgeTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onToggleVisualMode,
                        shape = RoundedCornerShape(6.dp),
                        color = SumiInk.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("video_mode_switch_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (showPlate) Icons.Rounded.Image else Icons.Rounded.AutoAwesomeMotion,
                                contentDescription = "تبديل وضع العرض",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = when (forceReferencePlate) {
                                    null -> "تلقائي"
                                    true -> "صورة"
                                    false -> "رسم حي"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SumiInk.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = currentScene.artTerm,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFAF6EE),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Center Play Overlay when paused
            if (!isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(SumiInk.copy(alpha = 0.80f))
                        .border(2.dp, VermilionRed, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (elapsedMs >= script.totalDurationMs) Icons.Rounded.Replay else Icons.Rounded.PlayArrow,
                        contentDescription = "تشغيل فيديو الدرس (5 دقائق)",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }

            // Bottom Subtitle + Interactive Animated Sensei Presenter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, SumiInk.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedSenseiActor(
                        isSpeaking = isPlaying && isSpeaking && voiceEnabled,
                        mood = if (isPlaying) currentScene.mood else SenseiMood.IDLE,
                        size = 48.dp,
                        onInteractSpeak = onSenseiInteract,
                    )
                    AnimatedContent(
                        targetState = currentScene.subtitle,
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically { it / 3 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically { -it / 4 })
                        },
                        label = "subtitleAnim",
                        modifier = Modifier.weight(1f),
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Scrollable 6-Chapter Pills (05:00 Masterclass)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E1C26)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(script.scenes) { idx, sc ->
                val isCurrent = idx == sceneIdx
                val isDone = idx < sceneIdx
                Surface(
                    onClick = { onJumpToScene(idx) },
                    modifier = Modifier.testTag("video_chapter_$idx"),
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        isCurrent -> VermilionRed
                        isDone -> Color(0xFF2F4F44)
                        else -> Color(0xFF2D2B38)
                    },
                ) {
                    Text(
                        text = "${idx + 1}. ${sc.shortTabTitle}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Scrub Bar + Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SumiInk)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Slider(
                value = elapsedMs.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..script.totalDurationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = VermilionRed,
                    activeTrackColor = VermilionRed,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .testTag("video_timeline_slider"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("video_play_pause_button")) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = Color.White,
                        )
                    }
                    IconButton(onClick = onReplay, modifier = Modifier.testTag("video_replay_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "إعادة الفيديو",
                            tint = Color(0xFFD6D0C4),
                        )
                    }
                    Text(
                        text = "${formatTime(elapsedMs)} / ${formatTime(script.totalDurationMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFEAE3D5),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onCycleSpeed,
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF2D2B38),
                        modifier = Modifier.testTag("video_speed_button"),
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.2g", speed)}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.size(2.dp))
                    IconButton(onClick = onToggleVoice, modifier = Modifier.testTag("video_voice_toggle")) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (voiceEnabled) "كتم الشرح الصوتي" else "تشغيل الشرح الصوتي",
                            tint = if (voiceEnabled) DraftingBlue else Color(0xFF9E98AA),
                        )
                    }
                    IconButton(onClick = onToggleFullscreen, modifier = Modifier.testTag("video_fullscreen_button")) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.Close else Icons.Rounded.Fullscreen,
                            contentDescription = if (isFullscreen) "إغلاق ملء الشاشة" else "ملء الشاشة",
                            tint = Color.White,
                        )
                    }
                }
            }

            // Smart Studio Callout Strip linking straight to matching plates in the 5,140 encyclopedia
            if (onOpenRelatedAtlas != null) {
                Surface(
                    onClick = onOpenRelatedAtlas,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF23212E),
                    border = BorderStroke(1.dp, VermilionRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 6.dp)
                        .testTag("video_open_atlas_strip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "✨ افتح مئات المخططات التفاعلية لهذا الفصل (5,153 صورة)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFD8D3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "استكشف ←",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = VermilionRed,
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
