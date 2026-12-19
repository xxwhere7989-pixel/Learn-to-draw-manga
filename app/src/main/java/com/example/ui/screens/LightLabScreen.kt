package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FullscreenPlateLightbox
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SpeakButton
import com.example.ui.components.TutorialPlateCard
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import com.example.ui.theme.WashiCream
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private enum class ShadingMode(val label: String) {
    CEL_BETA("ظل Beta الحاد"),
    SCREENTONE("سكرينتون نقطي"),
    HATCHING("تهشير Kakeami"),
}

private data class LightPreset(
    val title: String,
    val angleDeg: Float,
    val explanation: String,
)

private val lightPresets = listOf(
    LightPreset(
        title = "جانبي درامي",
        angleDeg = -20f,
        explanation = "الإضاءة الجانبية تقسم الوجه إلى نصف مضيء ونصف مظلّل، وهي مثالية لمشاهد الحسم والصراع في الشونين.",
    ),
    LightPreset(
        title = "علوي طبيعي",
        angleDeg = -90f,
        explanation = "إضاءة الشمس من الأعلى تُلقي ظلاً تحت الحاجبين والأنف والذقن وتمنح قراءة واضحة ومريحة للشخصية.",
    ),
    LightPreset(
        title = "سفلي رعب (Aori)",
        angleDeg = 95f,
        explanation = "الإضاءة السفلية تعكس كل الظلال للأعلى حول العينين والأنف، وهو السر الكلاسيكي لإظهار الشخصيات الشريرة والمرعبة.",
    ),
    LightPreset(
        title = "ضوء حواف (Rim)",
        angleDeg = 195f,
        explanation = "الإضاءة الخلفية تغمر الكتلة بالظل مع خط مضيء رفيع على الحافة الخارجية، وتفصل البطل بقوة عن الخلفية الداكنة.",
    ),
)

@Composable
fun LightLabScreen(
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onSpeakText: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var lightAngleRad by remember { mutableFloatStateOf((-32f * PI / 180f).toFloat()) }
    var intensity by remember { mutableFloatStateOf(0.75f) }
    var shadingMode by remember { mutableStateOf(ShadingMode.SCREENTONE) }
    var showPlateZoom by remember { mutableStateOf(false) }

    val angleDegrees = (((lightAngleRad * 180f / PI).toFloat()) + 360f) % 360f
    val activeHint = when {
        angleDegrees in 60f..120f -> "إضاءة سفلية درامية (Aori): الظلال تصعد فوق الحاجب والذقن لإعطاء طابع غامض أو شرير."
        angleDegrees in 225f..315f -> "إضاءة علوية طبيعية: مثالية للمشاهد اليومية؛ تبرز حجم الأنف وعظام الوجنة."
        angleDegrees in 135f..225f -> "إضاءة جانبية/خلفية من اليسار: ركّز سواد الـ Beta في الجانب الأيمن مع لمعة حافة رفيعة."
        else -> "إضاءة جانبية درامية: توازن مثالي بين المساحة البيضاء والظل الحاد (Core Shadow)."
    }

    if (showPlateZoom) {
        FullscreenPlateLightbox(
            imageRes = R.drawable.img_tutorial_lighting_shading,
            caption = "قواعد الضوء والظل، الإضاءة السفلية الدرامية، وتدرّج الهاشينغ (Kakeami)",
            onDismiss = { showPlateZoom = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("light_lab_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مختبر الإضاءة والظل الحي",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "اسحب كرة الضوء لتشاهد تغيّر الظلال والـ Kakeami فوراً",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Interactive Light Sphere Canvas
                item {
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        cornerRadius = 18.dp,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(290.dp)
                                .background(WashiCream)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, _ ->
                                        change.consume()
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        lightAngleRad = atan2(change.position.y - cy, change.position.x - cx)
                                    }
                                }
                                .testTag("light_lab_canvas"),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f + 6f
                                val r = minOf(size.width, size.height) * 0.25f
                                val orbitR = r * 1.62f

                                val lx = cx + cos(lightAngleRad) * orbitR
                                val ly = cy + sin(lightAngleRad) * orbitR
                                val dirX = cos(lightAngleRad)
                                val dirY = sin(lightAngleRad)

                                // Ground line & cast shadow
                                val groundY = cy + r + 14f
                                drawLine(
                                    color = SumiInk.copy(alpha = 0.2f),
                                    start = Offset(24f, groundY),
                                    end = Offset(size.width - 24f, groundY),
                                    strokeWidth = 2f,
                                )
                                val castOffsetX = -dirX * r * 1.15f
                                val castWidth = r * (1.25f + (1f - intensity) * 0.35f)
                                drawOval(
                                    color = SumiInk.copy(alpha = 0.24f * intensity + 0.1f),
                                    topLeft = Offset(cx + castOffsetX - castWidth / 2f, groundY - 12f),
                                    size = Size(castWidth, 24f),
                                )

                                // Light orbit guide circle
                                drawCircle(
                                    color = DraftingBlue.copy(alpha = 0.24f),
                                    radius = orbitR,
                                    center = Offset(cx, cy),
                                    style = Stroke(2f),
                                )

                                // Sphere form + clipping for manga shadow layers
                                val spherePath = Path().apply {
                                    addOval(
                                        androidx.compose.ui.geometry.Rect(
                                            left = cx - r,
                                            top = cy - r,
                                            right = cx + r,
                                            bottom = cy + r,
                                        )
                                    )
                                }
                                drawPath(spherePath, color = Color.White)

                                clipPath(spherePath) {
                                    // Soft base gradient toward light
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color.White,
                                                Color(0xFFECE6D8),
                                                SumiInk.copy(alpha = 0.16f + intensity * 0.24f),
                                            ),
                                            center = Offset(cx + dirX * r * 0.55f, cy + dirY * r * 0.55f),
                                            radius = r * 1.85f,
                                        )
                                    )

                                    // Terminator shifted shadow crescent
                                    val shadowCenter = Offset(cx - dirX * r * (0.68f - intensity * 0.22f), cy - dirY * r * (0.68f - intensity * 0.22f))
                                    when (shadingMode) {
                                        ShadingMode.CEL_BETA -> {
                                            drawCircle(
                                                color = SumiInk.copy(alpha = 0.88f),
                                                radius = r * 1.05f,
                                                center = shadowCenter,
                                            )
                                            // Reflected bounce light rim inside shadow side
                                            drawCircle(
                                                color = WashiCream.copy(alpha = 0.72f),
                                                radius = r * 0.94f,
                                                center = Offset(cx - dirX * r * 0.82f, cy - dirY * r * 0.82f),
                                                style = Stroke(width = 7f),
                                            )
                                        }

                                        ShadingMode.SCREENTONE -> {
                                            val dotStep = 13f
                                            var y = cy - r
                                            var row = 0
                                            while (y <= cy + r) {
                                                var x = cx - r + if (row % 2 == 0) 0f else dotStep / 2f
                                                while (x <= cx + r) {
                                                    val dist = kotlin.math.hypot(x - shadowCenter.x, y - shadowCenter.y)
                                                    if (dist < r * 1.08f) {
                                                        val depth = (1f - dist / (r * 1.08f)).coerceIn(0f, 1f)
                                                        drawCircle(
                                                            color = SumiInk.copy(alpha = 0.78f),
                                                            radius = 1.6f + depth * 3.8f * intensity,
                                                            center = Offset(x, y),
                                                        )
                                                    }
                                                    x += dotStep
                                                }
                                                y += dotStep
                                                row++
                                            }
                                        }

                                        ShadingMode.HATCHING -> {
                                            val lineStep = (14f - intensity * 5f).coerceAtLeast(7f)
                                            var offset = -r * 2f
                                            while (offset < r * 2f) {
                                                val p1 = Offset(cx + offset - r, cy + r)
                                                val p2 = Offset(cx + offset + r, cy - r)
                                                val mid = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
                                                val d = kotlin.math.hypot(mid.x - shadowCenter.x, mid.y - shadowCenter.y)
                                                if (d < r * 1.1f) {
                                                    drawLine(SumiInk.copy(alpha = 0.75f), p1, p2, strokeWidth = 2.2f, cap = StrokeCap.Round)
                                                    if (d < r * 0.65f) {
                                                        // Cross-hatch layer (Kakeami!)
                                                        drawLine(
                                                            SumiInk.copy(alpha = 0.65f),
                                                            Offset(cx + offset - r, cy - r),
                                                            Offset(cx + offset + r, cy + r),
                                                            strokeWidth = 1.8f,
                                                            cap = StrokeCap.Round,
                                                        )
                                                    }
                                                }
                                                offset += lineStep
                                            }
                                        }
                                    }

                                    // Specular highlight dot facing the light
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.92f),
                                        radius = r * 0.14f,
                                        center = Offset(cx + dirX * r * 0.48f, cy + dirY * r * 0.48f),
                                    )
                                }

                                // Loomis crosslines on sphere to read 3D volume
                                drawCircle(SumiInk, radius = r, center = Offset(cx, cy), style = Stroke(4f))
                                drawLine(DraftingBlue.copy(alpha = 0.45f), Offset(cx - r, cy), Offset(cx + r, cy), 1.8f)
                                drawLine(DraftingBlue.copy(alpha = 0.45f), Offset(cx, cy - r), Offset(cx, cy + r), 1.8f)

                                // Direction arrow from light orb toward sphere
                                drawLine(
                                    color = VermilionRed,
                                    start = Offset(lx, ly),
                                    end = Offset(cx + dirX * (r + 16f), cy + dirY * (r + 16f)),
                                    strokeWidth = 3f,
                                )
                                // Draggable Light Orb
                                drawCircle(
                                    color = Color(0xFFFFC107).copy(alpha = 0.28f),
                                    radius = 28f,
                                    center = Offset(lx, ly),
                                )
                                drawCircle(
                                    color = VermilionRed,
                                    radius = 16f,
                                    center = Offset(lx, ly),
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 7f,
                                    center = Offset(lx, ly),
                                )
                            }

                            Surface(
                                color = SumiInk.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = "زاوية الضوء: ${angleDegrees.toInt()}°",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Shading Style Toggle
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ShadingMode.entries.forEach { mode ->
                            val selected = shadingMode == mode
                            Surface(
                                onClick = { shadingMode = mode },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("shading_mode_${mode.name.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }

                // Contrast Slider + Live Sensei Explanation
                item {
                    MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "حدّة التباين والظلال: ${(intensity * 100).toInt()}٪",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Slider(
                                value = intensity,
                                onValueChange = { intensity = it },
                                valueRange = 0.25f..1f,
                                modifier = Modifier.testTag("light_intensity_slider"),
                            )
                            Text(
                                text = activeHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            SpeakButton(
                                isActive = isSpeaking && activeUtteranceTag == "light_lab_tip",
                                label = "استمع لشرح الإضاءة",
                                onClick = { onSpeakText(activeHint, "light_lab_tip") },
                                testTag = "light_lab_speak_button",
                            )
                        }
                    }
                }

                // Presets
                item {
                    SectionHeaderRow(title = "أوضاع إضاءة المانجا الجاهزة")
                    Spacer(modifier = Modifier.padding(top = 6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(lightPresets) { preset ->
                            Surface(
                                onClick = { lightAngleRad = (preset.angleDeg * PI / 180f).toFloat() },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "${(((preset.angleDeg + 360f) % 360f).toInt())}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Reference Plate
                item {
                    SectionHeaderRow(title = "اللوحة المرجعية للتظليل والهاشينغ")
                    TutorialPlateCard(
                        imageRes = R.drawable.img_tutorial_lighting_shading,
                        caption = "دليل الظلال الدرامية وتدرّج الـ Kakeami من 10٪ حتى السواد الكامل Beta (اضغط للتكبير)",
                        imageHeight = 190.dp,
                        onClick = { showPlateZoom = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun Spacer(modifier: Modifier) {
    androidx.compose.foundation.layout.Spacer(modifier = modifier)
}
