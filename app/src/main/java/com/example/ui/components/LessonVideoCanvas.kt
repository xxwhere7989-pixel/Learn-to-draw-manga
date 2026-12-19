package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.example.model.DiagramType
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-precision animated drawing canvas simulating a Japanese manga tutorial video.
 * Every stage draws progressively using [PathMeasure] with a live G-pen nib cursor tracking the stroke.
 */
@Composable
fun LessonVideoCanvas(
    diagramType: DiagramType,
    stageIndex: Int, // 0..3
    stageProgress: Float, // 0f..1f
    isPlaying: Boolean,
    pulsePhase: Float,
    modifier: Modifier = Modifier,
) {
    // Subtle cinematic camera breathing/zoom per stage
    val camScale = 1f + when (stageIndex) {
        0 -> 0.01f * stageProgress
        1 -> 0.03f
        2 -> 0.05f
        else -> 0.02f * (1f - stageProgress * 0.5f)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = camScale
                scaleY = camScale
            }
    ) {
        // Warm washi drafting paper background + subtle grid
        drawRect(color = Color(0xFFFAF6EE))
        val grid = size.width / 14f
        var x = grid
        while (x < size.width) {
            drawLine(Color(0xFFE7DFCB), Offset(x, 0f), Offset(x, size.height), 1f)
            x += grid
        }
        var y = grid
        while (y < size.height) {
            drawLine(Color(0xFFE7DFCB), Offset(0f, y), Offset(size.width, y), 1f)
            y += grid
        }

        // Subtle manga focus corner lines during final ink stage
        if (stageIndex == 3 && stageProgress > 0.65f) {
            val alpha = ((stageProgress - 0.65f) / 0.35f) * 0.14f
            val cx = size.width / 2f
            val cy = size.height / 2f
            for (angle in 0 until 360 step 24) {
                val rad = Math.toRadians(angle.toDouble())
                val startR = size.minDimension * 0.44f
                val endR = size.maxDimension * 0.78f
                drawLine(
                    color = SumiInk.copy(alpha = alpha),
                    start = Offset(cx + cos(rad).toFloat() * startR, cy + sin(rad).toFloat() * startR),
                    end = Offset(cx + cos(rad).toFloat() * endR, cy + sin(rad).toFloat() * endR),
                    strokeWidth = 2f,
                )
            }
        }

        val activeTip: Offset? = when (diagramType) {
            DiagramType.LINE_WEIGHT -> animateLineWeight(stageIndex, stageProgress, pulsePhase)
            DiagramType.ONE_POINT_PERSPECTIVE -> animateOnePoint(stageIndex, stageProgress, pulsePhase)
            DiagramType.TWO_POINT_PERSPECTIVE -> animateTwoPoint(stageIndex, stageProgress, pulsePhase)
            DiagramType.THREE_POINT_PERSPECTIVE -> animateThreePoint(stageIndex, stageProgress, pulsePhase)
            DiagramType.LOOMIS_HEAD -> animateLoomis(stageIndex, stageProgress, pulsePhase)
            DiagramType.MANGA_EYES -> animateEyes(stageIndex, stageProgress, pulsePhase)
            DiagramType.BODY_PROPORTIONS -> animateBody(stageIndex, stageProgress, pulsePhase)
            DiagramType.LINE_OF_ACTION -> animateAction(stageIndex, stageProgress, pulsePhase)
            DiagramType.HAIR_FLOW -> animateHair(stageIndex, stageProgress, pulsePhase)
            DiagramType.CLOTHING_FOLDS -> animateFolds(stageIndex, stageProgress, pulsePhase)
            DiagramType.BACKGROUNDS_INTERIOR -> animateTwoPoint(stageIndex, stageProgress, pulsePhase)
            DiagramType.PANEL_LAYOUT -> animatePanels(stageIndex, stageProgress, pulsePhase)
        }

        if (activeTip != null && isPlaying) {
            val nibColor = if (stageIndex <= 1) DraftingBlue else VermilionRed
            drawPenNibCursor(activeTip, nibColor)
        }
    }
}

private fun s(stage: Int, currentStage: Int, localProgress: Float, start: Float = 0f, end: Float = 1f): Float =
    when {
        currentStage > stage -> 1f
        currentStage < stage -> 0f
        else -> subProgress(localProgress, start, end)
    }

private fun DrawScope.animateLineWeight(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        drawAnimatedLine(DraftingBlue.copy(0.6f), Offset(w * 0.1f, h * 0.24f), Offset(w * 0.9f, h * 0.24f), 2.5f, subProgress(p0, 0f, 0.4f), dash)?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), Offset(w * 0.1f, h * 0.50f), Offset(w * 0.9f, h * 0.50f), 2.5f, subProgress(p0, 0.35f, 0.7f), dash)?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), Offset(w * 0.1f, h * 0.76f), Offset(w * 0.9f, h * 0.76f), 2.5f, subProgress(p0, 0.65f, 1f), dash)?.let { tip = it }
    }

    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val leftOval = Path().apply { addOval(Rect(w * 0.18f, h * 0.36f, w * 0.46f, h * 0.64f)) }
        val rightOval = Path().apply { addOval(Rect(w * 0.54f, h * 0.36f, w * 0.82f, h * 0.64f)) }
        drawAnimatedPath(leftOval, DraftingBlue, 3f, subProgress(p1, 0f, 0.55f))?.let { tip = it }
        drawAnimatedPath(rightOval, DraftingBlue, 3f, subProgress(p1, 0.45f, 1f))?.let { tip = it }
    }

    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        val curve = Path().apply {
            moveTo(w * 0.12f, h * 0.76f)
            quadraticTo(w * 0.50f, h * 0.58f, w * 0.88f, h * 0.76f)
        }
        drawAnimatedPath(curve, VermilionRed, 4.5f, p2)?.let { tip = it }
        if (p2 > 0.45f) drawPulseMarker(Offset(w * 0.50f, h * 0.67f), 8f, VermilionRed, pulse)
    }

    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        drawAnimatedLine(SumiInk, Offset(w * 0.12f, h * 0.24f), Offset(w * 0.40f, h * 0.24f), 3f, subProgress(p3, 0f, 0.2f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w * 0.40f, h * 0.24f), Offset(w * 0.68f, h * 0.24f), 11f, subProgress(p3, 0.18f, 0.4f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w * 0.68f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), 2.5f, subProgress(p3, 0.36f, 0.5f))?.let { tip = it }
        val leftInk = Path().apply { addOval(Rect(w * 0.18f, h * 0.36f, w * 0.46f, h * 0.64f)) }
        val rightInk = Path().apply { addOval(Rect(w * 0.54f, h * 0.36f, w * 0.82f, h * 0.64f)) }
        drawAnimatedPath(leftInk, SumiInk, 8f, subProgress(p3, 0.42f, 0.7f))?.let { tip = it }
        drawAnimatedPath(rightInk, SumiInk, 3.5f, subProgress(p3, 0.62f, 0.82f))?.let { tip = it }
        val waveInk = Path().apply {
            moveTo(w * 0.12f, h * 0.76f)
            quadraticTo(w * 0.50f, h * 0.58f, w * 0.88f, h * 0.76f)
        }
        drawAnimatedPath(waveInk, SumiInk, 9.5f, subProgress(p3, 0.75f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateOnePoint(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val vp = Offset(w * 0.5f, h * 0.46f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        drawAnimatedLine(DraftingBlue, Offset(0f, vp.y), Offset(w, vp.y), 2.5f, subProgress(p0, 0f, 0.35f), dash)?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), vp, Offset(0f, 0f), 2f, subProgress(p0, 0.3f, 0.55f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), vp, Offset(w, 0f), 2f, subProgress(p0, 0.45f, 0.7f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), vp, Offset(0f, h), 2f, subProgress(p0, 0.65f, 0.85f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.6f), vp, Offset(w, h), 2f, subProgress(p0, 0.75f, 1f))?.let { tip = it }
        if (p0 > 0.2f) drawPulseMarker(vp, 8f, VermilionRed, pulse)
    }

    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val frame = Path().apply { addRect(Rect(w * 0.36f, h * 0.28f, w * 0.64f, h * 0.64f)) }
        drawAnimatedPath(frame, DraftingBlue, 3.5f, p1)?.let { tip = it }
    }

    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed, Offset(w * 0.10f, h * 0.12f), Offset(w * 0.10f, h * 0.88f), 3.5f, subProgress(p2, 0f, 0.3f))?.let { tip = it }
        drawAnimatedLine(VermilionRed, Offset(w * 0.24f, h * 0.22f), Offset(w * 0.24f, h * 0.76f), 3f, subProgress(p2, 0.25f, 0.5f))?.let { tip = it }
        drawAnimatedLine(VermilionRed, Offset(w * 0.10f, h * 0.12f), Offset(w * 0.24f, h * 0.76f), 2.5f, subProgress(p2, 0.45f, 0.75f), dash)?.let { tip = it }
        drawAnimatedLine(VermilionRed, Offset(w * 0.10f, h * 0.88f), Offset(w * 0.24f, h * 0.22f), 2.5f, subProgress(p2, 0.7f, 1f), dash)?.let { tip = it }
    }

    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val frame = Path().apply { addRect(Rect(w * 0.36f, h * 0.28f, w * 0.64f, h * 0.64f)) }
        drawAnimatedPath(frame, SumiInk, 5f, subProgress(p3, 0f, 0.32f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(0f, 0f), Offset(w * 0.36f, h * 0.28f), 6.5f, subProgress(p3, 0.25f, 0.45f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w, 0f), Offset(w * 0.64f, h * 0.28f), 6.5f, subProgress(p3, 0.40f, 0.58f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(0f, h), Offset(w * 0.36f, h * 0.64f), 7f, subProgress(p3, 0.52f, 0.70f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w, h), Offset(w * 0.64f, h * 0.64f), 7f, subProgress(p3, 0.64f, 0.80f))?.let { tip = it }
        val win = Path().apply {
            moveTo(w * 0.10f, h * 0.20f); lineTo(w * 0.24f, h * 0.27f)
            lineTo(w * 0.24f, h * 0.45f); lineTo(w * 0.10f, h * 0.43f); close()
        }
        val wp = subProgress(p3, 0.74f, 1f)
        if (wp > 0.85f) drawPath(win, SumiInk.copy(alpha = 0.12f))
        drawAnimatedPath(win, SumiInk, 4.5f, wp)?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateTwoPoint(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val lvp = Offset(w * 0.06f, h * 0.56f); val rvp = Offset(w * 0.94f, h * 0.56f)
    val topC = Offset(w * 0.48f, h * 0.15f); val botC = Offset(w * 0.48f, h * 0.85f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        drawAnimatedLine(DraftingBlue, Offset(0f, lvp.y), Offset(w, rvp.y), 2.5f, subProgress(p0, 0f, 0.6f), dash)?.let { tip = it }
        if (p0 > 0.35f) drawPulseMarker(lvp, 7.5f, VermilionRed, pulse)
        if (p0 > 0.55f) drawPulseMarker(rvp, 7.5f, VermilionRed, pulse + 0.3f)
    }

    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        drawAnimatedLine(DraftingBlue, topC, botC, 4f, subProgress(p1, 0f, 0.25f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.65f), topC, lvp, 2.2f, subProgress(p1, 0.2f, 0.42f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.65f), topC, rvp, 2.2f, subProgress(p1, 0.38f, 0.6f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.65f), botC, lvp, 2.2f, subProgress(p1, 0.55f, 0.78f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.65f), botC, rvp, 2.2f, subProgress(p1, 0.72f, 1f))?.let { tip = it }
    }

    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed, lvp, Offset(w * 0.48f, h * 0.38f), 2.5f, subProgress(p2, 0f, 0.5f), dash)?.let { tip = it }
        drawAnimatedLine(VermilionRed, rvp, Offset(w * 0.48f, h * 0.38f), 2.5f, subProgress(p2, 0.45f, 1f), dash)?.let { tip = it }
    }

    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val leftFace = Path().apply {
            moveTo(topC.x, topC.y); lineTo(w * 0.28f, h * 0.34f)
            lineTo(w * 0.28f, h * 0.71f); lineTo(botC.x, botC.y); close()
        }
        val rightFace = Path().apply {
            moveTo(topC.x, topC.y); lineTo(w * 0.72f, h * 0.36f)
            lineTo(w * 0.72f, h * 0.70f); lineTo(botC.x, botC.y); close()
        }
        val lp = subProgress(p3, 0f, 0.48f)
        if (lp > 0.85f) drawPath(leftFace, SumiInk.copy(0.11f))
        drawAnimatedPath(leftFace, SumiInk, 5.5f, lp)?.let { tip = it }
        drawAnimatedPath(rightFace, SumiInk, 5.5f, subProgress(p3, 0.42f, 0.86f))?.let { tip = it }
        drawAnimatedLine(SumiInk, topC, botC, 8f, subProgress(p3, 0.80f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateThreePoint(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val topVp = Offset(w * 0.5f, h * 0.06f)
    val lvp = Offset(w * 0.05f, h * 0.86f); val rvp = Offset(w * 0.95f, h * 0.86f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        drawAnimatedLine(DraftingBlue, Offset(0f, lvp.y), Offset(w, rvp.y), 2.2f, subProgress(p0, 0f, 0.35f), dash)?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.55f), topVp, Offset(w * 0.24f, h * 0.92f), 2f, subProgress(p0, 0.3f, 0.6f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.55f), topVp, Offset(w * 0.5f, h * 0.96f), 2f, subProgress(p0, 0.5f, 0.8f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.55f), topVp, Offset(w * 0.76f, h * 0.92f), 2f, subProgress(p0, 0.7f, 1f))?.let { tip = it }
        drawPulseMarker(topVp, 8f, VermilionRed, pulse)
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        drawAnimatedLine(DraftingBlue, lvp, Offset(w * 0.5f, h * 0.26f), 2.5f, subProgress(p1, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue, rvp, Offset(w * 0.5f, h * 0.26f), 2.5f, subProgress(p1, 0.45f, 1f))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed, Offset(w * 0.36f, h * 0.42f), Offset(w * 0.5f, h * 0.26f), 3.5f, subProgress(p2, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(VermilionRed, Offset(w * 0.64f, h * 0.42f), Offset(w * 0.5f, h * 0.26f), 3.5f, subProgress(p2, 0.45f, 1f))?.let { tip = it }
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val tower = Path().apply {
            moveTo(w * 0.5f, h * 0.26f); lineTo(w * 0.36f, h * 0.42f); lineTo(w * 0.26f, h * 0.92f)
            lineTo(w * 0.5f, h * 0.96f); lineTo(w * 0.74f, h * 0.92f); lineTo(w * 0.64f, h * 0.42f); close()
        }
        if (p3 > 0.75f) drawPath(tower, SumiInk.copy(0.09f))
        drawAnimatedPath(tower, SumiInk, 5.5f, subProgress(p3, 0f, 0.75f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w * 0.5f, h * 0.26f), Offset(w * 0.5f, h * 0.96f), 7f, subProgress(p3, 0.7f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateLoomis(stage: Int, p: Float, pulse: Float): Offset? {
    val cx = size.width * 0.5f; val cy = size.height * 0.42f; val r = size.height * 0.26f
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        val sphere = Path().apply { addOval(Rect(cx - r, cy - r, cx + r, cy + r)) }
        val side = Path().apply { addOval(Rect(cx + r * 0.32f, cy - r * 0.68f, cx + r * 0.92f, cy + r * 0.68f)) }
        drawAnimatedPath(sphere, DraftingBlue, 3.5f, subProgress(p0, 0f, 0.65f))?.let { tip = it }
        drawAnimatedPath(side, DraftingBlue.copy(0.75f), 2.5f, subProgress(p0, 0.55f, 1f))?.let { tip = it }
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val vAxis = Path().apply {
            moveTo(cx - r * 0.08f, cy - r); quadraticTo(cx - r * 0.48f, cy + r * 0.25f, cx - r * 0.22f, cy + r * 1.48f)
        }
        val bAxis = Path().apply {
            moveTo(cx - r, cy - r * 0.06f); quadraticTo(cx - r * 0.2f, cy + r * 0.14f, cx + r * 0.92f, cy - r * 0.08f)
        }
        drawAnimatedPath(vAxis, DraftingBlue, 3f, subProgress(p1, 0f, 0.5f))?.let { tip = it }
        drawAnimatedPath(bAxis, DraftingBlue, 3f, subProgress(p1, 0.45f, 1f))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        val jaw = Path().apply {
            moveTo(cx + r * 0.56f, cy + r * 0.22f); lineTo(cx + r * 0.40f, cy + r * 0.96f)
            lineTo(cx - r * 0.22f, cy + r * 1.48f); lineTo(cx - r * 0.76f, cy + r * 0.85f); lineTo(cx - r * 0.82f, cy + r * 0.12f)
        }
        drawAnimatedPath(jaw, VermilionRed, 3.8f, p2)?.let { tip = it }
        if (p2 > 0.55f) drawPulseMarker(Offset(cx - r * 0.22f, cy + r * 1.48f), 6.5f, VermilionRed, pulse)
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val faceInk = Path().apply {
            moveTo(cx - r * 0.80f, cy + r * 0.06f); lineTo(cx - r * 0.76f, cy + r * 0.84f)
            quadraticTo(cx - r * 0.55f, cy + r * 1.18f, cx - r * 0.22f, cy + r * 1.48f)
            quadraticTo(cx + r * 0.20f, cy + r * 1.24f, cx + r * 0.42f, cy + r * 0.95f)
            lineTo(cx + r * 0.58f, cy + r * 0.25f)
        }
        drawAnimatedPath(faceInk, SumiInk, 6f, subProgress(p3, 0f, 0.55f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - r * 0.68f, cy + r * 0.28f), Offset(cx - r * 0.40f, cy + r * 0.30f), 7f, subProgress(p3, 0.5f, 0.66f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - r * 0.12f, cy + r * 0.30f), Offset(cx + r * 0.24f, cy + r * 0.24f), 7.5f, subProgress(p3, 0.62f, 0.78f))?.let { tip = it }
        if (p3 > 0.75f) {
            drawCircle(SumiInk, 6.5f, Offset(cx - r * 0.52f, cy + r * 0.42f))
            drawCircle(SumiInk, 7.5f, Offset(cx + r * 0.05f, cy + r * 0.39f))
        }
        drawAnimatedLine(SumiInk, Offset(cx - r * 0.32f, cy + r * 0.72f), Offset(cx - r * 0.38f, cy + r * 0.80f), 4f, subProgress(p3, 0.78f, 0.9f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - r * 0.42f, cy + r * 1.06f), Offset(cx - r * 0.12f, cy + r * 1.04f), 4f, subProgress(p3, 0.88f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateEyes(stage: Int, p: Float, pulse: Float): Offset? {
    val cx = size.width * 0.5f; val cy = size.height * 0.5f
    val w = size.width * 0.58f; val h = size.height * 0.42f
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        val eyeBall = Path().apply { addOval(Rect(cx - h * 0.72f, cy - h * 0.72f, cx + h * 0.72f, cy + h * 0.72f)) }
        drawAnimatedPath(eyeBall, DraftingBlue.copy(0.6f), 2.5f, subProgress(p0, 0f, 0.65f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue, Offset(cx - w * 0.6f, cy), Offset(cx + w * 0.6f, cy), 2f, subProgress(p0, 0.6f, 1f), PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))?.let { tip = it }
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val iris = Path().apply { addOval(Rect(cx - h * 0.34f, cy - h * 0.38f, cx + h * 0.34f, cy + h * 0.48f)) }
        drawAnimatedPath(iris, DraftingBlue, 3.5f, p1)?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed, Offset(cx - w * 0.48f, cy - h * 0.64f), Offset(cx + w * 0.45f, cy - h * 0.48f), 4.5f, subProgress(p2, 0f, 0.6f))?.let { tip = it }
        if (p2 > 0.5f) drawPulseMarker(Offset(cx - h * 0.16f, cy - h * 0.14f), 8f, VermilionRed, pulse)
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val topLid = Path().apply {
            moveTo(cx - w * 0.48f, cy - h * 0.10f)
            quadraticTo(cx, cy - h * 0.58f, cx + w * 0.48f, cy - h * 0.18f)
        }
        drawAnimatedPath(topLid, SumiInk, 13f, subProgress(p3, 0f, 0.38f))?.let { tip = it }
        val iris = Path().apply { addOval(Rect(cx - h * 0.34f, cy - h * 0.38f, cx + h * 0.34f, cy + h * 0.48f)) }
        drawAnimatedPath(iris, SumiInk, 5f, subProgress(p3, 0.32f, 0.65f))?.let { tip = it }
        if (p3 > 0.62f) {
            drawCircle(SumiInk, h * 0.18f, Offset(cx, cy + h * 0.04f))
            drawCircle(Color.White, h * 0.10f, Offset(cx - h * 0.16f, cy - h * 0.14f))
            drawCircle(Color.White, h * 0.05f, Offset(cx + h * 0.18f, cy + h * 0.22f))
        }
        drawAnimatedLine(SumiInk, Offset(cx - w * 0.30f, cy + h * 0.48f), Offset(cx + w * 0.24f, cy + h * 0.46f), 4f, subProgress(p3, 0.68f, 0.84f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - w * 0.48f, cy - h * 0.64f), Offset(cx + w * 0.45f, cy - h * 0.48f), 7.5f, subProgress(p3, 0.80f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateBody(stage: Int, p: Float, pulse: Float): Offset? {
    val cx = size.width * 0.5f; val top = size.height * 0.09f
    val totalH = size.height * 0.82f; val headH = totalH / 7f
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        for (i in 0..7) {
            val y = top + i * headH
            drawAnimatedLine(DraftingBlue.copy(0.45f), Offset(size.width * 0.22f, y), Offset(size.width * 0.78f, y), 1.8f, subProgress(p0, i * 0.09f, (i + 1) * 0.11f), dash)
        }
        val head = Path().apply { addOval(Rect(cx - headH * 0.4f, top, cx + headH * 0.4f, top + headH)) }
        drawAnimatedPath(head, DraftingBlue, 3f, subProgress(p0, 0.6f, 1f))?.let { tip = it }
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val chest = Path().apply { addRect(Rect(cx - headH * 0.72f, top + headH * 1.3f, cx + headH * 0.72f, top + headH * 2.85f)) }
        val pelvis = Path().apply { addRect(Rect(cx - headH * 0.6f, top + headH * 3.1f, cx + headH * 0.6f, top + headH * 3.95f)) }
        drawAnimatedPath(chest, DraftingBlue, 3.5f, subProgress(p1, 0f, 0.55f))?.let { tip = it }
        drawAnimatedPath(pelvis, DraftingBlue, 3.5f, subProgress(p1, 0.5f, 1f))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed, Offset(cx - headH * 0.95f, top + headH * 1.45f), Offset(cx + headH * 0.95f, top + headH * 1.25f), 4.5f, subProgress(p2, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(VermilionRed, Offset(cx - headH * 0.70f, top + headH * 3.40f), Offset(cx + headH * 0.70f, top + headH * 3.60f), 4.5f, subProgress(p2, 0.45f, 1f))?.let { tip = it }
        if (p2 > 0.8f) drawPulseMarker(Offset(cx, top + headH * 3.5f), 6f, VermilionRed, pulse)
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val head = Path().apply { addOval(Rect(cx - headH * 0.4f, top, cx + headH * 0.4f, top + headH)) }
        drawAnimatedPath(head, SumiInk, 5f, subProgress(p3, 0f, 0.25f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - headH * 0.38f, top + headH * 3.95f), Offset(cx - headH * 0.44f, top + headH * 6.9f), 6f, subProgress(p3, 0.2f, 0.45f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx + headH * 0.38f, top + headH * 3.95f), Offset(cx + headH * 0.52f, top + headH * 6.9f), 6f, subProgress(p3, 0.4f, 0.65f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx - headH * 0.78f, top + headH * 1.42f), Offset(cx - headH * 1.05f, top + headH * 3.7f), 5.5f, subProgress(p3, 0.6f, 0.82f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(cx + headH * 0.78f, top + headH * 1.28f), Offset(cx + headH * 1.08f, top + headH * 3.5f), 5.5f, subProgress(p3, 0.78f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateAction(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val sCurve = Path().apply {
        moveTo(w * 0.62f, h * 0.14f)
        cubicTo(w * 0.28f, h * 0.30f, w * 0.25f, h * 0.60f, w * 0.68f, h * 0.88f)
    }
    var tip: Offset? = null
    drawAnimatedPath(sCurve, VermilionRed, if (stage == 0) 7f else 4f, s(0, stage, p))?.let { tip = it }

    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val head = Path().apply { addOval(Rect(w * 0.50f, h * 0.10f, w * 0.66f, h * 0.26f)) }
        val torso = Path().apply { addOval(Rect(w * 0.36f, h * 0.28f, w * 0.54f, h * 0.50f)) }
        drawAnimatedPath(head, DraftingBlue, 3.2f, subProgress(p1, 0f, 0.45f))?.let { tip = it }
        drawAnimatedPath(torso, DraftingBlue, 3.2f, subProgress(p1, 0.4f, 1f))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        drawAnimatedLine(VermilionRed.copy(0.7f), Offset(w * 0.20f, h * 0.36f), Offset(w * 0.78f, h * 0.26f), 3.5f, subProgress(p2, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(VermilionRed.copy(0.7f), Offset(w * 0.24f, h * 0.56f), Offset(w * 0.72f, h * 0.44f), 3f, subProgress(p2, 0.45f, 1f))?.let { tip = it }
        drawPulseMarker(Offset(w * 0.78f, h * 0.26f), 6.5f, VermilionRed, pulse)
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val body = Path().apply {
            moveTo(w * 0.52f, h * 0.26f); quadraticTo(w * 0.33f, h * 0.44f, w * 0.44f, h * 0.62f); lineTo(w * 0.68f, h * 0.88f)
        }
        drawAnimatedPath(body, SumiInk, 7f, subProgress(p3, 0f, 0.48f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w * 0.44f, h * 0.62f), Offset(w * 0.24f, h * 0.84f), 6f, subProgress(p3, 0.42f, 0.72f))?.let { tip = it }
        drawAnimatedLine(SumiInk, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.82f, h * 0.22f), 6f, subProgress(p3, 0.68f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateHair(stage: Int, p: Float, pulse: Float): Offset? {
    val cx = size.width * 0.5f; val cy = size.height * 0.48f; val r = size.height * 0.28f
    val crown = Offset(cx + r * 0.1f, cy - r * 0.92f)
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        val head = Path().apply { addOval(Rect(cx - r, cy - r, cx + r, cy + r)) }
        drawAnimatedPath(head, DraftingBlue, 3f, subProgress(p0, 0f, 0.75f))?.let { tip = it }
        if (p0 > 0.6f) drawPulseMarker(crown, 8f, VermilionRed, pulse)
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        val vol = Path().apply { addOval(Rect(cx - r * 1.24f, cy - r * 1.32f, cx + r * 1.24f, cy + r * 1.16f)) }
        drawAnimatedPath(vol, DraftingBlue.copy(0.65f), 2.5f, p1, PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        listOf(-140, -90, -45, 0, 45).forEachIndexed { idx, deg ->
            val rad = Math.toRadians(deg.toDouble())
            val end = Offset(crown.x + cos(rad).toFloat() * r * 1.4f, crown.y + sin(rad).toFloat().coerceAtLeast(0.1f) * r * 1.7f + r * 0.5f)
            drawAnimatedLine(VermilionRed.copy(0.75f), crown, end, 2.8f, subProgress(p2, idx * 0.16f, (idx + 1) * 0.2f))?.let { tip = it }
        }
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val lock1 = Path().apply {
            moveTo(crown.x, crown.y); quadraticTo(cx - r * 1.25f, cy - r * 0.3f, cx - r * 1.15f, cy + r * 0.95f)
            quadraticTo(cx - r * 0.75f, cy + r * 0.2f, cx - r * 0.35f, cy - r * 0.1f)
        }
        val lock2 = Path().apply {
            moveTo(crown.x, crown.y); quadraticTo(cx + r * 1.3f, cy - r * 0.2f, cx + r * 1.35f, cy + r * 0.75f)
            quadraticTo(cx + r * 0.85f, cy + r * 0.1f, cx + r * 0.45f, cy - r * 0.05f)
        }
        drawAnimatedPath(lock1, SumiInk, 6f, subProgress(p3, 0f, 0.42f))?.let { tip = it }
        drawAnimatedPath(lock2, SumiInk, 6f, subProgress(p3, 0.38f, 0.78f))?.let { tip = it }
        drawAnimatedLine(SumiInk, crown, Offset(cx - r * 0.2f, cy + r * 0.12f), 5.5f, subProgress(p3, 0.72f, 0.88f))?.let { tip = it }
        drawAnimatedLine(SumiInk, crown, Offset(cx + r * 0.18f, cy + r * 0.22f), 5.5f, subProgress(p3, 0.84f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animateFolds(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    val aL = Offset(w * 0.26f, h * 0.22f); val aR = Offset(w * 0.74f, h * 0.22f)
    var tip: Offset? = null

    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        drawAnimatedLine(DraftingBlue, aL, Offset(w * 0.22f, h * 0.86f), 2.8f, subProgress(p0, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue, aR, Offset(w * 0.78f, h * 0.86f), 2.8f, subProgress(p0, 0.45f, 1f))?.let { tip = it }
        drawPulseMarker(aL, 8f, VermilionRed, pulse)
        drawPulseMarker(aR, 8f, VermilionRed, pulse + 0.35f)
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        drawAnimatedLine(DraftingBlue.copy(0.65f), aL, Offset(w * 0.48f, h * 0.56f), 2.5f, subProgress(p1, 0f, 0.5f))?.let { tip = it }
        drawAnimatedLine(DraftingBlue.copy(0.65f), aR, Offset(w * 0.52f, h * 0.56f), 2.5f, subProgress(p1, 0.45f, 1f))?.let { tip = it }
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        val g = Path().apply { moveTo(aL.x, aL.y); quadraticTo(w * 0.5f, h * 0.48f, aR.x, aR.y) }
        drawAnimatedPath(g, VermilionRed, 4f, p2, PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))?.let { tip = it }
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val d1 = Path().apply { moveTo(aL.x, aL.y); quadraticTo(w * 0.5f, h * 0.46f, aR.x, aR.y) }
        val d2 = Path().apply { moveTo(w * 0.25f, h * 0.42f); quadraticTo(w * 0.5f, h * 0.68f, w * 0.75f, h * 0.42f) }
        val d3 = Path().apply { moveTo(w * 0.23f, h * 0.62f); quadraticTo(w * 0.5f, h * 0.86f, w * 0.77f, h * 0.62f) }
        drawAnimatedPath(d1, SumiInk, 6f, subProgress(p3, 0f, 0.36f))?.let { tip = it }
        drawAnimatedPath(d2, SumiInk, 5.5f, subProgress(p3, 0.32f, 0.68f))?.let { tip = it }
        drawAnimatedPath(d3, SumiInk, 5f, subProgress(p3, 0.64f, 1f))?.let { tip = it }
    }
    return tip
}

private fun DrawScope.animatePanels(stage: Int, p: Float, pulse: Float): Offset? {
    val w = size.width; val h = size.height
    var tip: Offset? = null
    val p0 = s(0, stage, p)
    if (p0 > 0f) {
        val bleed = Path().apply { addRect(Rect(w * 0.08f, h * 0.06f, w * 0.92f, h * 0.94f)) }
        drawAnimatedPath(bleed, DraftingBlue, 2.5f, p0, PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))?.let { tip = it }
    }
    val p1 = s(1, stage, p)
    if (p1 > 0f) {
        if (p1 > 0.2f) drawRect(SumiInk.copy(0.08f * subProgress(p1, 0.2f, 0.5f)), Offset(w * 0.52f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.30f))
        if (p1 > 0.45f) drawRect(SumiInk.copy(0.08f * subProgress(p1, 0.45f, 0.75f)), Offset(w * 0.12f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.30f))
        if (p1 > 0.7f) drawRect(SumiInk.copy(0.08f * subProgress(p1, 0.7f, 1f)), Offset(w * 0.12f, h * 0.50f), androidx.compose.ui.geometry.Size(w * 0.76f, h * 0.38f))
    }
    val p2 = s(2, stage, p)
    if (p2 > 0f) {
        val zArrow = Path().apply {
            moveTo(w * 0.76f, h * 0.24f); lineTo(w * 0.26f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.68f); lineTo(w * 0.22f, h * 0.68f)
        }
        drawAnimatedPath(zArrow, VermilionRed, 5.5f, p2)?.let { tip = it }
        drawPulseMarker(Offset(w * 0.76f, h * 0.24f), 8f, VermilionRed, pulse)
    }
    val p3 = s(3, stage, p)
    if (p3 > 0f) {
        val pan1 = Path().apply { addRect(Rect(w * 0.52f, h * 0.12f, w * 0.88f, h * 0.42f)) }
        val pan2 = Path().apply { addRect(Rect(w * 0.12f, h * 0.12f, w * 0.48f, h * 0.42f)) }
        val pan3 = Path().apply { addRect(Rect(w * 0.12f, h * 0.50f, w * 0.88f, h * 0.88f)) }
        drawAnimatedPath(pan1, SumiInk, 6f, subProgress(p3, 0f, 0.32f))?.let { tip = it }
        drawAnimatedPath(pan2, SumiInk, 6f, subProgress(p3, 0.28f, 0.62f))?.let { tip = it }
        drawAnimatedPath(pan3, SumiInk, 7f, subProgress(p3, 0.58f, 1f))?.let { tip = it }
    }
    return tip
}
