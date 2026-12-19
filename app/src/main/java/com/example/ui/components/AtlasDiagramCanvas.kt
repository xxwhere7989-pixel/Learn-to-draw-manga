package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AtlasCategory
import com.example.model.AtlasPlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val AtlasPaper = Color(0xFFFCF9F2)
internal val AtlasGrid = Color(0xFFE7DFCF)
internal val AtlasBlue = Color(0xFF2B7AC9)
internal val AtlasRed = Color(0xFFE03E2D)
internal val AtlasInk = Color(0xFF141418)
internal val AtlasShade = Color(0xFF26262E)
internal val AtlasTone = Color(0x38141418)

/**
 * Renders any of the 5,140 parameterized AtlasPlates natively on Canvas.
 * stage: 0 = Blue Construction, 1 = Red Proportions/Axes, 2 = G-Pen Ink, 3 = Final + Shading/FX
 * drawProgress: 0f..1f optional progressive reveal with glowing drafting pen sweep
 */
@Composable
fun AtlasDiagramCanvas(
    plate: AtlasPlate,
    stage: Int = 3,
    isThumbnail: Boolean = false,
    drawProgress: Float = 1f,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(AtlasPaper)
    ) {
        drawDraftingGrid(isThumbnail)
        when (plate.category) {
            AtlasCategory.EYES -> drawEyeAtlasPlate(plate, stage)
            AtlasCategory.HEADS -> drawHeadAtlasPlate(plate, stage)
            AtlasCategory.HANDS -> drawHandAtlasPlate(plate, stage)
            AtlasCategory.POSES -> drawPoseAtlasPlate(plate, stage)
            AtlasCategory.HAIR -> drawHairAtlasPlate(plate, stage)
            AtlasCategory.CLOTHING -> drawClothingAtlasPlate(plate, stage)
            AtlasCategory.PERSPECTIVE -> drawPerspectiveAtlasPlate(plate, stage)
            AtlasCategory.LIGHTING -> drawLightingAtlasPlate(plate, stage)
            AtlasCategory.FX_ACTION -> drawFxActionAtlasPlate(plate, stage)
            AtlasCategory.PANELS -> drawPanelAtlasPlate(plate, stage)
        }
        // Optional animated drafting sweep curtain & glowing vermilion pen nib
        if (drawProgress < 0.999f) {
            val revealY = size.height * drawProgress.coerceIn(0f, 1f)
            drawRect(
                color = AtlasPaper.copy(alpha = 0.88f),
                topLeft = Offset(0f, revealY),
                size = Size(size.width, size.height - revealY),
            )
            drawLine(
                color = AtlasRed,
                start = Offset(0f, revealY),
                end = Offset(size.width, revealY),
                strokeWidth = 3f,
            )
            val nibX = size.width * (0.15f + 0.70f * ((sin(drawProgress * PI * 6.0).toFloat() + 1f) * 0.5f))
            drawCircle(AtlasRed.copy(alpha = 0.28f), 18f, Offset(nibX, revealY))
            drawCircle(AtlasRed, 7f, Offset(nibX, revealY))
        }
    }
}

private fun DrawScope.drawDraftingGrid(isThumbnail: Boolean) {
    val step = if (isThumbnail) size.minDimension / 6f else size.minDimension / 12f
    if (step <= 4f) return
    var x = step
    while (x < size.width) {
        drawLine(AtlasGrid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(AtlasGrid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

private fun DrawScope.drawEyeAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val r = minOf(w, h) * 0.30f

    // paramA: 12 shapes -> tilt, openness, corner sharpness
    val tilt = when (plate.paramA) {
        0, 3, 6, 11 -> -0.18f
        4, 7 -> 0.16f
        10 -> 0.05f
        else -> 0f
    }
    val openness = when (plate.paramA) {
        1, 5, 7 -> 1.18f
        2, 10 -> 0.62f
        8 -> 0.16f
        9 -> 1.25f
        else -> 0.90f
    }
    val browDrop = when (plate.paramA) {
        6, 11, 0 -> 0.18f
        7, 4 -> -0.14f
        9 -> -0.28f
        else -> 0f
    }
    // paramB: 5 angles -> foreshortening & horizontal iris shift
    val xScale = when (plate.paramB) {
        0 -> 1f
        1 -> 0.86f
        2 -> 0.86f
        3 -> 0.52f
        else -> 0.95f
    }
    val lookOffset = when (plate.paramB) {
        1 -> r * 0.22f
        2 -> -r * 0.22f
        3 -> r * 0.32f
        else -> 0f
    }
    val yPitch = if (plate.paramB == 4) r * 0.18f else 0f

    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    if (stage >= 0) {
        drawCircle(
            color = AtlasBlue.copy(alpha = 0.55f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 2.2f, pathEffect = dash),
        )
        drawLine(AtlasBlue.copy(alpha = 0.45f), Offset(cx - r * 1.4f, cy), Offset(cx + r * 1.4f, cy), 1.8f)
        drawLine(AtlasBlue.copy(alpha = 0.45f), Offset(cx, cy - r * 1.2f), Offset(cx, cy + r * 1.2f), 1.8f)
    }

    val leftX = cx - r * 1.05f * xScale
    val rightX = cx + r * 1.05f * xScale
    val topY = cy - r * 0.62f * openness + yPitch
    val botY = cy + r * 0.46f * openness + yPitch * 0.5f

    if (stage >= 1) {
        drawLine(AtlasRed.copy(alpha = 0.6f), Offset(leftX, cy + tilt * r), Offset(rightX, cy - tilt * r), 2f)
        drawCircle(
            color = AtlasRed.copy(alpha = 0.4f),
            radius = r * 0.48f,
            center = Offset(cx + lookOffset, cy + yPitch * 0.3f),
            style = Stroke(width = 2f),
        )
    }

    if (stage >= 2) {
        // Upper eyelid thick G-Pen curve
        val upperPath = Path().apply {
            moveTo(leftX, cy + tilt * r)
            cubicTo(
                leftX + (rightX - leftX) * 0.25f, topY - r * 0.15f,
                leftX + (rightX - leftX) * 0.72f, topY - r * 0.08f,
                rightX, cy - tilt * r,
            )
        }
        drawPath(
            upperPath,
            color = AtlasInk,
            style = Stroke(width = minOf(w, h) * 0.048f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        // Eyelash flick
        if (plate.paramA in listOf(1, 3, 5, 7, 8)) {
            drawLine(
                AtlasInk,
                Offset(rightX - 4f, cy - tilt * r),
                Offset(rightX + r * 0.28f, cy - tilt * r - r * 0.22f),
                strokeWidth = minOf(w, h) * 0.025f,
                cap = StrokeCap.Round,
            )
        }
        // Lower lid
        val lowerPath = Path().apply {
            moveTo(leftX + r * 0.18f * xScale, botY - r * 0.06f)
            quadraticTo(cx, botY + r * 0.14f, rightX - r * 0.16f * xScale, botY - r * 0.08f)
        }
        drawPath(lowerPath, AtlasInk, style = Stroke(width = minOf(w, h) * 0.018f, cap = StrokeCap.Round))

        // Crease & Eyebrow
        val creasePath = Path().apply {
            moveTo(leftX + r * 0.12f, topY - r * 0.24f)
            quadraticTo(cx, topY - r * 0.36f, rightX - r * 0.12f, topY - r * 0.22f)
        }
        drawPath(creasePath, AtlasInk.copy(alpha = 0.65f), style = Stroke(width = 2.2f))

        val browPath = Path().apply {
            moveTo(leftX - r * 0.12f, topY - r * 0.56f + browDrop * r)
            quadraticTo(cx, topY - r * 0.80f, rightX + r * 0.16f, topY - r * 0.50f - browDrop * r)
        }
        drawPath(browPath, AtlasInk, style = Stroke(width = minOf(w, h) * 0.03f, cap = StrokeCap.Round))

        // Iris if not winking
        if (plate.paramA != 8) {
            val irisCx = cx + lookOffset
            val irisCy = cy + r * 0.02f + yPitch * 0.3f
            val irisRx = r * (if (plate.paramA == 9) 0.30f else 0.44f) * xScale.coerceAtLeast(0.6f)
            val irisRy = r * (if (plate.paramA == 9) 0.34f else 0.48f) * openness.coerceAtLeast(0.55f)
            drawOval(
                color = if (stage >= 3) Color(0xFF1F2937) else AtlasInk,
                topLeft = Offset(irisCx - irisRx, irisCy - irisRy),
                size = Size(irisRx * 2f, irisRy * 2f),
                style = if (stage >= 3 && plate.paramC == 2) Stroke(width = 3.5f) else Stroke(width = 4.2f),
            )
            if (stage >= 3) {
                // Iris fill style based on paramC
                val shadeAlpha = if (plate.paramC == 2) 0.88f else 0.62f
                drawArc(
                    color = AtlasInk.copy(alpha = shadeAlpha),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(irisCx - irisRx, irisCy - irisRy),
                    size = Size(irisRx * 2f, irisRy * 2f),
                )
                // Pupil
                drawOval(
                    color = AtlasInk,
                    topLeft = Offset(irisCx - irisRx * 0.36f, irisCy - irisRy * 0.34f),
                    size = Size(irisRx * 0.72f, irisRy * 0.68f),
                )
                // Highlights by paramC
                if (plate.paramC == 0) {
                    drawCircle(Color.White, irisRx * 0.28f, Offset(irisCx - irisRx * 0.34f, irisCy - irisRy * 0.30f))
                    drawCircle(Color.White, irisRx * 0.14f, Offset(irisCx + irisRx * 0.32f, irisCy + irisRy * 0.30f))
                } else if (plate.paramC == 1) {
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(irisCx - irisRx * 0.56f, irisCy - irisRy * 0.56f),
                        size = Size(irisRx * 1.12f, irisRy * 1.12f),
                        style = Stroke(width = 2.6f),
                    )
                    drawCircle(Color.White, irisRx * 0.22f, Offset(irisCx - irisRx * 0.25f, irisCy - irisRy * 0.32f))
                } else {
                    drawCircle(Color.White, irisRx * 0.30f, Offset(irisCx + irisRx * 0.26f, irisCy - irisRy * 0.24f))
                }
                // Tears if crying
                if (plate.paramA == 7) {
                    drawCircle(AtlasBlue.copy(alpha = 0.55f), r * 0.12f, Offset(leftX + r * 0.25f, botY + r * 0.08f))
                    drawCircle(AtlasBlue.copy(alpha = 0.4f), r * 0.09f, Offset(rightX - r * 0.22f, botY + r * 0.14f))
                }
            }
        }
    }
}

private fun DrawScope.drawHeadAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val r = minOf(w, h) * 0.29f

    val yawNorm = (plate.paramB - 2) * 0.35f // -0.7 .. +0.7
    val pitchNorm = (plate.paramC - 1) * 0.26f // -0.26 (Aori) .. +0.52 (Fukan)
    val jawSharp = when (plate.paramA) {
        1, 5, 6 -> 1.18f
        3, 7 -> 0.72f
        4 -> 0.96f
        else -> 1.0f
    }
    val jawWidth = when (plate.paramA) {
        4, 2 -> 0.76f
        3, 7 -> 0.88f
        else -> 0.58f
    }

    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    // Loomis cranium sphere
    drawCircle(
        color = AtlasBlue.copy(alpha = if (stage == 0) 0.85f else 0.45f),
        radius = r,
        center = Offset(cx, cy),
        style = Stroke(width = 2.6f, pathEffect = if (stage >= 2) dash else null),
    )

    // Side plane oval (Loomis cut)
    val sideOffsetX = -yawNorm * r * 0.62f
    drawOval(
        color = AtlasBlue.copy(alpha = 0.48f),
        topLeft = Offset(cx + sideOffsetX - r * 0.46f, cy - r * 0.65f),
        size = Size(r * 0.92f, r * 1.30f),
        style = Stroke(width = 2f),
    )

    val noseX = cx + yawNorm * r * 0.78f
    val browY = cy + pitchNorm * r * 0.52f
    val chinY = cy + r * (1.28f * jawSharp + pitchNorm * 0.42f)

    if (stage >= 1) {
        // Vertical curved face centerline
        val centerPath = Path().apply {
            moveTo(cx + yawNorm * r * 0.22f, cy - r)
            quadraticTo(noseX, browY + r * 0.22f, cx + yawNorm * r * 0.66f, chinY)
        }
        drawPath(centerPath, AtlasRed.copy(alpha = 0.75f), style = Stroke(width = 2.4f))
        // Brow horizontal arc
        val browArc = Path().apply {
            moveTo(cx - r * 0.95f, browY - pitchNorm * r * 0.22f)
            quadraticTo(noseX, browY + pitchNorm * r * 0.18f, cx + r * 0.95f, browY - pitchNorm * r * 0.22f)
        }
        drawPath(browArc, AtlasRed.copy(alpha = 0.75f), style = Stroke(width = 2.2f))
        // Eye & nose ticks
        val eyeLineY = browY + r * 0.24f
        drawLine(AtlasRed.copy(alpha = 0.45f), Offset(cx - r * 0.8f, eyeLineY), Offset(cx + r * 0.8f, eyeLineY), 1.6f)
    }

    if (stage >= 2) {
        val leftJawX = cx - r * 0.88f
        val rightJawX = cx + r * 0.88f
        val chinX = cx + yawNorm * r * 0.62f
        val headOutline = Path().apply {
            moveTo(leftJawX, cy - r * 0.18f)
            cubicTo(leftJawX, cy - r * 1.15f, rightJawX, cy - r * 1.15f, rightJawX, cy - r * 0.18f)
            lineTo(cx + r * jawWidth, cy + r * 0.72f)
            lineTo(chinX, chinY)
            lineTo(cx - r * jawWidth, cy + r * 0.72f)
            close()
        }
        drawPath(headOutline, AtlasInk, style = Stroke(width = 3.8f, join = StrokeJoin.Round, cap = StrokeCap.Round))

        // Ear opposite yaw
        val earSide = if (yawNorm >= 0f) -1f else 1f
        val earX = cx + earSide * r * 0.90f
        val earY = browY + r * 0.16f - pitchNorm * r * 0.28f
        drawOval(
            color = AtlasInk,
            topLeft = Offset(earX - r * 0.14f, earY - r * 0.22f),
            size = Size(r * 0.28f, r * 0.44f),
            style = Stroke(width = 3f),
        )

        // Eyes, nose, mouth
        val eyeY = browY + r * 0.24f
        val eyeSpacing = r * 0.36f
        val leftEyeX = noseX - eyeSpacing * (1f + yawNorm * 0.25f)
        val rightEyeX = noseX + eyeSpacing * (1f - yawNorm * 0.25f)
        drawLine(AtlasInk, Offset(leftEyeX - r * 0.14f, eyeY), Offset(leftEyeX + r * 0.14f, eyeY), 4.2f, cap = StrokeCap.Round)
        drawLine(AtlasInk, Offset(rightEyeX - r * 0.14f, eyeY), Offset(rightEyeX + r * 0.14f, eyeY), 4.2f, cap = StrokeCap.Round)
        // Nose wedge
        val noseTipY = eyeY + r * 0.38f
        drawLine(AtlasInk, Offset(noseX, eyeY + r * 0.12f), Offset(noseX + yawNorm * r * 0.12f, noseTipY), 2.8f, cap = StrokeCap.Round)
        // Mouth
        drawLine(
            AtlasInk,
            Offset(chinX - r * 0.18f, chinY - r * 0.30f),
            Offset(chinX + r * 0.18f, chinY - r * 0.30f),
            2.6f,
            cap = StrokeCap.Round,
        )

        if (stage >= 3) {
            // Jaw shadow + hair fringe hint
            val shadowPath = Path().apply {
                moveTo(cx - r * jawWidth * 0.4f, chinY - r * 0.04f)
                lineTo(chinX, chinY)
                lineTo(cx + r * jawWidth * 0.7f, cy + r * 0.72f)
                lineTo(cx + r * 0.32f, cy + r * 0.85f)
                close()
            }
            drawPath(shadowPath, AtlasTone)
            // Neck cylinders
            drawLine(AtlasInk, Offset(cx - r * 0.28f, chinY - r * 0.14f), Offset(cx - r * 0.34f, h * 0.94f), 3.4f)
            drawLine(AtlasInk, Offset(cx + r * 0.28f, chinY - r * 0.14f), Offset(cx + r * 0.34f, h * 0.94f), 3.4f)
        }
    }
}

private fun DrawScope.drawHandAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val palmY = h * 0.62f
    val palmW = minOf(w, h) * 0.34f
    val palmH = minOf(w, h) * 0.32f

    // paramB rotates/mirrors hand slightly
    val mirror = if (plate.paramB == 2) -1f else 1f
    val viewAngle = (plate.paramB - 1.5f) * 8f

    // Finger curl profiles per pose (0 = extended, 1 = curled)
    val curls: List<Float> = when (plate.paramA) {
        0 -> listOf(0.05f, 0.02f, 0.02f, 0.05f) // Open
        1 -> listOf(0.88f, 0.90f, 0.90f, 0.88f) // Fist
        2 -> listOf(0.05f, 0.88f, 0.90f, 0.88f) // Pointing
        3 -> listOf(0.04f, 0.05f, 0.88f, 0.88f) // Peace V
        4 -> listOf(0.28f, 0.42f, 0.62f, 0.72f) // Holding pen
        5 -> listOf(0.75f, 0.78f, 0.78f, 0.75f) // Sword grip
        6 -> listOf(0.18f, 0.10f, 0.12f, 0.24f) // Reaching
        7 -> listOf(0.32f, 0.40f, 0.48f, 0.56f) // Relaxed
        8 -> listOf(0.85f, 0.85f, 0.85f, 0.85f) // Thumbs up
        else -> listOf(0.42f, 0.22f, 0.35f, 0.45f) // Delicate pinch
    }
    val thumbUp = plate.paramA == 8

    rotate(degrees = viewAngle, pivot = Offset(cx, palmY)) {
        // Palm block (blue construction)
        drawRoundRect(
            color = AtlasBlue.copy(alpha = 0.72f),
            topLeft = Offset(cx - palmW / 2f, palmY - palmH / 2f),
            size = Size(palmW, palmH),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 2.6f),
        )
        if (stage >= 2) {
            drawRoundRect(
                color = AtlasInk,
                topLeft = Offset(cx - palmW / 2f, palmY - palmH / 2f),
                size = Size(palmW, palmH),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 3.8f),
            )
        }

        // 4 fingers
        val lengths = listOf(0.86f, 1.0f, 0.90f, 0.70f)
        val spreads = listOf(-0.38f, -0.13f, 0.13f, 0.38f)
        for (i in 0..3) {
            val baseX = cx + spreads[i] * palmW * mirror
            val baseY = palmY - palmH / 2f
            val fLen = palmH * 1.18f * lengths[i] * (1f - curls[i] * 0.62f)
            val splay = if (plate.paramA == 3 && i <= 1) (if (i == 0) -0.22f else 0.18f) else spreads[i] * 0.18f
            val midX = baseX + splay * palmW * mirror * 0.55f
            val midY = baseY - fLen * 0.52f
            val tipX = baseX + splay * palmW * mirror
            val tipY = baseY - fLen

            if (stage >= 1) {
                drawCircle(AtlasRed, 5.5f, Offset(baseX, baseY))
                drawCircle(AtlasRed, 4.5f, Offset(midX, midY))
                drawCircle(AtlasRed, 4f, Offset(tipX, tipY))
            }
            val color = if (stage >= 2) AtlasInk else AtlasBlue
            val stroke = if (stage >= 2) palmW * 0.17f else palmW * 0.11f
            drawLine(color, Offset(baseX, baseY), Offset(midX, midY), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(midX, midY), Offset(tipX, tipY), strokeWidth = stroke * 0.86f, cap = StrokeCap.Round)
            if (stage >= 3) {
                // Inner finger highlight core
                drawLine(AtlasPaper, Offset(baseX, baseY), Offset(midX, midY), strokeWidth = stroke * 0.58f, cap = StrokeCap.Round)
                drawLine(AtlasPaper, Offset(midX, midY), Offset(tipX, tipY), strokeWidth = stroke * 0.48f, cap = StrokeCap.Round)
            }
        }

        // Thumb
        val thumbBase = Offset(cx + palmW * 0.48f * mirror, palmY + palmH * 0.16f)
        val thumbTip = if (thumbUp) {
            Offset(cx + palmW * 0.62f * mirror, palmY - palmH * 0.85f)
        } else {
            Offset(cx + palmW * 0.92f * mirror, palmY - palmH * 0.28f)
        }
        drawLine(
            color = if (stage >= 2) AtlasInk else AtlasBlue,
            start = thumbBase,
            end = thumbTip,
            strokeWidth = if (stage >= 2) palmW * 0.20f else palmW * 0.12f,
            cap = StrokeCap.Round,
        )
        if (stage >= 3) {
            drawLine(AtlasPaper, thumbBase, thumbTip, strokeWidth = palmW * 0.11f, cap = StrokeCap.Round)
        }
        if (stage >= 1) {
            drawCircle(AtlasRed, 5.5f, thumbBase)
        }
        // Wrist
        drawLine(AtlasInk.copy(alpha = 0.7f), Offset(cx - palmW * 0.34f, palmY + palmH / 2f), Offset(cx - palmW * 0.38f, h * 0.92f), 3f)
        drawLine(AtlasInk.copy(alpha = 0.7f), Offset(cx + palmW * 0.34f, palmY + palmH / 2f), Offset(cx + palmW * 0.38f, h * 0.92f), 3f)
    }
}

private fun DrawScope.drawPoseAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val shoulderW = minOf(w, h) * (if (plate.paramC == 0) 0.16f else 0.12f)
    val tiltDeg = (plate.paramB - 2) * 7f

    val headY = h * 0.18f
    val lean = when (plate.paramA) {
        2, 4, 5 -> 0.16f
        3 -> -0.14f
        6, 11 -> 0.08f
        else -> 0.0f
    }
    val headCenter = Offset(cx + w * lean, headY)
    val torsoTop = Offset(cx + w * lean * 0.7f, h * 0.28f)
    val pelvis = Offset(cx - w * lean * 0.25f, h * 0.54f)

    // Dynamic leg/arm endpoints per pose
    val (lFoot, rFoot, lHand, rHand) = when (plate.paramA) {
        2 -> listOf(Offset(cx - w * 0.18f, h * 0.88f), Offset(cx + w * 0.22f, h * 0.85f), Offset(cx - w * 0.08f, h * 0.36f), Offset(cx + w * 0.34f, h * 0.28f))
        3 -> listOf(Offset(cx - w * 0.06f, h * 0.90f), Offset(cx + w * 0.34f, h * 0.34f), Offset(cx - w * 0.24f, h * 0.34f), Offset(cx + w * 0.16f, h * 0.44f))
        4 -> listOf(Offset(cx - w * 0.26f, h * 0.84f), Offset(cx + w * 0.24f, h * 0.76f), Offset(cx - w * 0.26f, h * 0.46f), Offset(cx + w * 0.28f, h * 0.32f))
        5 -> listOf(Offset(cx - w * 0.20f, h * 0.88f), Offset(cx + w * 0.20f, h * 0.88f), Offset(cx - w * 0.12f, h * 0.34f), Offset(cx + w * 0.36f, h * 0.18f))
        6 -> listOf(Offset(cx - w * 0.16f, h * 0.70f), Offset(cx + w * 0.18f, h * 0.62f), Offset(cx - w * 0.28f, h * 0.22f), Offset(cx + w * 0.30f, h * 0.20f))
        7 -> listOf(Offset(cx - w * 0.14f, h * 0.82f), Offset(cx + w * 0.18f, h * 0.76f), Offset(cx - w * 0.18f, h * 0.50f), Offset(cx + w * 0.20f, h * 0.50f))
        10 -> listOf(Offset(cx - w * 0.24f, h * 0.86f), Offset(cx + w * 0.20f, h * 0.86f), Offset(cx - w * 0.20f, h * 0.64f), Offset(cx + w * 0.24f, h * 0.48f))
        else -> listOf(Offset(cx - w * 0.12f, h * 0.88f), Offset(cx + w * 0.14f, h * 0.88f), Offset(cx - w * 0.24f, h * 0.56f), Offset(cx + w * 0.24f, h * 0.52f))
    }

    rotate(degrees = tiltDeg, pivot = Offset(cx, h * 0.5f)) {
        // Line of Action (Red dynamic arc)
        val loa = Path().apply {
            moveTo(headCenter.x, headCenter.y - 10f)
            quadraticTo(torsoTop.x + w * 0.08f, pelvis.y * 0.85f, (lFoot.x + rFoot.x) * 0.5f, h * 0.90f)
        }
        drawPath(loa, AtlasRed.copy(alpha = 0.78f), style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))))

        // Ribcage & Pelvis boxes (Blue construction)
        drawRoundRect(
            color = AtlasBlue.copy(alpha = 0.65f),
            topLeft = Offset(torsoTop.x - shoulderW, torsoTop.y),
            size = Size(shoulderW * 2f, h * 0.16f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2.6f),
        )
        drawRoundRect(
            color = AtlasBlue.copy(alpha = 0.65f),
            topLeft = Offset(pelvis.x - shoulderW * 0.82f, pelvis.y - h * 0.05f),
            size = Size(shoulderW * 1.64f, h * 0.10f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 2.6f),
        )

        val lShoulder = Offset(torsoTop.x - shoulderW, torsoTop.y + 8f)
        val rShoulder = Offset(torsoTop.x + shoulderW, torsoTop.y + 8f)
        val lHip = Offset(pelvis.x - shoulderW * 0.52f, pelvis.y + h * 0.04f)
        val rHip = Offset(pelvis.x + shoulderW * 0.52f, pelvis.y + h * 0.04f)

        val strokeColor = if (stage >= 2) AtlasInk else AtlasBlue
        val limbW = if (stage >= 2) (if (plate.paramC == 0) 8f else 6f) else 3.2f
        drawCircle(strokeColor, minOf(w, h) * 0.085f, headCenter, style = Stroke(width = if (stage >= 2) 4f else 2.5f))
        drawLine(strokeColor, lShoulder, lHand, strokeWidth = limbW, cap = StrokeCap.Round)
        drawLine(strokeColor, rShoulder, rHand, strokeWidth = limbW, cap = StrokeCap.Round)
        drawLine(strokeColor, lHip, lFoot, strokeWidth = limbW * 1.1f, cap = StrokeCap.Round)
        drawLine(strokeColor, rHip, rFoot, strokeWidth = limbW * 1.1f, cap = StrokeCap.Round)

        if (stage >= 1) {
            listOf(lShoulder, rShoulder, lHip, rHip, lHand, rHand, lFoot, rFoot).forEach { pt ->
                drawCircle(AtlasRed, 5f, pt)
            }
        }
        if (stage >= 3 && plate.paramA == 5) {
            // Sword arc slash
            drawLine(AtlasInk, rHand, Offset(rHand.x + w * 0.18f, rHand.y - h * 0.16f), 4f, cap = StrokeCap.Round)
            drawArc(
                color = AtlasRed.copy(alpha = 0.45f),
                startAngle = -140f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.35f, h * 0.06f),
                size = Size(w * 0.78f, h * 0.52f),
                style = Stroke(width = 6f, cap = StrokeCap.Round),
            )
        }
    }
}
