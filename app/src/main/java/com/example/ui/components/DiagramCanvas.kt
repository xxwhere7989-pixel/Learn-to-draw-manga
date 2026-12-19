package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DiagramType
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 4-step construction diagram mimicking traditional non-photo blue -> red guide -> final sumi ink.
 */
@Composable
fun InteractiveLessonDiagram(
    diagramType: DiagramType,
    modifier: Modifier = Modifier,
) {
    var step by remember(diagramType) { mutableIntStateOf(4) }
    val stepTitle = when (step) {
        1 -> "الخطوة 1: خطوط البناء الزرقاء الأولية"
        2 -> "الخطوة 2: توزيع المحاور والنسب"
        3 -> "الخطوة 3: خطوط الحركة والتحديد الحمراء"
        else -> "الخطوة 4: التحبير النهائي بقلم G-Pen"
    }

    MangaPanelCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = Color(0xFFFFFCF5),
        borderColor = SumiInk.copy(alpha = 0.25f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "مختبر الخطوات التفاعلي",
                    style = MaterialTheme.typography.titleSmall,
                    color = SumiInk,
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VermilionRed.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VermilionRed.copy(alpha = 0.3f)),
                ) {
                    Text(
                        text = "$step / 4",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = VermilionRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFAF6EE))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle drafting grid
                    val gridStep = size.width / 12f
                    var gx = gridStep
                    while (gx < size.width) {
                        drawLine(
                            color = Color(0xFFE5DEC9),
                            start = Offset(gx, 0f),
                            end = Offset(gx, size.height),
                            strokeWidth = 1f,
                        )
                        gx += gridStep
                    }
                    var gy = gridStep
                    while (gy < size.height) {
                        drawLine(
                            color = Color(0xFFE5DEC9),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1f,
                        )
                        gy += gridStep
                    }

                    when (diagramType) {
                        DiagramType.LINE_WEIGHT -> drawLineWeightDiagram(step)
                        DiagramType.ONE_POINT_PERSPECTIVE -> drawOnePointPerspective(step)
                        DiagramType.TWO_POINT_PERSPECTIVE -> drawTwoPointPerspective(step)
                        DiagramType.THREE_POINT_PERSPECTIVE -> drawThreePointPerspective(step)
                        DiagramType.LOOMIS_HEAD -> drawLoomisHead(step)
                        DiagramType.MANGA_EYES -> drawMangaEye(step)
                        DiagramType.BODY_PROPORTIONS -> drawBodyProportions(step)
                        DiagramType.LINE_OF_ACTION -> drawLineOfAction(step)
                        DiagramType.HAIR_FLOW -> drawHairFlow(step)
                        DiagramType.CLOTHING_FOLDS -> drawClothingFolds(step)
                        DiagramType.BACKGROUNDS_INTERIOR -> drawTwoPointPerspective(step)
                        DiagramType.PANEL_LAYOUT -> drawPanelLayout(step)
                    }
                }
            }

            Text(
                text = stepTitle,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = SumiInk.copy(alpha = 0.85f),
            )

            Slider(
                value = step.toFloat(),
                onValueChange = { step = it.toInt().coerceIn(1, 4) },
                valueRange = 1f..4f,
                steps = 2,
                colors = SliderDefaults.colors(
                    thumbColor = VermilionRed,
                    activeTrackColor = VermilionRed,
                    inactiveTrackColor = DraftingBlue.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("diagram_step_slider"),
            )
        }
    }
}

private fun DrawScope.drawLineWeightDiagram(step: Int) {
    val w = size.width
    val h = size.height
    val blue = DraftingBlue.copy(alpha = 0.6f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))

    // Step 1: Guide rails
    drawLine(blue, Offset(w * 0.1f, h * 0.22f), Offset(w * 0.9f, h * 0.22f), 2f, pathEffect = dash)
    drawLine(blue, Offset(w * 0.1f, h * 0.50f), Offset(w * 0.9f, h * 0.50f), 2f, pathEffect = dash)
    drawLine(blue, Offset(w * 0.1f, h * 0.78f), Offset(w * 0.9f, h * 0.78f), 2f, pathEffect = dash)

    if (step >= 2) {
        drawLine(DraftingBlue, Offset(w * 0.12f, h * 0.22f), Offset(w * 0.88f, h * 0.22f), 2.5f)
        drawOval(DraftingBlue, Offset(w * 0.18f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(2.5f))
        drawOval(DraftingBlue, Offset(w * 0.54f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(2.5f))
    }
    if (step >= 3) {
        // Tapered stroke arrows in vermilion
        val p = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            quadraticTo(w * 0.50f, h * 0.64f, w * 0.88f, h * 0.78f)
        }
        drawPath(p, VermilionRed.copy(alpha = 0.85f), style = Stroke(3.5f, cap = StrokeCap.Round))
        drawCircle(VermilionRed, 6f, Offset(w * 0.50f, h * 0.71f))
    }
    if (step >= 4) {
        // Varied weight sumi ink strokes
        drawLine(SumiInk, Offset(w * 0.12f, h * 0.22f), Offset(w * 0.42f, h * 0.22f), 2.5f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(w * 0.42f, h * 0.22f), Offset(w * 0.70f, h * 0.22f), 9f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(w * 0.70f, h * 0.22f), Offset(w * 0.88f, h * 0.22f), 2f, cap = StrokeCap.Round)
        // Intersecting spheres with ambient occlusion corner weight
        drawOval(SumiInk, Offset(w * 0.18f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(6.5f))
        drawOval(SumiInk, Offset(w * 0.54f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(3f))
        val inkWave = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            quadraticTo(w * 0.50f, h * 0.64f, w * 0.88f, h * 0.78f)
        }
        drawPath(inkWave, SumiInk, style = Stroke(8f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawOnePointPerspective(step: Int) {
    val w = size.width
    val h = size.height
    val vp = Offset(w * 0.5f, h * 0.46f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))

    // Horizon line & VP
    drawLine(DraftingBlue, Offset(0f, vp.y), Offset(w, vp.y), 2.5f, pathEffect = dash)
    drawCircle(VermilionRed, 7f, vp)

    // Rays
    val corners = listOf(Offset(0f, 0f), Offset(w, 0f), Offset(0f, h), Offset(w, h), Offset(0f, h * 0.22f), Offset(w, h * 0.22f))
    corners.forEach { c -> drawLine(DraftingBlue.copy(alpha = 0.55f), vp, c, 2f) }

    if (step >= 2) {
        // Back wall rectangle
        drawRect(DraftingBlue, Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.36f), style = Stroke(3f))
    }
    if (step >= 3) {
        // Equal-depth diagonal rule markers
        drawLine(VermilionRed, Offset(w * 0.10f, h * 0.12f), Offset(w * 0.10f, h * 0.88f), 3f)
        drawLine(VermilionRed, Offset(w * 0.24f, h * 0.22f), Offset(w * 0.24f, h * 0.76f), 2.5f)
        drawLine(VermilionRed, Offset(w * 0.10f, h * 0.12f), Offset(w * 0.24f, h * 0.76f), 2f, pathEffect = dash)
        drawLine(VermilionRed, Offset(w * 0.10f, h * 0.88f), Offset(w * 0.24f, h * 0.22f), 2f, pathEffect = dash)
    }
    if (step >= 4) {
        drawRect(SumiInk, Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.36f), style = Stroke(4.5f))
        drawLine(SumiInk, Offset(0f, 0f), Offset(w * 0.36f, h * 0.28f), 5.5f)
        drawLine(SumiInk, Offset(w, 0f), Offset(w * 0.64f, h * 0.28f), 5.5f)
        drawLine(SumiInk, Offset(0f, h), Offset(w * 0.36f, h * 0.64f), 6.5f)
        drawLine(SumiInk, Offset(w, h), Offset(w * 0.64f, h * 0.64f), 6.5f)
        // Windows on left corridor
        val win = Path().apply {
            moveTo(w * 0.10f, h * 0.20f)
            lineTo(w * 0.24f, h * 0.27f)
            lineTo(w * 0.24f, h * 0.45f)
            lineTo(w * 0.10f, h * 0.43f)
            close()
        }
        drawPath(win, SumiInk.copy(alpha = 0.08f))
        drawPath(win, SumiInk, style = Stroke(3.5f))
    }
}

private fun DrawScope.drawTwoPointPerspective(step: Int) {
    val w = size.width
    val h = size.height
    val lvp = Offset(w * 0.06f, h * 0.56f)
    val rvp = Offset(w * 0.94f, h * 0.56f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))

    drawLine(DraftingBlue, Offset(0f, lvp.y), Offset(w, rvp.y), 2f, pathEffect = dash)
    drawCircle(VermilionRed, 6f, lvp)
    drawCircle(VermilionRed, 6f, rvp)

    val topCorner = Offset(w * 0.48f, h * 0.16f)
    val botCorner = Offset(w * 0.48f, h * 0.84f)
    drawLine(DraftingBlue.copy(alpha = 0.6f), lvp, topCorner, 2f)
    drawLine(DraftingBlue.copy(alpha = 0.6f), rvp, topCorner, 2f)
    drawLine(DraftingBlue.copy(alpha = 0.6f), lvp, botCorner, 2f)
    drawLine(DraftingBlue.copy(alpha = 0.6f), rvp, botCorner, 2f)

    if (step >= 2) {
        drawLine(DraftingBlue, topCorner, botCorner, 3f)
        drawLine(DraftingBlue, Offset(w * 0.28f, h * 0.35f), Offset(w * 0.28f, h * 0.71f), 2.5f)
        drawLine(DraftingBlue, Offset(w * 0.72f, h * 0.36f), Offset(w * 0.72f, h * 0.70f), 2.5f)
    }
    if (step >= 3) {
        drawLine(VermilionRed, lvp, Offset(w * 0.48f, h * 0.38f), 2f, pathEffect = dash)
        drawLine(VermilionRed, rvp, Offset(w * 0.48f, h * 0.38f), 2f, pathEffect = dash)
    }
    if (step >= 4) {
        val leftFace = Path().apply {
            moveTo(topCorner.x, topCorner.y)
            lineTo(w * 0.28f, h * 0.35f)
            lineTo(w * 0.28f, h * 0.71f)
            lineTo(botCorner.x, botCorner.y)
            close()
        }
        val rightFace = Path().apply {
            moveTo(topCorner.x, topCorner.y)
            lineTo(w * 0.72f, h * 0.36f)
            lineTo(w * 0.72f, h * 0.70f)
            lineTo(botCorner.x, botCorner.y)
            close()
        }
        drawPath(leftFace, SumiInk.copy(alpha = 0.08f))
        drawPath(leftFace, SumiInk, style = Stroke(4.5f))
        drawPath(rightFace, SumiInk, style = Stroke(4.5f))
        drawLine(SumiInk, topCorner, botCorner, 6.5f)
    }
}

private fun DrawScope.drawThreePointPerspective(step: Int) {
    val w = size.width
    val h = size.height
    val topVp = Offset(w * 0.50f, h * 0.05f)
    val lvp = Offset(w * 0.04f, h * 0.85f)
    val rvp = Offset(w * 0.96f, h * 0.85f)
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))

    drawLine(DraftingBlue, Offset(0f, lvp.y), Offset(w, rvp.y), 2f, pathEffect = dash)
    drawCircle(VermilionRed, 6f, topVp)
    drawCircle(VermilionRed, 5f, lvp)
    drawCircle(VermilionRed, 5f, rvp)

    drawLine(DraftingBlue.copy(alpha = 0.5f), topVp, Offset(w * 0.24f, h * 0.92f), 2f)
    drawLine(DraftingBlue.copy(alpha = 0.5f), topVp, Offset(w * 0.50f, h * 0.96f), 2f)
    drawLine(DraftingBlue.copy(alpha = 0.5f), topVp, Offset(w * 0.76f, h * 0.92f), 2f)

    if (step >= 2) {
        drawLine(DraftingBlue, lvp, Offset(w * 0.50f, h * 0.26f), 2f)
        drawLine(DraftingBlue, rvp, Offset(w * 0.50f, h * 0.26f), 2f)
    }
    if (step >= 3) {
        drawLine(VermilionRed, Offset(w * 0.36f, h * 0.42f), Offset(w * 0.50f, h * 0.26f), 3f)
        drawLine(VermilionRed, Offset(w * 0.64f, h * 0.42f), Offset(w * 0.50f, h * 0.26f), 3f)
    }
    if (step >= 4) {
        val tower = Path().apply {
            moveTo(w * 0.50f, h * 0.26f)
            lineTo(w * 0.36f, h * 0.42f)
            lineTo(w * 0.26f, h * 0.92f)
            lineTo(w * 0.50f, h * 0.96f)
            lineTo(w * 0.74f, h * 0.92f)
            lineTo(w * 0.64f, h * 0.42f)
            close()
        }
        drawPath(tower, SumiInk.copy(alpha = 0.08f))
        drawPath(tower, SumiInk, style = Stroke(5f))
        drawLine(SumiInk, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.96f), 6f)
    }
}

private fun DrawScope.drawLoomisHead(step: Int) {
    val cx = size.width * 0.50f
    val cy = size.height * 0.42f
    val r = size.height * 0.26f

    // Step 1: Sphere + side plane
    drawCircle(DraftingBlue, r, Offset(cx, cy), style = Stroke(3f))
    drawOval(DraftingBlue.copy(alpha = 0.7f), Offset(cx + r * 0.32f, cy - r * 0.68f), Size(r * 0.60f, r * 1.36f), style = Stroke(2.2f))

    if (step >= 2) {
        // Cross axis for 3/4 view
        val vAxis = Path().apply {
            moveTo(cx - r * 0.08f, cy - r)
            quadraticTo(cx - r * 0.48f, cy + r * 0.25f, cx - r * 0.22f, cy + r * 1.48f)
        }
        val browAxis = Path().apply {
            moveTo(cx - r, cy - r * 0.06f)
            quadraticTo(cx - r * 0.2f, cy + r * 0.14f, cx + r * 0.92f, cy - r * 0.08f)
        }
        drawPath(vAxis, DraftingBlue, style = Stroke(2.5f))
        drawPath(browAxis, DraftingBlue, style = Stroke(2.5f))
    }
    if (step >= 3) {
        // Jaw and eye guideline in vermilion
        val jawGuide = Path().apply {
            moveTo(cx + r * 0.56f, cy + r * 0.22f)
            lineTo(cx + r * 0.40f, cy + r * 0.96f)
            lineTo(cx - r * 0.22f, cy + r * 1.48f)
            lineTo(cx - r * 0.76f, cy + r * 0.85f)
            lineTo(cx - r * 0.82f, cy + r * 0.12f)
        }
        drawPath(jawGuide, VermilionRed, style = Stroke(3f))
    }
    if (step >= 4) {
        val faceInk = Path().apply {
            moveTo(cx - r * 0.80f, cy + r * 0.06f)
            lineTo(cx - r * 0.76f, cy + r * 0.84f)
            quadraticTo(cx - r * 0.55f, cy + r * 1.18f, cx - r * 0.22f, cy + r * 1.48f)
            quadraticTo(cx + r * 0.20f, cy + r * 1.24f, cx + r * 0.42f, cy + r * 0.95f)
            lineTo(cx + r * 0.58f, cy + r * 0.25f)
        }
        drawPath(faceInk, SumiInk, style = Stroke(5.5f, cap = StrokeCap.Round))
        // Stylized eyes on brow line
        drawLine(SumiInk, Offset(cx - r * 0.68f, cy + r * 0.28f), Offset(cx - r * 0.40f, cy + r * 0.30f), 6f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(cx - r * 0.12f, cy + r * 0.30f), Offset(cx + r * 0.24f, cy + r * 0.24f), 6.5f, cap = StrokeCap.Round)
        drawCircle(SumiInk, 6f, Offset(cx - r * 0.52f, cy + r * 0.42f))
        drawCircle(SumiInk, 7f, Offset(cx + r * 0.05f, cy + r * 0.39f))
        // Nose & mouth
        drawLine(SumiInk, Offset(cx - r * 0.32f, cy + r * 0.72f), Offset(cx - r * 0.38f, cy + r * 0.80f), 3.5f)
        drawLine(SumiInk, Offset(cx - r * 0.42f, cy + r * 1.06f), Offset(cx - r * 0.12f, cy + r * 1.04f), 3.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawMangaEye(step: Int) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val w = size.width * 0.58f
    val h = size.height * 0.42f

    // Step 1: Eyeball circle & guides
    drawCircle(DraftingBlue.copy(alpha = 0.6f), h * 0.72f, Offset(cx, cy), style = Stroke(2.5f))
    drawLine(DraftingBlue, Offset(cx - w * 0.6f, cy), Offset(cx + w * 0.6f, cy), 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))

    if (step >= 2) {
        // Iris & pupil circles
        drawOval(DraftingBlue, Offset(cx - h * 0.34f, cy - h * 0.38f), Size(h * 0.68f, h * 0.86f), style = Stroke(3f))
    }
    if (step >= 3) {
        // Brow + lid tilt
        drawLine(VermilionRed, Offset(cx - w * 0.48f, cy - h * 0.64f), Offset(cx + w * 0.45f, cy - h * 0.48f), 4f, cap = StrokeCap.Round)
        drawCircle(VermilionRed, h * 0.10f, Offset(cx - h * 0.16f, cy - h * 0.12f), style = Stroke(2.5f))
    }
    if (step >= 4) {
        val topLid = Path().apply {
            moveTo(cx - w * 0.48f, cy - h * 0.10f)
            quadraticTo(cx, cy - h * 0.58f, cx + w * 0.48f, cy - h * 0.18f)
        }
        drawPath(topLid, SumiInk, style = Stroke(12f, cap = StrokeCap.Round))
        drawOval(SumiInk, Offset(cx - h * 0.34f, cy - h * 0.38f), Size(h * 0.68f, h * 0.86f), style = Stroke(4.5f))
        drawCircle(SumiInk, h * 0.18f, Offset(cx, cy + h * 0.04f))
        drawCircle(Color.White, h * 0.10f, Offset(cx - h * 0.16f, cy - h * 0.14f))
        drawCircle(Color.White, h * 0.05f, Offset(cx + h * 0.18f, cy + h * 0.22f))
        drawLine(SumiInk, Offset(cx - w * 0.30f, cy + h * 0.48f), Offset(cx + w * 0.24f, cy + h * 0.46f), 3.5f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(cx - w * 0.48f, cy - h * 0.64f), Offset(cx + w * 0.45f, cy - h * 0.48f), 7f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawBodyProportions(step: Int) {
    val cx = size.width * 0.5f
    val top = size.height * 0.10f
    val totalH = size.height * 0.82f
    val headH = totalH / 7f

    // 7 head grid lines
    for (i in 0..7) {
        val y = top + i * headH
        drawLine(
            color = DraftingBlue.copy(alpha = 0.4f),
            start = Offset(size.width * 0.20f, y),
            end = Offset(size.width * 0.80f, y),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
    }
    drawOval(DraftingBlue, Offset(cx - headH * 0.40f, top), Size(headH * 0.80f, headH), style = Stroke(2.5f))

    if (step >= 2) {
        // Ribcage & Pelvis boxes
        drawRect(DraftingBlue, Offset(cx - headH * 0.72f, top + headH * 1.3f), Size(headH * 1.44f, headH * 1.55f), style = Stroke(3f))
        drawRect(DraftingBlue, Offset(cx - headH * 0.60f, top + headH * 3.1f), Size(headH * 1.20f, headH * 0.85f), style = Stroke(3f))
    }
    if (step >= 3) {
        // Shoulder & hip contrapposto tilt
        drawLine(VermilionRed, Offset(cx - headH * 0.95f, top + headH * 1.45f), Offset(cx + headH * 0.95f, top + headH * 1.25f), 4f)
        drawLine(VermilionRed, Offset(cx - headH * 0.70f, top + headH * 3.40f), Offset(cx + headH * 0.70f, top + headH * 3.60f), 4f)
    }
    if (step >= 4) {
        // Mannequin limbs in crisp sumi ink
        drawOval(SumiInk, Offset(cx - headH * 0.40f, top), Size(headH * 0.80f, headH), style = Stroke(4.5f))
        drawRect(SumiInk, Offset(cx - headH * 0.70f, top + headH * 1.3f), Size(headH * 1.40f, headH * 1.5f), style = Stroke(4.5f))
        drawRect(SumiInk, Offset(cx - headH * 0.58f, top + headH * 3.1f), Size(headH * 1.16f, headH * 0.85f), style = Stroke(4.5f))
        // Legs
        drawLine(SumiInk, Offset(cx - headH * 0.38f, top + headH * 3.95f), Offset(cx - headH * 0.44f, top + headH * 6.9f), 5f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(cx + headH * 0.38f, top + headH * 3.95f), Offset(cx + headH * 0.52f, top + headH * 6.9f), 5f, cap = StrokeCap.Round)
        // Arms
        drawLine(SumiInk, Offset(cx - headH * 0.78f, top + headH * 1.42f), Offset(cx - headH * 1.05f, top + headH * 3.7f), 4.5f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(cx + headH * 0.78f, top + headH * 1.28f), Offset(cx + headH * 1.08f, top + headH * 3.5f), 4.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawLineOfAction(step: Int) {
    val w = size.width
    val h = size.height
    val actionPath = Path().apply {
        moveTo(w * 0.62f, h * 0.14f)
        cubicTo(w * 0.28f, h * 0.30f, w * 0.25f, h * 0.60f, w * 0.68f, h * 0.88f)
    }
    // Step 1: Dramatic S-curve
    drawPath(actionPath, VermilionRed, style = Stroke(if (step == 1) 7f else 4f, cap = StrokeCap.Round))

    if (step >= 2) {
        drawCircle(DraftingBlue, h * 0.08f, Offset(w * 0.58f, h * 0.18f), style = Stroke(3f))
        drawOval(DraftingBlue, Offset(w * 0.36f, h * 0.28f), Size(w * 0.18f, h * 0.22f), style = Stroke(3f))
    }
    if (step >= 3) {
        // Motion force arrows
        drawLine(VermilionRed.copy(alpha = 0.6f), Offset(w * 0.20f, h * 0.36f), Offset(w * 0.78f, h * 0.26f), 3f)
        drawLine(VermilionRed.copy(alpha = 0.6f), Offset(w * 0.24f, h * 0.56f), Offset(w * 0.72f, h * 0.44f), 2.5f)
    }
    if (step >= 4) {
        drawCircle(SumiInk, h * 0.08f, Offset(w * 0.58f, h * 0.18f), style = Stroke(5f))
        val torso = Path().apply {
            moveTo(w * 0.52f, h * 0.26f)
            quadraticTo(w * 0.33f, h * 0.44f, w * 0.44f, h * 0.62f)
            lineTo(w * 0.68f, h * 0.88f)
        }
        drawPath(torso, SumiInk, style = Stroke(6.5f, cap = StrokeCap.Round))
        drawLine(SumiInk, Offset(w * 0.44f, h * 0.62f), Offset(w * 0.24f, h * 0.84f), 5.5f, cap = StrokeCap.Round)
        drawLine(SumiInk, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.82f, h * 0.22f), 5.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawHairFlow(step: Int) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.48f
    val r = size.height * 0.28f
    drawCircle(DraftingBlue, r, Offset(cx, cy), style = Stroke(3f))
    val crown = Offset(cx + r * 0.1f, cy - r * 0.92f)
    drawCircle(VermilionRed, 8f, crown)

    if (step >= 2) {
        // Outer hair volume offset
        drawCircle(DraftingBlue.copy(alpha = 0.65f), r * 1.24f, Offset(cx, cy - r * 0.08f), style = Stroke(2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
    }
    if (step >= 3) {
        for (angleDeg in listOf(-140, -100, -60, -25, 20, 60)) {
            val rad = Math.toRadians(angleDeg.toDouble())
            val end = Offset(crown.x + (cos(rad) * r * 1.4).toFloat(), crown.y + (sin(rad).coerceAtLeast(0.1) * r * 1.7 + r * 0.5).toFloat())
            drawLine(VermilionRed.copy(alpha = 0.7f), crown, end, 2.5f)
        }
    }
    if (step >= 4) {
        val lock1 = Path().apply {
            moveTo(crown.x, crown.y)
            quadraticTo(cx - r * 1.25f, cy - r * 0.3f, cx - r * 1.15f, cy + r * 0.95f)
            quadraticTo(cx - r * 0.75f, cy + r * 0.2f, cx - r * 0.35f, cy - r * 0.1f)
        }
        val lock2 = Path().apply {
            moveTo(crown.x, crown.y)
            quadraticTo(cx + r * 1.3f, cy - r * 0.2f, cx + r * 1.35f, cy + r * 0.75f)
            quadraticTo(cx + r * 0.85f, cy + r * 0.1f, cx + r * 0.45f, cy - r * 0.05f)
        }
        drawPath(lock1, SumiInk, style = Stroke(5.5f, cap = StrokeCap.Round))
        drawPath(lock2, SumiInk, style = Stroke(5.5f, cap = StrokeCap.Round))
        // Front bangs
        drawLine(SumiInk, crown, Offset(cx - r * 0.2f, cy + r * 0.12f), 5f, cap = StrokeCap.Round)
        drawLine(SumiInk, crown, Offset(cx + r * 0.18f, cy + r * 0.22f), 5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawClothingFolds(step: Int) {
    val w = size.width
    val h = size.height
    val anchorL = Offset(w * 0.26f, h * 0.22f)
    val anchorR = Offset(w * 0.74f, h * 0.22f)

    drawLine(DraftingBlue, anchorL, Offset(w * 0.22f, h * 0.86f), 2.5f)
    drawLine(DraftingBlue, anchorR, Offset(w * 0.78f, h * 0.86f), 2.5f)
    drawCircle(VermilionRed, 9f, anchorL)
    drawCircle(VermilionRed, 9f, anchorR)

    if (step >= 2) {
        drawLine(DraftingBlue.copy(alpha = 0.6f), anchorL, Offset(w * 0.48f, h * 0.56f), 2.5f)
        drawLine(DraftingBlue.copy(alpha = 0.6f), anchorR, Offset(w * 0.52f, h * 0.56f), 2.5f)
    }
    if (step >= 3) {
        val foldGuide = Path().apply {
            moveTo(anchorL.x, anchorL.y)
            quadraticTo(w * 0.50f, h * 0.48f, anchorR.x, anchorR.y)
        }
        drawPath(foldGuide, VermilionRed, style = Stroke(3.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
    }
    if (step >= 4) {
        val drape1 = Path().apply {
            moveTo(anchorL.x, anchorL.y)
            quadraticTo(w * 0.50f, h * 0.46f, anchorR.x, anchorR.y)
        }
        val drape2 = Path().apply {
            moveTo(w * 0.25f, h * 0.42f)
            quadraticTo(w * 0.50f, h * 0.68f, w * 0.75f, h * 0.42f)
        }
        val drape3 = Path().apply {
            moveTo(w * 0.23f, h * 0.62f)
            quadraticTo(w * 0.50f, h * 0.86f, w * 0.77f, h * 0.62f)
        }
        drawPath(drape1, SumiInk, style = Stroke(5.5f, cap = StrokeCap.Round))
        drawPath(drape2, SumiInk, style = Stroke(5f, cap = StrokeCap.Round))
        drawPath(drape3, SumiInk, style = Stroke(4.5f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawPanelLayout(step: Int) {
    val w = size.width
    val h = size.height
    val margin = w * 0.08f
    // Outer page bleed
    drawRect(DraftingBlue, Offset(margin, margin * 0.6f), Size(w - margin * 2f, h - margin * 1.2f), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))

    if (step >= 2) {
        // Horizontal gutters wider than vertical gutters
        drawRect(SumiInk.copy(alpha = 0.08f), Offset(w * 0.52f, h * 0.12f), Size(w * 0.36f, h * 0.30f))
        drawRect(SumiInk.copy(alpha = 0.08f), Offset(w * 0.12f, h * 0.12f), Size(w * 0.36f, h * 0.30f))
        drawRect(SumiInk.copy(alpha = 0.08f), Offset(w * 0.12f, h * 0.50f), Size(w * 0.76f, h * 0.38f))
    }
    if (step >= 3) {
        // RTL reading flow Z-arrow
        val flow = Path().apply {
            moveTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.26f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.68f)
            lineTo(w * 0.22f, h * 0.68f)
        }
        drawPath(flow, VermilionRed, style = Stroke(5f, cap = StrokeCap.Round))
        drawCircle(VermilionRed, 9f, Offset(w * 0.76f, h * 0.24f))
    }
    if (step >= 4) {
        drawRect(SumiInk, Offset(w * 0.52f, h * 0.12f), Size(w * 0.36f, h * 0.30f), style = Stroke(5.5f))
        drawRect(SumiInk, Offset(w * 0.12f, h * 0.12f), Size(w * 0.36f, h * 0.30f), style = Stroke(5.5f))
        drawRect(SumiInk, Offset(w * 0.12f, h * 0.50f), Size(w * 0.76f, h * 0.38f), style = Stroke(6.5f))
    }
}
