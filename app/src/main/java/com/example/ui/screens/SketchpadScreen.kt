package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.SketchGuide
import com.example.ui.components.drawSketchGuide
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import com.example.ui.theme.WashiCream
import kotlinx.coroutines.launch
import kotlin.math.hypot

enum class SketchTool(
    val arabicLabel: String,
    val color: Color,
    val isDraftLayer: Boolean,
    val isDynamicInk: Boolean = false,
    val isEraser: Boolean = false,
) {
    G_PEN("G-Pen", SumiInk, isDraftLayer = false, isDynamicInk = true),
    BLUE_PENCIL("مسودة زرقاء", DraftingBlue, isDraftLayer = true),
    RED_CORRECTION("تصحيح أحمر", VermilionRed, isDraftLayer = true),
    ERASER("ممحاة", WashiCream, isDraftLayer = false, isEraser = true),
}

private data class SketchPoint(
    val offset: Offset,
    val widthFactor: Float,
)

private data class SketchStroke(
    val points: List<SketchPoint>,
    val tool: SketchTool,
    val baseWidth: Float,
)

@Composable
fun SketchpadScreen(
    initialPrompt: String?,
    onBack: () -> Unit,
    onExportAndCritique: suspend (Bitmap, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val strokes = remember { mutableStateListOf<SketchStroke>() }
    val redoStack = remember { mutableStateListOf<SketchStroke>() }
    var activeStrokePoints by remember { mutableStateOf<List<SketchPoint>>(emptyList()) }

    var activeTool by remember { mutableStateOf(SketchTool.G_PEN) }
    var brushSize by remember { mutableFloatStateOf(7.5f) }
    var activeGuide by remember { mutableStateOf(SketchGuide.LOOMIS_HEAD) }
    var guideAlpha by remember { mutableFloatStateOf(0.42f) }
    var showDraftLayer by remember { mutableStateOf(true) }
    var mirrorFlip by remember { mutableStateOf(false) }
    var showGuideControls by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var canvasWidthPx by remember { mutableFloatStateOf(1080f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1080f) }

    // Reference tracing photo overlay (zero-permission Android Photo Picker)
    var referenceUri by remember { mutableStateOf<Uri?>(null) }
    var referenceAlpha by remember { mutableFloatStateOf(0.32f) }
    val referencePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            referenceUri = uri
            showGuideControls = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Pro Studio Top Bar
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("sketchpad_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "لوحة G-Pen الاحترافية",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (mirrorFlip) "وضع المرآة مفعّل (فحص التوازن)" else "ريشة متغيّرة السماكة • طبقتان • B4",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mirrorFlip) VermilionRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = {
                        referencePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("sketchpad_pick_ref_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "استيراد صورة مرجعية",
                        tint = if (referenceUri != null) DraftingBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            redoStack.add(strokes.removeAt(strokes.lastIndex))
                        }
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.testTag("sketchpad_undo_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "تراجع")
                }
                IconButton(
                    onClick = {
                        if (redoStack.isNotEmpty()) {
                            strokes.add(redoStack.removeAt(redoStack.lastIndex))
                        }
                    },
                    enabled = redoStack.isNotEmpty(),
                    modifier = Modifier.testTag("sketchpad_redo_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "إعادة")
                }
                IconButton(
                    onClick = {
                        strokes.clear()
                        redoStack.clear()
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.testTag("sketchpad_clear_button"),
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "مسح اللوحة")
                }
            }
        }

        if (!initialPrompt.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
            ) {
                Text(
                    text = "تحدّي التمرين: $initialPrompt",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        // Live Drawing Canvas (Washi Paper)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(WashiCream)
                .border(2.dp, SumiInk.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
        ) {
            // Optional Reference Photo Layer underneath strokes
            referenceUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "صورة مرجعية للتتبع",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { scaleX = if (mirrorFlip) -1f else 1f }
                        .alpha(referenceAlpha),
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = if (mirrorFlip) -1f else 1f }
                    .pointerInput(activeTool, brushSize, mirrorFlip) {
                        detectDragGestures(
                            onDragStart = { start ->
                                val mapped = if (mirrorFlip) Offset(size.width - start.x, start.y) else start
                                activeStrokePoints = listOf(SketchPoint(mapped, if (activeTool.isDynamicInk) 0.55f else 1f))
                                redoStack.clear()
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                val mapped = if (mirrorFlip) Offset(size.width - pos.x, pos.y) else pos
                                val last = activeStrokePoints.lastOrNull()
                                val factor = if (activeTool.isDynamicInk && last != null) {
                                    // Velocity-sensitive G-Pen nib: slower = bold thick sumi, faster flick = crisp taper!
                                    val dist = hypot(mapped.x - last.offset.x, mapped.y - last.offset.y)
                                    val target = (1.55f - (dist / 28f)).coerceIn(0.32f, 1.48f)
                                    last.widthFactor * 0.55f + target * 0.45f
                                } else {
                                    1f
                                }
                                activeStrokePoints = activeStrokePoints + SketchPoint(mapped, factor)
                            },
                            onDragEnd = {
                                if (activeStrokePoints.size >= 2) {
                                    // Taper final tip naturally on G-Pen flicks
                                    val finalized = if (activeTool.isDynamicInk && activeStrokePoints.size >= 3) {
                                        activeStrokePoints.dropLast(1) + activeStrokePoints.last().copy(widthFactor = 0.25f)
                                    } else {
                                        activeStrokePoints
                                    }
                                    strokes.add(
                                        SketchStroke(
                                            points = finalized,
                                            tool = activeTool,
                                            baseWidth = if (activeTool.isEraser) brushSize * 3.4f else brushSize,
                                        )
                                    )
                                }
                                activeStrokePoints = emptyList()
                            },
                            onDragCancel = { activeStrokePoints = emptyList() },
                        )
                    }
                    .testTag("sketchpad_canvas"),
            ) {
                canvasWidthPx = size.width
                canvasHeightPx = size.height

                // Layer 0: B4 Crop Marks + Drafting Guide
                drawSketchGuide(guide = activeGuide, alpha = guideAlpha)

                // Layer 1: Non-Photo Blue / Red Correction layer
                if (showDraftLayer) {
                    strokes.filter { it.tool.isDraftLayer }.forEach { stroke ->
                        drawVariableStroke(stroke.points, stroke.tool.color.copy(alpha = 0.72f), stroke.baseWidth, dynamic = false)
                    }
                    if (activeTool.isDraftLayer && activeStrokePoints.size >= 2) {
                        drawVariableStroke(activeStrokePoints, activeTool.color.copy(alpha = 0.72f), brushSize, dynamic = false)
                    }
                }

                // Layer 2: Velocity-Sensitive G-Pen Ink & Eraser
                strokes.filter { !it.tool.isDraftLayer }.forEach { stroke ->
                    drawVariableStroke(stroke.points, stroke.tool.color, stroke.baseWidth, dynamic = stroke.tool.isDynamicInk)
                }
                if (!activeTool.isDraftLayer && activeStrokePoints.size >= 2) {
                    val width = if (activeTool.isEraser) brushSize * 3.4f else brushSize
                    drawVariableStroke(activeStrokePoints, activeTool.color, width, dynamic = activeTool.isDynamicInk)
                }
            }

            // Floating layer + mirror controls
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    onClick = { showDraftLayer = !showDraftLayer },
                    shape = RoundedCornerShape(20.dp),
                    color = if (showDraftLayer) DraftingBlue.copy(alpha = 0.14f) else SumiInk.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, DraftingBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.testTag("toggle_draft_layer_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (showDraftLayer) Icons.Rounded.Layers else Icons.Rounded.LayersClear,
                            contentDescription = "طبقة المسودة",
                            tint = if (showDraftLayer) DraftingBlue else Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (showDraftLayer) "المسودة ظاهرة" else "الحبر فقط",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (showDraftLayer) DraftingBlue else Color.White,
                        )
                    }
                }
                Surface(
                    onClick = { mirrorFlip = !mirrorFlip },
                    shape = RoundedCornerShape(20.dp),
                    color = if (mirrorFlip) VermilionRed else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (mirrorFlip) VermilionRed else SumiInk.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("toggle_mirror_flip_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flip,
                            contentDescription = "قلب المرآة",
                            tint = if (mirrorFlip) Color.White else SumiInk,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "مرآة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (mirrorFlip) Color.White else SumiInk,
                        )
                    }
                }
            }

            if (strokes.isEmpty() && activeStrokePoints.isEmpty()) {
                Text(
                    text = "جرّب قلم G-Pen: السحب السريع يعطي طرفاً حاداً، والبطيء يعطي حبراً سميكاً!",
                    style = MaterialTheme.typography.labelSmall,
                    color = SumiInk.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                )
            }
        }

        // Bottom Studio Dock
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showGuideControls) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(SketchGuide.entries) { guide ->
                            val selected = activeGuide == guide
                            Surface(
                                onClick = { activeGuide = guide },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = guide.arabicLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("شفافية القالب", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = guideAlpha,
                            onValueChange = { guideAlpha = it },
                            valueRange = 0.05f..0.85f,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (referenceUri != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("شفافية الصورة", style = MaterialTheme.typography.labelSmall, color = DraftingBlue)
                            Slider(
                                value = referenceAlpha,
                                onValueChange = { referenceAlpha = it },
                                valueRange = 0.08f..0.8f,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { referenceUri = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "إزالة الصورة المرجعية")
                            }
                        }
                    }
                }

                // Tool Row + Guide Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SketchTool.entries.forEach { tool ->
                        val selected = activeTool == tool
                        Surface(
                            onClick = { activeTool = tool },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) tool.color.copy(alpha = if (tool.isEraser) 0.9f else 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) (if (tool.isEraser) SumiInk else tool.color) else Color.Transparent,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sketch_tool_${tool.name.lowercase()}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(tool.color)
                                        .border(1.dp, SumiInk.copy(alpha = 0.4f), CircleShape),
                                )
                                Text(
                                    text = tool.arabicLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { showGuideControls = !showGuideControls },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (showGuideControls) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .testTag("toggle_guides_panel_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = "قوالب التتبع",
                            tint = if (showGuideControls) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Brush Size + Send straight to AI Critique
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (activeTool.isEraser) Icons.Rounded.AutoFixHigh else Icons.Rounded.Draw,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Slider(
                            value = brushSize,
                            onValueChange = { brushSize = it },
                            valueRange = 2.5f..22f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sketch_brush_size_slider"),
                        )
                    }

                    Button(
                        onClick = {
                            if (!isExporting && strokes.isNotEmpty()) {
                                isExporting = true
                                val exported = exportSketchToBitmap(
                                    strokes = strokes.toList(),
                                    includeDraft = showDraftLayer,
                                    sourceWidth = canvasWidthPx.coerceAtLeast(300f),
                                    sourceHeight = canvasHeightPx.coerceAtLeast(300f),
                                )
                                scope.launch {
                                    onExportAndCritique(
                                        exported,
                                        initialPrompt ?: "رسمة مباشرة من لوحة G-Pen (قالب ${activeGuide.arabicLabel})",
                                    )
                                    isExporting = false
                                }
                            }
                        },
                        enabled = strokes.isNotEmpty() && !isExporting,
                        colors = ButtonDefaults.buttonColors(containerColor = VermilionRed),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("sketch_send_to_critique_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isExporting) "جارٍ الحفظ..." else "قيّم رسمتي",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawVariableStroke(
    points: List<SketchPoint>,
    color: Color,
    baseWidth: Float,
    dynamic: Boolean,
) {
    if (points.size < 2) return
    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val b = points[i + 1]
        val segWidth = if (dynamic) {
            baseWidth * ((a.widthFactor + b.widthFactor) * 0.5f)
        } else {
            baseWidth
        }
        drawLine(
            color = color,
            start = a.offset,
            end = b.offset,
            strokeWidth = segWidth.coerceAtLeast(1.4f),
            cap = StrokeCap.Round,
        )
    }
}

private fun exportSketchToBitmap(
    strokes: List<SketchStroke>,
    includeDraft: Boolean,
    sourceWidth: Float,
    sourceHeight: Float,
): Bitmap {
    val targetW = 1080
    val targetH = ((sourceHeight / sourceWidth) * targetW).toInt().coerceIn(720, 1600)
    val scaleX = targetW / sourceWidth
    val scaleY = targetH / sourceHeight
    val avgScale = (scaleX + scaleY) * 0.5f

    val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(WashiCream.toArgb())

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    val renderList = strokes.filter { includeDraft || !it.tool.isDraftLayer }
    renderList.sortedBy { if (it.tool.isDraftLayer) 0 else 1 }.forEach { stroke ->
        if (stroke.points.size < 2) return@forEach
        paint.color = if (stroke.tool.isDraftLayer) {
            stroke.tool.color.copy(alpha = 0.72f).toArgb()
        } else {
            stroke.tool.color.toArgb()
        }
        if (stroke.tool.isDynamicInk) {
            for (i in 0 until stroke.points.lastIndex) {
                val a = stroke.points[i]
                val b = stroke.points[i + 1]
                paint.strokeWidth = (stroke.baseWidth * ((a.widthFactor + b.widthFactor) * 0.5f) * avgScale).coerceAtLeast(1.6f)
                canvas.drawLine(
                    a.offset.x * scaleX,
                    a.offset.y * scaleY,
                    b.offset.x * scaleX,
                    b.offset.y * scaleY,
                    paint,
                )
            }
        } else {
            paint.strokeWidth = stroke.baseWidth * avgScale
            val path = AndroidPath().apply {
                moveTo(stroke.points.first().offset.x * scaleX, stroke.points.first().offset.y * scaleY)
                for (i in 1 until stroke.points.size - 1) {
                    val p = stroke.points[i].offset
                    val next = stroke.points[i + 1].offset
                    quadTo(p.x * scaleX, p.y * scaleY, (p.x + next.x) * 0.5f * scaleX, (p.y + next.y) * 0.5f * scaleY)
                }
                lineTo(stroke.points.last().offset.x * scaleX, stroke.points.last().offset.y * scaleY)
            }
            canvas.drawPath(path, paint)
        }
    }
    return bitmap
}
