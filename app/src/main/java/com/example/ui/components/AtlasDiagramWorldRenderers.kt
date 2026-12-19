package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.model.AtlasPlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawHairAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.44f
    val r = minOf(w, h) * 0.25f

    val windShift = when (plate.paramB) {
        1 -> -w * 0.14f
        2 -> w * 0.20f
        3 -> w * 0.05f
        else -> 0f
    }
    val liftY = if (plate.paramB == 3) -h * 0.12f else 0f
    val strands = when (plate.paramA) {
        0 -> 9 // Spiky shonen
        1, 5 -> 7 // Long / wavy
        2 -> 6 // Bob
        else -> 8
    }
    val length = when (plate.paramA) {
        0, 6, 7, 9 -> r * 1.15f
        1, 3, 4, 5, 8 -> r * 2.15f
        else -> r * 1.48f
    }

    // Blue cranium guide
    drawCircle(AtlasBlue.copy(alpha = 0.5f), r, Offset(cx, cy), style = Stroke(width = 2.4f))
    // Crown whorl (Tsumuji)
    val crown = Offset(cx, cy - r * 0.72f)
    if (stage >= 1) {
        drawCircle(AtlasRed, 6f, crown)
        drawCircle(AtlasRed.copy(alpha = 0.4f), 14f, crown, style = Stroke(width = 2f))
    }

    val color = if (stage >= 2) AtlasInk else AtlasBlue
    for (i in 0 until strands) {
        val t = (i.toFloat() / (strands - 1).coerceAtLeast(1)) - 0.5f
        val endX = cx + t * r * 2.6f + windShift
        val endY = cy + length * (0.72f + (i % 2) * 0.22f) + liftY - (if (plate.paramA == 0) r * 0.45f else 0f)
        val ctrlX = cx + t * r * 2.0f + windShift * 0.35f + (if (plate.paramA == 5) sin(i * 1.5f) * 20f else 0f)
        val ctrlY = cy + r * 0.2f

        val lockPath = Path().apply {
            moveTo(crown.x, crown.y)
            quadraticTo(ctrlX - 10f, ctrlY, endX, endY)
            quadraticTo(ctrlX + 12f, ctrlY, crown.x, crown.y)
        }
        if (stage >= 3) {
            drawPath(lockPath, AtlasInk.copy(alpha = 0.14f))
        }
        drawPath(lockPath, color, style = Stroke(width = if (stage >= 2) 3f else 2f, join = StrokeJoin.Round))
    }

    // Halo highlight ring for finished stage
    if (stage >= 3) {
        val halo = Path().apply {
            moveTo(cx - r * 0.85f, cy - r * 0.38f)
            quadraticTo(cx, cy - r * 0.56f, cx + r * 0.85f, cy - r * 0.38f)
        }
        drawPath(halo, AtlasPaper, style = Stroke(width = 7f, cap = StrokeCap.Round))
    }
    // Ponytail / Twin tails accents
    if (plate.paramA == 3) {
        drawLine(color, Offset(cx - r * 0.9f, cy - r * 0.3f), Offset(cx - r * 1.5f + windShift, cy + r * 1.4f), 4f)
        drawLine(color, Offset(cx + r * 0.9f, cy - r * 0.3f), Offset(cx + r * 1.5f + windShift, cy + r * 1.4f), 4f)
    } else if (plate.paramA == 4) {
        drawLine(color, Offset(cx + r * 0.6f, cy - r * 0.6f), Offset(cx + r * 1.6f + windShift, cy + r * 1.1f), 4.5f)
    }
}

internal fun DrawScope.drawPerspectiveAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val horizonY = h * (0.26f + plate.paramB * 0.12f)
    val shiftX = when (plate.paramC) {
        1 -> w * 0.14f
        2 -> -w * 0.14f
        else -> 0f
    }
    val vpCount = when (plate.paramA) {
        0, 1 -> 1
        2, 3 -> 2
        else -> 3
    }

    // Horizon line
    drawLine(AtlasRed.copy(alpha = 0.82f), Offset(0f, horizonY), Offset(w, horizonY), 2.5f)

    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    if (vpCount == 1) {
        val vp = Offset(w * 0.5f + shiftX, horizonY)
        val rays = if (plate.paramC == 3) 12 else 8
        for (i in 0 until rays) {
            val angle = (2 * PI * i / rays).toFloat()
            val end = Offset(vp.x + cos(angle) * w, vp.y + sin(angle) * h)
            drawLine(AtlasBlue.copy(alpha = 0.55f), vp, end, 1.8f, pathEffect = dash)
        }
        drawCircle(AtlasRed, 6f, vp)
        if (stage >= 2) {
            // Room/Hallway box frame
            val rectW = w * 0.36f
            val rectH = h * 0.30f
            val rx = vp.x - rectW * 0.5f
            val ry = vp.y - rectH * 0.5f
            drawRect(AtlasInk, Offset(rx, ry), Size(rectW, rectH), style = Stroke(width = 3.2f))
            drawLine(AtlasInk, Offset(0f, 0f), Offset(rx, ry), 3f)
            drawLine(AtlasInk, Offset(w, 0f), Offset(rx + rectW, ry), 3f)
            drawLine(AtlasInk, Offset(0f, h), Offset(rx, ry + rectH), 3f)
            drawLine(AtlasInk, Offset(w, h), Offset(rx + rectW, ry + rectH), 3f)
            if (stage >= 3) {
                // X-diagonals floor tile lines
                drawLine(AtlasInk.copy(alpha = 0.35f), Offset(0f, h), Offset(rx + rectW, ry + rectH), 1.8f)
                drawLine(AtlasInk.copy(alpha = 0.35f), Offset(w, h), Offset(rx, ry + rectH), 1.8f)
            }
        }
    } else if (vpCount == 2) {
        val lvp = Offset(w * 0.08f, horizonY)
        val rvp = Offset(w * 0.92f, horizonY)
        val cornerX = w * 0.5f + shiftX
        val topY = h * 0.18f
        val botY = h * 0.86f
        listOf(topY, botY, (topY + botY) * 0.5f).forEach { y ->
            drawLine(AtlasBlue.copy(alpha = 0.5f), lvp, Offset(cornerX, y), 1.8f, pathEffect = dash)
            drawLine(AtlasBlue.copy(alpha = 0.5f), rvp, Offset(cornerX, y), 1.8f, pathEffect = dash)
        }
        drawCircle(AtlasRed, 6f, lvp)
        drawCircle(AtlasRed, 6f, rvp)
        if (stage >= 2) {
            val lEdgeX = w * 0.28f + shiftX * 0.4f
            val rEdgeX = w * 0.72f + shiftX * 0.4f
            val bld = Path().apply {
                moveTo(cornerX, topY)
                lineTo(lEdgeX, topY + (horizonY - topY) * 0.36f)
                lineTo(lEdgeX, botY - (botY - horizonY) * 0.36f)
                lineTo(cornerX, botY)
                lineTo(rEdgeX, botY - (botY - horizonY) * 0.36f)
                lineTo(rEdgeX, topY + (horizonY - topY) * 0.36f)
                close()
            }
            drawPath(bld, AtlasInk, style = Stroke(width = 3.2f, join = StrokeJoin.Round))
            drawLine(AtlasInk, Offset(cornerX, topY), Offset(cornerX, botY), 3.4f)
            if (stage >= 3) {
                val shadeSide = Path().apply {
                    moveTo(cornerX, topY)
                    lineTo(rEdgeX, topY + (horizonY - topY) * 0.36f)
                    lineTo(rEdgeX, botY - (botY - horizonY) * 0.36f)
                    lineTo(cornerX, botY)
                    close()
                }
                drawPath(shadeSide, AtlasTone)
            }
        }
    } else {
        // 3-point Aori (paramA == 4) or Fukan (paramA == 5)
        val isAori = plate.paramA == 4
        val vp3 = Offset(w * 0.5f + shiftX, if (isAori) h * 0.08f else h * 0.92f)
        val lvp = Offset(w * 0.06f, horizonY)
        val rvp = Offset(w * 0.94f, horizonY)
        drawCircle(AtlasRed, 6f, vp3)
        drawCircle(AtlasRed, 5f, lvp)
        drawCircle(AtlasRed, 5f, rvp)

        val baseYs = if (isAori) listOf(w * 0.25f, w * 0.5f, w * 0.75f) else listOf(w * 0.22f, w * 0.5f, w * 0.78f)
        baseYs.forEach { x ->
            drawLine(AtlasBlue.copy(alpha = 0.5f), vp3, Offset(x, if (isAori) h else 0f), 1.8f, pathEffect = dash)
        }
        if (stage >= 2) {
            val midTop = Offset(w * 0.5f, if (isAori) h * 0.22f else h * 0.28f)
            val leftWall = if (isAori) w * 0.24f else w * 0.20f
            val rightWall = if (isAori) w * 0.76f else w * 0.80f
            val tower = Path().apply {
                moveTo(midTop.x, midTop.y)
                lineTo(leftWall, if (isAori) h * 0.42f else h * 0.16f)
                lineTo(if (isAori) leftWall * 0.85f else w * 0.36f, if (isAori) h else h * 0.74f)
                lineTo(if (isAori) rightWall * 1.05f else w * 0.64f, if (isAori) h else h * 0.74f)
                lineTo(rightWall, if (isAori) h * 0.42f else h * 0.16f)
                close()
            }
            drawPath(tower, AtlasInk, style = Stroke(width = 3.2f, join = StrokeJoin.Round))
            drawLine(AtlasInk, midTop, Offset(w * 0.5f, if (isAori) h else h * 0.74f), 3.4f)
            if (stage >= 3) {
                drawLine(AtlasInk.copy(alpha = 0.4f), lvp, Offset(w * 0.5f, h * 0.45f), 2f)
                drawLine(AtlasInk.copy(alpha = 0.4f), rvp, Offset(w * 0.5f, h * 0.45f), 2f)
            }
        }
    }
}

internal fun DrawScope.drawLightingAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val r = minOf(w, h) * 0.26f

    // Light direction from paramB (0..7)
    val angle = (plate.paramB * 45f - 90f) * (PI / 180.0)
    val lx = cos(angle).toFloat()
    val ly = sin(angle).toFloat()
    val lightPos = Offset(cx + lx * r * 1.55f, cy + ly * r * 1.35f)

    // Light source ray + bulb
    drawCircle(Color(0xFFF59E0B), 9f, lightPos)
    drawLine(Color(0xFFF59E0B).copy(alpha = 0.65f), lightPos, Offset(cx, cy), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))

    // Build subject silhouette clip path from paramA
    val subjectPath = Path().apply {
        when (plate.paramA) {
            1 -> addRect(androidx.compose.ui.geometry.Rect(cx - r, cy - r * 0.85f, cx + r, cy + r * 0.85f))
            2 -> addRoundRect(androidx.compose.ui.geometry.RoundRect(cx - r * 0.7f, cy - r, cx + r * 0.7f, cy + r, 24f, 24f))
            4 -> {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy + r * 0.9f)
                lineTo(cx - r, cy + r * 0.9f)
                close()
            }
            else -> addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
        }
    }

    drawPath(subjectPath, Color.White)
    if (stage >= 2) {
        drawPath(subjectPath, AtlasInk, style = Stroke(width = 3.5f))
    }

    if (stage >= 3) {
        // Cast shadow opposite light
        drawOval(
            color = AtlasInk.copy(alpha = 0.25f),
            topLeft = Offset(cx - lx * r * 0.65f - r * 0.85f, cy + r * 0.78f),
            size = Size(r * 1.7f, r * 0.42f),
        )
        // Shadow side clipped cleanly to subject
        clipPath(subjectPath) {
            val sx = cx - lx * r * 0.55f
            val sy = cy - ly * r * 0.55f
            when (plate.paramC) {
                0 -> { // Beta solid black ink
                    drawCircle(AtlasShade, r * 1.08f, Offset(sx, sy))
                }
                1 -> { // Screentone dot grid
                    val step = minOf(w, h) * 0.05f
                    var x = cx - r
                    while (x <= cx + r) {
                        var y = cy - r
                        while (y <= cy + r) {
                            val dist = (x - sx) * (x - sx) + (y - sy) * (y - sy)
                            if (dist < r * r * 1.1f) {
                                drawCircle(AtlasInk.copy(alpha = 0.7f), step * 0.28f, Offset(x, y))
                            }
                            y += step
                        }
                        x += step
                    }
                }
                else -> { // Kakeami cross-hatching
                    val step = minOf(w, h) * 0.06f
                    var i = -r * 2f
                    while (i <= r * 2f) {
                        drawLine(AtlasInk.copy(alpha = 0.7f), Offset(sx + i - r, sy - r), Offset(sx + i + r, sy + r), 1.8f)
                        drawLine(AtlasInk.copy(alpha = 0.55f), Offset(sx + i - r, sy + r), Offset(sx + i + r, sy - r), 1.5f)
                        i += step
                    }
                }
            }
        }
    }
}

internal fun DrawScope.drawPanelAtlasPlate(plate: AtlasPlate, stage: Int) {
    val w = size.width
    val h = size.height
    val m = minOf(w, h) * 0.09f
    val pw = w - m * 2f
    val ph = h - m * 2f

    // Page frame
    drawRect(Color.White, Offset(m, m), Size(pw, ph))
    drawRect(AtlasInk.copy(alpha = 0.4f), Offset(m, m), Size(pw, ph), style = Stroke(width = 2f))

    val gutter = pw * 0.04f
    val rects: List<Path> = when (plate.paramA % 5) {
        0 -> listOf( // Standard 4-panel RTL
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.52f, m + ph * 0.03f, m + pw * 0.97f, m + ph * 0.46f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.03f, m + pw * 0.48f, m + ph * 0.46f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.52f, m + pw * 0.97f, m + ph * 0.73f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.78f, m + pw * 0.97f, m + ph * 0.97f)) },
        )
        1 -> listOf( // Diagonal action cut
            Path().apply {
                moveTo(m + pw * 0.03f, m + ph * 0.03f); lineTo(m + pw * 0.97f, m + ph * 0.03f)
                lineTo(m + pw * 0.97f, m + ph * 0.34f); lineTo(m + pw * 0.03f, m + ph * 0.50f); close()
            },
            Path().apply {
                moveTo(m + pw * 0.03f, m + ph * 0.56f); lineTo(m + pw * 0.97f, m + ph * 0.40f)
                lineTo(m + pw * 0.97f, m + ph * 0.97f); lineTo(m + pw * 0.03f, m + ph * 0.97f); close()
            },
        )
        2 -> listOf( // Big splash + small beats
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.03f, m + pw * 0.97f, m + ph * 0.66f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.52f, m + ph * 0.71f, m + pw * 0.97f, m + ph * 0.97f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.71f, m + pw * 0.48f, m + ph * 0.97f)) },
        )
        3 -> listOf( // Suspense narrow horizontal strips
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.04f, m + pw * 0.97f, m + ph * 0.28f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.34f, m + pw * 0.97f, m + ph * 0.52f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.58f, m + pw * 0.97f, m + ph * 0.96f)) },
        )
        else -> listOf( // Vertical clash
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.03f, m + ph * 0.03f, m + pw * 0.47f, m + ph * 0.97f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.53f, m + ph * 0.03f, m + pw * 0.97f, m + ph * 0.47f)) },
            Path().apply { addRect(androidx.compose.ui.geometry.Rect(m + pw * 0.53f, m + ph * 0.53f, m + pw * 0.97f, m + ph * 0.97f)) },
        )
    }

    rects.forEachIndexed { idx, p ->
        if (stage >= 2) {
            drawPath(p, AtlasInk, style = Stroke(width = 3.2f, join = StrokeJoin.Miter))
        } else {
            drawPath(p, AtlasBlue, style = Stroke(width = 2.2f))
        }
        // FX overlay inside focal panel
        if (stage >= 3 && idx == 0) {
            clipPath(p) {
                val center = Offset(w * 0.5f, h * 0.32f)
                if (plate.paramB == 0 || plate.paramB == 2) {
                    // Radial Shuchu-sen
                    for (k in 0 until 20) {
                        val ang = (2 * PI * k / 20).toFloat()
                        drawLine(
                            AtlasInk.copy(alpha = 0.6f),
                            Offset(center.x + cos(ang) * w * 0.14f, center.y + sin(ang) * h * 0.12f),
                            Offset(center.x + cos(ang) * w * 0.65f, center.y + sin(ang) * h * 0.65f),
                            strokeWidth = if (k % 2 == 0) 2.2f else 1.1f,
                        )
                    }
                } else if (plate.paramB == 1) {
                    // Horizontal speed lines
                    for (k in 0..8) {
                        val y = m + ph * (0.06f + k * 0.045f)
                        drawLine(AtlasInk.copy(alpha = 0.55f), Offset(m, y), Offset(w - m, y), 1.6f)
                    }
                } else {
                    drawRect(AtlasTone, Offset(m, m), Size(pw, ph))
                }
            }
        }
    }

    // RTL reading flow guide arrow
    if (stage >= 1) {
        val arrow = Path().apply {
            moveTo(m + pw * 0.84f, m + ph * 0.18f)
            lineTo(m + pw * 0.24f, m + ph * 0.18f)
            lineTo(m + pw * 0.72f, m + ph * 0.62f)
            lineTo(m + pw * 0.22f, m + ph * 0.86f)
        }
        drawPath(arrow, AtlasRed.copy(alpha = 0.75f), style = Stroke(width = gutter * 0.38f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)), cap = StrokeCap.Round))
    }
}
