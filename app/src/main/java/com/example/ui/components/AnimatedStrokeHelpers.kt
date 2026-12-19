package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.VermilionRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a line segment smoothly from [start] to [end] based on [progress] (0f..1f),
 * returning the active pen tip position when currently drawing.
 */
fun DrawScope.drawAnimatedLine(
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float,
    progress: Float,
    pathEffect: PathEffect? = null,
    cap: StrokeCap = StrokeCap.Round,
): Offset? {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f) return null
    val current = Offset(
        x = start.x + (end.x - start.x) * p,
        y = start.y + (end.y - start.y) * p,
    )
    drawLine(
        color = color,
        start = start,
        end = current,
        strokeWidth = strokeWidth,
        pathEffect = pathEffect,
        cap = cap,
    )
    return if (p < 0.99f) current else null
}

/**
 * Draws a partial [Path] using [PathMeasure] to simulate live stroke-by-stroke manga drawing.
 */
fun DrawScope.drawAnimatedPath(
    path: Path,
    color: Color,
    strokeWidth: Float,
    progress: Float,
    pathEffect: PathEffect? = null,
    cap: StrokeCap = StrokeCap.Round,
    join: StrokeJoin = StrokeJoin.Round,
): Offset? {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f) return null
    if (p >= 0.995f) {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth, cap = cap, join = join, pathEffect = pathEffect),
        )
        return null
    }
    val measure = PathMeasure().apply { setPath(path, false) }
    val segment = Path()
    val stop = measure.length * p
    measure.getSegment(0f, stop, segment, true)
    drawPath(
        path = segment,
        color = color,
        style = Stroke(width = strokeWidth, cap = cap, join = join, pathEffect = pathEffect),
    )
    return runCatching { measure.getPosition(stop) }.getOrNull()
}

/**
 * Draws a pulsing guide ring (used for vanishing points, crown points, and anchor pins).
 */
fun DrawScope.drawPulseMarker(
    center: Offset,
    baseRadius: Float,
    color: Color,
    phase: Float,
) {
    val pulse = (phase % 1f)
    drawCircle(
        color = color.copy(alpha = (1f - pulse) * 0.45f),
        radius = baseRadius + pulse * baseRadius * 2.2f,
        center = center,
        style = Stroke(width = 3f),
    )
    drawCircle(color = color, radius = baseRadius, center = center)
    drawCircle(color = Color.White, radius = baseRadius * 0.38f, center = center)
}

/**
 * Renders an animated stylized Japanese G-pen nib cursor tracking the active stroke tip.
 */
fun DrawScope.drawPenNibCursor(tip: Offset, color: Color = VermilionRed) {
    val angle = -42.0 * PI / 180.0
    val len = 34f
    val back = Offset(
        x = tip.x + (cos(angle) * len).toFloat(),
        y = tip.y - (sin(angle) * len).toFloat(),
    )
    val perp = Offset(
        x = (sin(angle) * 9f).toFloat(),
        y = (cos(angle) * 9f).toFloat(),
    )
    val nib = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(tip.x + (back.x - tip.x) * 0.55f + perp.x, tip.y + (back.y - tip.y) * 0.55f + perp.y)
        lineTo(back.x, back.y)
        lineTo(tip.x + (back.x - tip.x) * 0.55f - perp.x, tip.y + (back.y - tip.y) * 0.55f - perp.y)
        close()
    }
    // Ink spark ring at tip
    drawCircle(color = color.copy(alpha = 0.25f), radius = 14f, center = tip)
    drawPath(nib, color = Color(0xFF15141A))
    drawPath(nib, color = Color.White, style = Stroke(width = 2f))
    drawCircle(color = color, radius = 4.5f, center = tip)
}

/** Maps a stage sub-window [start, end] inside 0f..1f to local 0f..1f progress. */
fun subProgress(progress: Float, start: Float, end: Float): Float {
    if (progress <= start) return 0f
    if (progress >= end) return 1f
    return ((progress - start) / (end - start)).coerceIn(0f, 1f)
}
