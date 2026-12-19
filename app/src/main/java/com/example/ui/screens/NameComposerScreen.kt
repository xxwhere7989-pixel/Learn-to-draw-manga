package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import com.example.ui.theme.WashiCream

enum class PageTemplate(val title: String, val panelCount: Int) {
    SHONEN_4("شونين 4 بانلز", 4),
    DRAMA_3("درامي 3 بانلز", 3),
    FOUR_KOMA("شريط 4-Koma", 4),
    CLIMAX_3("صفحة ذروة", 3),
}

enum class PanelEffect(val label: String) {
    CLEAN("أبيض نظيف"),
    SPEED_LINES("خطوط سرعة"),
    SCREENTONE("سكرينتون"),
    BETA_DARK("خلفية Beta"),
}

enum class BubbleStyle(val label: String) {
    NONE("بدون"),
    SPEECH("حوار عادي"),
    SHOUT("صراخ حاد!"),
    THOUGHT("تفكير"),
}

private data class PanelData(
    val note: String,
    val dialogue: String,
    val effect: PanelEffect,
    val bubble: BubbleStyle,
)

@Composable
fun NameComposerScreen(
    onOpenInSketchpad: (String) -> Unit,
    onLogStoryboardSession: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var template by remember { mutableStateOf(PageTemplate.SHONEN_4) }
    var selectedPanelIdx by remember { mutableIntStateOf(0) }
    var showReadingNumbers by remember { mutableStateOf(true) }

    val panels = remember {
        mutableStateMapOf(
            0 to PanelData("لقطة واسعة لشارع طوكيو وقت الغروب", "هل هذا هو المكان؟", PanelEffect.SCREENTONE, PanelEffect.CLEAN.let { BubbleStyle.SPEECH }),
            1 to PanelData("لقطة 3/4 للبطل يلتفت فجأة", "مستحيل...!", PanelEffect.CLEAN, BubbleStyle.THOUGHT),
            2 to PanelData("لقطة قريبة لعيني البطل مع ظل حاد", "لقد بدأ الأمر!", PanelEffect.SPEED_LINES, BubbleStyle.SHOUT),
            3 to PanelData("اندفاع البطل بكامل الجسم نحو الأمام", "لن أسمح لك بالهرب!", PanelEffect.BETA_DARK, BubbleStyle.SHOUT),
        )
    }

    val safeIndex = selectedPanelIdx.coerceIn(0, template.panelCount - 1)
    val current = panels[safeIndex] ?: PanelData("", "", PanelEffect.CLEAN, BubbleStyle.NONE)

    fun updateCurrent(transform: (PanelData) -> PanelData) {
        panels[safeIndex] = transform(current)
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("name_composer_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مصمّم صفحة المانجا (Name ネーム)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Text(
                        text = "خطّط إخراج الكوما وفقاعات الحوار بترتيب القراءة الياباني",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { showReadingNumbers = !showReadingNumbers }) {
                    Icon(
                        imageVector = if (showReadingNumbers) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "ترتيب القراءة",
                        tint = if (showReadingNumbers) VermilionRed else MaterialTheme.colorScheme.onSurfaceVariant,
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
                // Template Picker
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PageTemplate.entries) { tpl ->
                            val selected = template == tpl
                            Surface(
                                onClick = {
                                    template = tpl
                                    selectedPanelIdx = 0
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) SumiInk else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SumiInk else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                ),
                            ) {
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }

                // Live B4 Manuscript Page Preview
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.76f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WashiCream)
                            .border(2.dp, SumiInk, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                            .testTag("name_b4_sheet"),
                    ) {
                        when (template) {
                            PageTemplate.SHONEN_4 -> Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                KomaBox(1, panels[0]!!, safeIndex == 0, showReadingNumbers, { selectedPanelIdx = 0 }, Modifier.weight(0.95f).fillMaxWidth())
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    // RTL visual reading: panel 3 on left, panel 2 on right
                                    KomaBox(3, panels[2]!!, safeIndex == 2, showReadingNumbers, { selectedPanelIdx = 2 }, Modifier.weight(0.48f).fillMaxHeight())
                                    KomaBox(2, panels[1]!!, safeIndex == 1, showReadingNumbers, { selectedPanelIdx = 1 }, Modifier.weight(0.52f).fillMaxHeight())
                                }
                                KomaBox(4, panels[3]!!, safeIndex == 3, showReadingNumbers, { selectedPanelIdx = 3 }, Modifier.weight(1.25f).fillMaxWidth())
                            }

                            PageTemplate.DRAMA_3 -> Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                KomaBox(1, panels[0]!!, safeIndex == 0, showReadingNumbers, { selectedPanelIdx = 0 }, Modifier.weight(0.9f).fillMaxWidth())
                                KomaBox(2, panels[1]!!, safeIndex == 1, showReadingNumbers, { selectedPanelIdx = 1 }, Modifier.weight(0.9f).fillMaxWidth())
                                KomaBox(3, panels[2]!!, safeIndex == 2, showReadingNumbers, { selectedPanelIdx = 2 }, Modifier.weight(1.4f).fillMaxWidth())
                            }

                            PageTemplate.FOUR_KOMA -> Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                repeat(4) { i ->
                                    KomaBox(i + 1, panels[i]!!, safeIndex == i, showReadingNumbers, { selectedPanelIdx = i }, Modifier.weight(1f).fillMaxWidth())
                                }
                            }

                            PageTemplate.CLIMAX_3 -> Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.weight(0.85f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    KomaBox(2, panels[1]!!, safeIndex == 1, showReadingNumbers, { selectedPanelIdx = 1 }, Modifier.weight(1f).fillMaxHeight())
                                    KomaBox(1, panels[0]!!, safeIndex == 0, showReadingNumbers, { selectedPanelIdx = 0 }, Modifier.weight(1f).fillMaxHeight())
                                }
                                KomaBox(3, panels[2]!!, safeIndex == 2, showReadingNumbers, { selectedPanelIdx = 2 }, Modifier.weight(2.1f).fillMaxWidth())
                            }
                        }
                    }
                }

                // Selected Koma Editor
                item {
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = VermilionRed.copy(alpha = 0.45f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SectionHeaderRow(title = "تحرير الكوما #${safeIndex + 1}")
                            OutlinedTextField(
                                value = current.note,
                                onValueChange = { text -> updateCurrent { it.copy(note = text) } },
                                label = { Text("وصف اللقطة والكاميرا") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = current.dialogue,
                                onValueChange = { text -> updateCurrent { it.copy(dialogue = text) } },
                                label = { Text("نص فقاعة الحوار (Fukidashi)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                            )

                            Text("تأثير خلفية الكوما:", style = MaterialTheme.typography.labelMedium, color = DraftingBlue)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(PanelEffect.entries) { eff ->
                                    val active = current.effect == eff
                                    Surface(
                                        onClick = { updateCurrent { it.copy(effect = eff) } },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) DraftingBlue else MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Text(
                                            text = eff.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }

                            Text("شكل فقاعة الحوار:", style = MaterialTheme.typography.labelMedium, color = VermilionRed)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(BubbleStyle.entries) { style ->
                                    val active = current.bubble == style
                                    Surface(
                                        onClick = { updateCurrent { it.copy(bubble = style) } },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) VermilionRed else MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            val summary = (0 until template.panelCount).joinToString(" | ") { idx ->
                                val p = panels[idx]
                                "كوما ${idx + 1}: ${p?.note.orEmpty()}"
                            }
                            onLogStoryboardSession("تخطيط صفحة مانجا (${template.title})")
                            onOpenInSketchpad("تحبير مسودة الصفحة (${template.title}) — $summary")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VermilionRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("name_send_to_sketchpad_button"),
                    ) {
                        Icon(Icons.Rounded.Draw, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ابدأ تحبير هذه الصفحة في لوحة G-Pen",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KomaBox(
    number: Int,
    data: PanelData,
    isSelected: Boolean,
    showNumber: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (data.effect == PanelEffect.BETA_DARK) SumiInk else Color.White
    val textColor = if (data.effect == PanelEffect.BETA_DARK) Color.White else SumiInk

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 3.dp else 2.dp,
                color = if (isSelected) VermilionRed else SumiInk,
                shape = RoundedCornerShape(4.dp),
            )
            .clickable(onClick = onClick)
            .testTag("koma_panel_$number"),
    ) {
        // Effect layer rendered procedurally
        if (data.effect == PanelEffect.SPEED_LINES || data.effect == PanelEffect.SCREENTONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                if (data.effect == PanelEffect.SPEED_LINES) {
                    val innerR = minOf(size.width, size.height) * 0.25f
                    val outerR = maxOf(size.width, size.height) * 0.9f
                    for (i in 0 until 24) {
                        val a = (i.toFloat() / 24f) * Math.PI * 2.0
                        drawLine(
                            color = SumiInk.copy(alpha = 0.28f),
                            start = Offset(cx + (Math.cos(a) * innerR).toFloat(), cy + (Math.sin(a) * innerR).toFloat()),
                            end = Offset(cx + (Math.cos(a) * outerR).toFloat(), cy + (Math.sin(a) * outerR).toFloat()),
                            strokeWidth = if (i % 3 == 0) 2.5f else 1.2f,
                        )
                    }
                } else {
                    val step = 12f
                    var y = 6f
                    var row = 0
                    while (y < size.height) {
                        var x = if (row % 2 == 0) 6f else 12f
                        while (x < size.width) {
                            drawCircle(SumiInk.copy(alpha = 0.20f), radius = 1.9f, center = Offset(x, y))
                            x += step
                        }
                        y += step
                        row++
                    }
                }
            }
        }

        // Scene description inside panel
        Text(
            text = data.note.ifBlank { "اضغط لإضافة وصف اللقطة..." },
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = textColor.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )

        // Fukidashi Dialogue Bubble
        if (data.bubble != BubbleStyle.NONE && data.dialogue.isNotBlank()) {
            val bubbleShape = when (data.bubble) {
                BubbleStyle.SHOUT -> RoundedCornerShape(4.dp)
                BubbleStyle.THOUGHT -> RoundedCornerShape(16.dp)
                else -> RoundedCornerShape(20.dp)
            }
            val borderStroke = when (data.bubble) {
                BubbleStyle.SHOUT -> BorderStroke(2.dp, SumiInk)
                BubbleStyle.THOUGHT -> BorderStroke(1.2.dp, DraftingBlue)
                else -> BorderStroke(1.5.dp, SumiInk)
            }
            Surface(
                shape = bubbleShape,
                color = Color.White,
                border = borderStroke,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
            ) {
                Text(
                    text = data.dialogue,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (data.bubble == BubbleStyle.SHOUT) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 10.sp,
                    ),
                    color = SumiInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Japanese RTL Reading Number badge
        if (showNumber) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) VermilionRed else SumiInk),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$number",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
