package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AtlasPlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Procedural textbook renderers for the 2 new historic Visual Encyclopedia categories:
 * CLOTHING (480 plates: 4 fold types, sleeves, skirts, anime sneakers & combat boots)
 * FX_ACTION (480 plates: Shuchu-sen, sword arcs, lightning, explosions, aura, smoke, glass, shockwave)
 */
internal fun DrawScope.drawClothingAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val isFootwear = plate.paramA >= 6
    val tensionShift = (plate.paramB - 2.5f) * w * 0.045f
    val strokeW = if (plate.paramD == 1) 4.4f else 2.8f
    val ink = if (stage >= 2) AtlasInk else AtlasBlue

    if (isFootwear) {
        val isBoot = plate.paramA == 7
        val baseY = h * 0.72f
        val topY = if (isBoot) h * 0.24f else h * 0.46f
        val solePath = Path().apply {
            moveTo(cx - w * 0.32f, baseY)
            lineTo(cx + w * 0.34f, baseY)
            lineTo(cx + w * 0.30f, baseY + h * 0.09f)
            lineTo(cx - w * 0.30f, baseY + h * 0.09f)
            close()
        }
        // Blue wedge construction box
        drawRect(
            color = AtlasBlue.copy(alpha = 0.5f),
            topLeft = Offset(cx - w * 0.34f, topY),
            size = Size(w * 0.68f, baseY - topY + h * 0.09f),
            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
        )
        // Upper silhouette
        val shoe = Path().apply {
            moveTo(cx - w * 0.28f, baseY)
            lineTo(cx - w * 0.24f, topY)
            lineTo(cx + w * 0.02f, topY + h * 0.04f)
            lineTo(cx + w * 0.08f, h * 0.56f)
            quadraticTo(cx + w * 0.32f, h * 0.58f, cx + w * 0.34f, baseY)
            close()
        }
        drawPath(shoe, if (stage >= 3 && isBoot) AtlasShade else Color.White)
        drawPath(shoe, ink, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        drawPath(solePath, if (stage >= 3) AtlasInk else Color.White)
        drawPath(solePath, ink, style = Stroke(width = strokeW))

        if (stage >= 1) {
            // Red arch/lace guide
            drawLine(AtlasRed, Offset(cx - w * 0.02f, topY + h * 0.06f), Offset(cx + w * 0.14f, h * 0.62f), 2.2f)
            drawCircle(AtlasRed, 5.5f, Offset(cx + w * 0.08f, h * 0.56f))
        }
        if (stage >= 2) {
            val laces = if (isBoot) 5 else 3
            for (i in 0 until laces) {
                val y = topY + h * (0.10f + i * (if (isBoot) 0.085f else 0.07f))
                drawLine(if (stage >= 3 && isBoot) Color.White else AtlasInk, Offset(cx - w * 0.08f, y), Offset(cx + w * 0.06f, y + 6f), 2.4f, cap = StrokeCap.Round)
            }
        }
        return
    }

    // Garment & Fold types (0..5)
    val anchorL = Offset(cx - w * 0.22f + tensionShift * 0.4f, h * 0.18f)
    val anchorR = Offset(cx + w * 0.22f + tensionShift * 0.4f, h * 0.18f)
    val bottomL = Offset(cx - w * 0.28f - tensionShift * 0.3f, h * 0.84f)
    val bottomR = Offset(cx + w * 0.28f - tensionShift * 0.3f, h * 0.84f)

    // Blue fabric silhouette frame
    val clothOutline = Path().apply {
        moveTo(anchorL.x, anchorL.y)
        lineTo(anchorR.x, anchorR.y)
        lineTo(bottomR.x, bottomR.y)
        lineTo(bottomL.x, bottomL.y)
        close()
    }
    drawPath(clothOutline, Color.White)
    drawPath(clothOutline, ink, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    // Red tension anchor pins
    if (stage >= 1) {
        drawCircle(AtlasRed, 6f, anchorL)
        drawCircle(AtlasRed, 6f, anchorR)
        drawLine(AtlasRed.copy(alpha = 0.6f), anchorL, Offset(cx + tensionShift, cy), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
        drawLine(AtlasRed.copy(alpha = 0.6f), anchorR, Offset(cx + tensionShift, cy), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
    }

    // Distinct fold geometry per paramA
    val foldColor = if (stage >= 2) AtlasInk else AtlasBlue
    when (plate.paramA) {
        0 -> { // Pipe folds
            for (i in -2..2) {
                val x = cx + i * w * 0.10f
                drawLine(foldColor, Offset(x, h * 0.20f), Offset(x + tensionShift * 0.6f, h * 0.82f), strokeW * 0.85f, cap = StrokeCap.Round)
            }
        }
        1 -> { // Zigzag folds
            val zig = Path().apply {
                moveTo(cx - w * 0.16f, h * 0.24f)
                lineTo(cx + w * 0.18f + tensionShift, h * 0.42f)
                lineTo(cx - w * 0.18f, h * 0.60f)
                lineTo(cx + w * 0.16f + tensionShift, h * 0.78f)
            }
            drawPath(zig, foldColor, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        2 -> { // Drape U-folds
            for (i in 0..3) {
                val y = h * (0.30f + i * 0.14f)
                val drape = Path().apply {
                    moveTo(anchorL.x, y - h * 0.04f)
                    quadraticTo(cx + tensionShift, y + h * 0.14f, anchorR.x, y - h * 0.04f)
                }
                drawPath(drape, foldColor, style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round))
            }
        }
        3 -> { // Spiral folds radiating from elbow/knee
            val pivot = Offset(cx + tensionShift * 0.5f, cy)
            for (i in 0..4) {
                val ang = (i * 0.42f - 0.84f)
                drawLine(foldColor, pivot, Offset(pivot.x + cos(ang) * w * 0.26f, pivot.y + sin(ang) * h * 0.26f), strokeW * 0.8f, cap = StrokeCap.Round)
            }
        }
        4 -> { // Sleeve bend
            drawRoundRect(foldColor, Offset(cx - w * 0.30f, cy - h * 0.16f), Size(w * 0.60f, h * 0.20f), CornerRadius(18f, 18f), style = Stroke(width = strokeW))
            drawLine(foldColor, Offset(cx, cy - h * 0.16f), Offset(cx - w * 0.08f, cy + h * 0.04f), strokeW * 0.9f)
            drawLine(foldColor, Offset(cx + w * 0.08f, cy - h * 0.14f), Offset(cx + w * 0.02f, cy + h * 0.04f), strokeW * 0.8f)
        }
        else -> { // Pleated skirt
            val pleats = 6
            for (i in 1 until pleats) {
                val tx = anchorL.x + (anchorR.x - anchorL.x) * (i.toFloat() / pleats)
                val bx = bottomL.x + (bottomR.x - bottomL.x) * (i.toFloat() / pleats)
                drawLine(foldColor, Offset(tx, anchorL.y), Offset(bx, bottomL.y), strokeW * 0.8f)
            }
        }
    }

    if (stage >= 3) {
        val shade = Path().apply {
            moveTo(cx + tensionShift * 0.3f, anchorR.y)
            lineTo(anchorR.x, anchorR.y)
            lineTo(bottomR.x, bottomR.y)
            lineTo(cx + tensionShift * 0.2f, bottomR.y)
            close()
        }
        drawPath(shade, AtlasTone)
    }
}

internal fun DrawScope.drawFxActionAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val invert = plate.paramD == 0
    val bg = if (invert && stage >= 3) AtlasInk else AtlasPaper
    val fg = if (invert && stage >= 3) Color.White else AtlasInk
    drawRect(bg, Offset.Zero, size)

    val focusOffset = when (plate.paramC) {
        1 -> Offset(w * 0.68f, h * 0.50f)
        2 -> Offset(w * 0.32f, h * 0.50f)
        3 -> Offset(w * 0.50f, h * 0.30f)
        else -> Offset(w * 0.50f, h * 0.50f)
    }
    val density = 14 + plate.paramB * 6
    val rMax = maxOf(w, h) * 0.78f
    val clearR = minOf(w, h) * (0.20f - (plate.paramB * 0.012f)).coerceAtLeast(0.09f)

    if (stage >= 1) {
        drawCircle(AtlasRed.copy(alpha = 0.55f), clearR, focusOffset, style = Stroke(width = 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))))
    }

    when (plate.paramA) {
        0 -> { // Shuchu-sen radial impact lines
            for (i in 0 until density) {
                val ang = (2 * PI * i / density).toFloat()
                val startR = clearR * (0.9f + (i % 3) * 0.14f)
                drawLine(
                    if (stage >= 2) fg else AtlasBlue,
                    Offset(focusOffset.x + cos(ang) * startR, focusOffset.y + sin(ang) * startR),
                    Offset(focusOffset.x + cos(ang) * rMax, focusOffset.y + sin(ang) * rMax),
                    strokeWidth = if (i % 2 == 0) 3.4f else 1.5f,
                    cap = StrokeCap.Round,
                )
            }
        }
        1 -> { // Dynamic sword slash arc
            rotate(degrees = (plate.paramC - 2) * 18f, pivot = focusOffset) {
                val arcRect = Rect(focusOffset.x - w * 0.42f, focusOffset.y - h * 0.34f, focusOffset.x + w * 0.42f, focusOffset.y + h * 0.34f)
                drawArc(fg, -145f, 130f, false, arcRect.topLeft, arcRect.size, style = Stroke(width = 16f + plate.paramB * 2f, cap = StrokeCap.Round))
                drawArc(AtlasRed, -140f, 115f, false, arcRect.topLeft, arcRect.size, style = Stroke(width = 4f, cap = StrokeCap.Round))
            }
        }
        2 -> { // Lightning bolt strike
            val bolt = Path().apply {
                moveTo(focusOffset.x - w * 0.08f, h * 0.05f)
                lineTo(focusOffset.x + w * 0.12f, h * 0.34f)
                lineTo(focusOffset.x - w * 0.04f, h * 0.40f)
                lineTo(focusOffset.x + w * 0.16f, h * 0.72f)
                lineTo(focusOffset.x - w * 0.06f, h * 0.94f)
            }
            drawPath(bolt, fg, style = Stroke(width = 10f + plate.paramB * 1.5f, join = StrokeJoin.Miter))
            if (stage >= 3) drawPath(bolt, Color(0xFFFDE047), style = Stroke(width = 3.5f))
        }
        3 -> { // Explosion burst
            val burst = Path()
            val spikes = 12 + plate.paramB * 2
            for (i in 0 until spikes * 2) {
                val ang = (PI * i / spikes).toFloat()
                val rad = if (i % 2 == 0) clearR * 2.1f else clearR * 0.85f
                val px = focusOffset.x + cos(ang) * rad
                val py = focusOffset.y + sin(ang) * rad
                if (i == 0) burst.moveTo(px, py) else burst.lineTo(px, py)
            }
            burst.close()
            drawPath(burst, if (stage >= 3) AtlasRed.copy(alpha = 0.25f) else Color.Transparent)
            drawPath(burst, fg, style = Stroke(width = 3.5f, join = StrokeJoin.Miter))
        }
        4 -> { // Power aura flames rising
            for (i in -3..3) {
                val bx = focusOffset.x + i * w * 0.09f
                val flame = Path().apply {
                    moveTo(bx - 10f, h * 0.88f)
                    quadraticTo(bx - 18f, h * 0.48f, bx, h * (0.14f + kotlin.math.abs(i) * 0.06f))
                    quadraticTo(bx + 18f, h * 0.48f, bx + 10f, h * 0.88f)
                }
                drawPath(flame, fg, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
            }
        }
        5 -> { // Manga smoke clouds
            val offsets = listOf(Offset(-0.2f, 0.05f), Offset(0.0f, -0.08f), Offset(0.2f, 0.04f), Offset(-0.1f, 0.16f), Offset(0.12f, 0.15f))
            offsets.forEachIndexed { idx, o ->
                drawCircle(
                    if (stage >= 3) bg else Color.White,
                    clearR * (0.65f + (idx % 2) * 0.22f),
                    Offset(focusOffset.x + o.x * w, focusOffset.y + o.y * h),
                )
                drawCircle(
                    fg,
                    clearR * (0.65f + (idx % 2) * 0.22f),
                    Offset(focusOffset.x + o.x * w, focusOffset.y + o.y * h),
                    style = Stroke(width = 3f),
                )
            }
        }
        6 -> { // Shattered glass shards
            for (i in 0 until 8) {
                val ang = (2 * PI * i / 8 + plate.paramB * 0.2f).toFloat()
                val shard = Path().apply {
                    moveTo(focusOffset.x + cos(ang) * clearR, focusOffset.y + sin(ang) * clearR)
                    lineTo(focusOffset.x + cos(ang + 0.18f) * rMax * 0.52f, focusOffset.y + sin(ang + 0.18f) * rMax * 0.52f)
                    lineTo(focusOffset.x + cos(ang - 0.15f) * rMax * 0.44f, focusOffset.y + sin(ang - 0.15f) * rMax * 0.44f)
                    close()
                }
                drawPath(shard, fg, style = Stroke(width = 2.6f, join = StrokeJoin.Miter))
            }
        }
        else -> { // Concentric shockwave rings
            for (ring in 1..4) {
                drawCircle(
                    fg.copy(alpha = 1f - ring * 0.16f),
                    radius = clearR * (0.55f + ring * 0.42f),
                    center = focusOffset,
                    style = Stroke(width = (7f - ring).coerceAtLeast(1.5f), pathEffect = if (ring % 2 == 0) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null),
                )
            }
        }
    }
}
