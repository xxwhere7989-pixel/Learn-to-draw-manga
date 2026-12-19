package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

enum class SketchGuide(val arabicLabel: String) {
    NONE("ورقة B4"),
    LOOMIS_HEAD("رأس لوميس"),
    MANGA_EYES("عيون مانجا"),
    BODY_7_HEADS("7 رؤوس"),
    PERSPECTIVE_1PT("منظور 1"),
    PERSPECTIVE_2PT("منظور 2"),
    MANGA_PANELS("4 بانلز"),
    SPEED_LINES("خطوط سرعة"),
}

/**
 * Draws authentic Japanese manga drafting grids and B4 manuscript crop marks
 * underneath the student's live strokes on the Sketchpad canvas.
 */
fun DrawScope.drawSketchGuide(guide: SketchGuide, alpha: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val guideBlue = Color(0xFF2563EB).copy(alpha = alpha)
    val guideRed = Color(0xFFD93829).copy(alpha = (alpha * 0.85f).coerceIn(0f, 1f))
    val subtleGrid = Color(0xFF2563EB).copy(alpha = (alpha * 0.25f).coerceIn(0f, 1f))
    val dashed = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

    // Authentic Japanese B4 Manga Manuscript Trim / Live Frame Crop Marks
    val outerPadX = w * 0.055f
    val outerPadY = h * 0.045f
    val innerPadX = w * 0.11f
    val innerPadY = h * 0.09f
    drawRect(
        color = Color(0xFF1F2937).copy(alpha = 0.12f),
        topLeft = Offset(outerPadX, outerPadY),
        size = Size(w - outerPadX * 2f, h - outerPadY * 2f),
        style = Stroke(width = 1.5f),
    )
    drawRect(
        color = Color(0xFF2563EB).copy(alpha = 0.16f),
        topLeft = Offset(innerPadX, innerPadY),
        size = Size(w - innerPadX * 2f, h - innerPadY * 2f),
        style = Stroke(width = 1.2f, pathEffect = dashed),
    )
    // Corner tonbo (register crop marks)
    val markLen = 14f
    listOf(
        Offset(outerPadX, outerPadY),
        Offset(w - outerPadX, outerPadY),
        Offset(outerPadX, h - outerPadY),
        Offset(w - outerPadX, h - outerPadY),
    ).forEach { corner ->
        val dx = if (corner.x < cx) -markLen else markLen
        val dy = if (corner.y < cy) -markLen else markLen
        drawLine(Color(0xFF1F2937).copy(alpha = 0.22f), corner, Offset(corner.x + dx, corner.y), 1.5f)
        drawLine(Color(0xFF1F2937).copy(alpha = 0.22f), corner, Offset(corner.x, corner.y + dy), 1.5f)
    }

    when (guide) {
        SketchGuide.NONE -> {
            // Subtle drafting millimeter dots for free sketching
            val step = (w / 10f).coerceAtLeast(36f)
            var y = innerPadY + step
            while (y < h - innerPadY) {
                var x = innerPadX + step
                while (x < w - innerPadX) {
                    drawCircle(subtleGrid, radius = 1.8f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        SketchGuide.LOOMIS_HEAD -> {
            val r = minOf(w, h) * 0.26f
            val headCy = cy - r * 0.12f
            drawCircle(guideBlue, radius = r, center = Offset(cx, headCy), style = Stroke(3f))
            // Side planes sliced circle
            drawOval(
                color = guideBlue,
                topLeft = Offset(cx - r * 0.34f, headCy - r * 0.68f),
                size = Size(r * 0.68f, r * 1.36f),
                style = Stroke(2f, pathEffect = dashed),
            )
            // Center vertical axis extending to chin
            drawLine(guideRed, Offset(cx, headCy - r * 1.15f), Offset(cx, headCy + r * 1.55f), 2.5f)
            // Brow line, nose line, chin line
            drawLine(guideBlue, Offset(cx - r * 1.05f, headCy), Offset(cx + r * 1.05f, headCy), 2.5f)
            drawLine(guideBlue, Offset(cx - r * 0.9f, headCy - r * 0.65f), Offset(cx + r * 0.9f, headCy - r * 0.65f), 1.8f, pathEffect = dashed)
            drawLine(guideBlue, Offset(cx - r * 0.9f, headCy + r * 0.68f), Offset(cx + r * 0.9f, headCy + r * 0.68f), 1.8f, pathEffect = dashed)
            // Jaw guide path
            val jaw = Path().apply {
                moveTo(cx - r * 0.88f, headCy + r * 0.08f)
                lineTo(cx - r * 0.72f, headCy + r * 0.78f)
                quadraticTo(cx - r * 0.3f, headCy + r * 1.3f, cx, headCy + r * 1.38f)
                quadraticTo(cx + r * 0.3f, headCy + r * 1.3f, cx + r * 0.72f, headCy + r * 0.78f)
                lineTo(cx + r * 0.88f, headCy + r * 0.08f)
            }
            drawPath(jaw, color = guideBlue, style = Stroke(2.4f))
        }

        SketchGuide.MANGA_EYES -> {
            val topY = cy - h * 0.14f
            val bottomY = cy + h * 0.14f
            drawLine(guideBlue, Offset(w * 0.08f, topY), Offset(w * 0.92f, topY), 2.5f)
            drawLine(guideBlue, Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), 1.8f, pathEffect = dashed)
            drawLine(guideBlue, Offset(w * 0.08f, bottomY), Offset(w * 0.92f, bottomY), 2.5f)
            // 3 equal eye-width divisions
            val leftEyeX = w * 0.25f
            val rightEyeX = w * 0.75f
            val r = minOf(w * 0.12f, h * 0.11f)
            drawCircle(guideBlue, radius = r, center = Offset(leftEyeX, cy), style = Stroke(2.4f))
            drawCircle(guideBlue, radius = r, center = Offset(rightEyeX, cy), style = Stroke(2.4f))
            drawCircle(guideRed, radius = r * 0.55f, center = Offset(leftEyeX, cy), style = Stroke(2f, pathEffect = dashed))
            drawCircle(guideRed, radius = r * 0.55f, center = Offset(rightEyeX, cy), style = Stroke(2f, pathEffect = dashed))
            // Center nose bridge line
            drawLine(guideRed, Offset(cx, topY - h * 0.08f), Offset(cx, bottomY + h * 0.08f), 2f, pathEffect = dashed)
            // Eyelid curves
            val upperL = Path().apply {
                moveTo(leftEyeX - r * 1.15f, cy - r * 0.1f)
                quadraticTo(leftEyeX, topY - r * 0.25f, leftEyeX + r * 1.0f, cy + r * 0.1f)
            }
            val upperR = Path().apply {
                moveTo(rightEyeX + r * 1.15f, cy - r * 0.1f)
                quadraticTo(rightEyeX, topY - r * 0.25f, rightEyeX - r * 1.0f, cy + r * 0.1f)
            }
            drawPath(upperL, color = guideBlue, style = Stroke(3f))
            drawPath(upperR, color = guideBlue, style = Stroke(3f))
        }

        SketchGuide.BODY_7_HEADS -> {
            val top = h * 0.08f
            val bottom = h * 0.92f
            val headUnit = (bottom - top) / 7f
            // 7 horizontal proportion lines
            for (i in 0..7) {
                val y = top + i * headUnit
                drawLine(
                    color = if (i == 0 || i == 3 || i == 7) guideRed else subtleGrid,
                    start = Offset(w * 0.12f, y),
                    end = Offset(w * 0.88f, y),
                    strokeWidth = if (i == 0 || i == 3 || i == 7) 2.2f else 1.4f,
                    pathEffect = if (i % 2 == 1) dashed else null,
                )
            }
            // Center balance line
            drawLine(guideRed, Offset(cx, top), Offset(cx, bottom), 2f, pathEffect = dashed)
            // Head oval
            drawOval(
                color = guideBlue,
                topLeft = Offset(cx - headUnit * 0.36f, top),
                size = Size(headUnit * 0.72f, headUnit),
                style = Stroke(2.4f),
            )
            // Ribcage box (head 1.3 -> 2.7)
            drawRect(
                color = guideBlue,
                topLeft = Offset(cx - headUnit * 0.72f, top + headUnit * 1.35f),
                size = Size(headUnit * 1.44f, headUnit * 1.25f),
                style = Stroke(2.4f),
            )
            // Pelvis box (head 2.85 -> 3.65)
            drawRect(
                color = guideBlue,
                topLeft = Offset(cx - headUnit * 0.62f, top + headUnit * 2.85f),
                size = Size(headUnit * 1.24f, headUnit * 0.75f),
                style = Stroke(2.4f),
            )
            // Knee marks at head 5.2
            val kneeY = top + headUnit * 5.2f
            drawCircle(guideRed, radius = 6f, center = Offset(cx - headUnit * 0.36f, kneeY), style = Stroke(2f))
            drawCircle(guideRed, radius = 6f, center = Offset(cx + headUnit * 0.36f, kneeY), style = Stroke(2f))
        }

        SketchGuide.PERSPECTIVE_1PT -> {
            val vp = Offset(cx, h * 0.44f)
            // Horizon line
            drawLine(guideRed, Offset(0f, vp.y), Offset(w, vp.y), 2.8f)
            drawCircle(guideRed, radius = 8f, center = vp)
            // Radial rays
            val rayCount = 16
            for (i in 0 until rayCount) {
                val angle = (i.toFloat() / rayCount) * Math.PI * 2.0
                val endX = vp.x + (Math.cos(angle) * maxOf(w, h) * 1.2).toFloat()
                val endY = vp.y + (Math.sin(angle) * maxOf(w, h) * 1.2).toFloat()
                drawLine(guideBlue, vp, Offset(endX, endY), 1.5f)
            }
        }

        SketchGuide.PERSPECTIVE_2PT -> {
            val horizonY = h * 0.46f
            val vpL = Offset(w * 0.04f, horizonY)
            val vpR = Offset(w * 0.96f, horizonY)
            drawLine(guideRed, Offset(0f, horizonY), Offset(w, horizonY), 2.8f)
            drawCircle(guideRed, radius = 7f, center = vpL)
            drawCircle(guideRed, radius = 7f, center = vpR)
            val verticalTargets = listOf(0.10f, 0.25f, 0.40f, 0.58f, 0.74f, 0.90f)
            verticalTargets.forEach { yf ->
                val target = Offset(cx, h * yf)
                drawLine(guideBlue, vpL, target, 1.5f)
                drawLine(guideBlue, vpR, target, 1.5f)
            }
            drawLine(subtleGrid, Offset(cx, innerPadY), Offset(cx, h - innerPadY), 1.8f, pathEffect = dashed)
        }

        SketchGuide.MANGA_PANELS -> {
            val gutter = w * 0.028f
            val lx = innerPadX
            val rx = w - innerPadX
            val ty = innerPadY
            val by = h - innerPadY
            val usableW = rx - lx
            val usableH = by - ty

            // Panel 1 (Top wide establishing shot)
            drawRect(guideBlue, Offset(lx, ty), Size(usableW, usableH * 0.28f), style = Stroke(3f))
            // Panel 2 & 3 (Middle split angled)
            val midTop = ty + usableH * 0.28f + gutter
            val midH = usableH * 0.30f
            drawRect(guideBlue, Offset(lx, midTop), Size(usableW * 0.47f, midH), style = Stroke(3f))
            drawRect(guideBlue, Offset(lx + usableW * 0.47f + gutter, midTop), Size(usableW * 0.53f - gutter, midH), style = Stroke(3f))
            // Panel 4 (Bottom dramatic climax panel)
            val botTop = midTop + midH + gutter
            drawRect(guideBlue, Offset(lx, botTop), Size(usableW, by - botTop), style = Stroke(3f))
            // Japanese RTL reading flow guide arrow (top-right -> left -> down)
            val flow = Path().apply {
                moveTo(rx - 26f, ty + 24f)
                lineTo(lx + 34f, ty + 24f)
                lineTo(rx - 26f, midTop + 26f)
                lineTo(lx + 34f, midTop + 26f)
                lineTo(cx, botTop + 42f)
            }
            drawPath(flow, color = guideRed, style = Stroke(2.2f, pathEffect = dashed))
        }

        SketchGuide.SPEED_LINES -> {
            // Authentic Japanese Shuchu-sen radial impact lines leaving clean center focal circle
            val innerR = minOf(w, h) * 0.24f
            val outerR = maxOf(w, h) * 0.85f
            val count = 48
            for (i in 0 until count) {
                val angle = (i.toFloat() / count) * Math.PI * 2.0
                val jitter = if (i % 3 == 0) 0.90f else if (i % 2 == 0) 1.06f else 1.0f
                val startX = cx + (Math.cos(angle) * innerR * jitter).toFloat()
                val startY = cy + (Math.sin(angle) * innerR * jitter).toFloat()
                val endX = cx + (Math.cos(angle) * outerR).toFloat()
                val endY = cy + (Math.sin(angle) * outerR).toFloat()
                drawLine(
                    color = if (i % 4 == 0) guideRed else guideBlue,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = if (i % 3 == 0) 3.2f else 1.6f,
                )
            }
            drawCircle(guideRed, radius = innerR, center = Offset(cx, cy), style = Stroke(2f, pathEffect = dashed))
        }
    }
}
