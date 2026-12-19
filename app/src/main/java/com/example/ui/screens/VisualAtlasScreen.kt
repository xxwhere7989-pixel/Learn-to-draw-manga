package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AtlasCategory
import com.example.model.AtlasPlate
import com.example.model.MangaVisualAtlas
import com.example.model.VisualPlate
import com.example.ui.components.AtlasDiagramCanvas
import com.example.ui.components.FullscreenPlateLightbox
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SpeakButton
import com.example.ui.components.TutorialPlateCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.VermilionRed
import kotlinx.coroutines.delay
import kotlin.random.Random

private val masterIllustratedPlates = listOf(
    VisualPlate(R.drawable.img_tutorial_line_control, "إتقان قلم G-Pen وتباين السماكة"),
    VisualPlate(R.drawable.img_tutorial_persp_1pt_room, "منظور النقطة الواحدة: ممر مدرسة يابانية"),
    VisualPlate(R.drawable.img_tutorial_persp_3pt_city, "منظور النقاط الثلاث: أبراج Aori و Fukan"),
    VisualPlate(R.drawable.img_tutorial_clothing_shoes, "قاموس الطيات الـ4 والأحذية والـ Boots"),
    VisualPlate(R.drawable.img_tutorial_head_angles, "زوايا دوران الرأس الـ5"),
    VisualPlate(R.drawable.img_tutorial_lighting_shading, "الإضاءة الدرامية وتدرّج Kakeami و Beta"),
    VisualPlate(R.drawable.img_tutorial_eyes_expressions, "تعبيرات العيون الـ6"),
    VisualPlate(R.drawable.img_tutorial_body_action, "مقياس 7 رؤوس وخط الحركة القتالي"),
    VisualPlate(R.drawable.img_tutorial_hands_feet, "تشريح الأيدي بـ4 وضعيات"),
    VisualPlate(R.drawable.img_tutorial_hair_clothes, "دوامة الشعر ونقاط شدّ الملابس"),
    VisualPlate(R.drawable.img_tutorial_panels_inking, "إخراج البانلز ومسار القراءة"),
    VisualPlate(R.drawable.img_lesson_perspective, "منظور النقطتين للشوارع اليابانية"),
    VisualPlate(R.drawable.img_lesson_anatomy, "بناء الرأس بطريقة لوميس"),
)

private val smartSearchChips = listOf("Aori", "Fukan", "قبضة", "سيف", "أحذية", "Kakeami", "انفجار", "ممر", "شوجو")
private val stageLabels = listOf("1 مسودة", "2 محاور", "3 تحبير", "4 نهائي")

@Composable
fun VisualAtlasScreen(
    initialCategory: AtlasCategory? = null,
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onSpeakText: (String, String) -> Unit,
    onPracticeInSketchpad: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    var activePlateIndex by remember { mutableStateOf<Int?>(null) }
    var zoomedMasterPlate by remember { mutableStateOf<VisualPlate?>(null) }

    val filteredPlates = remember(selectedCategory, searchQuery) {
        MangaVisualAtlas.filter(selectedCategory, searchQuery)
    }

    val categoryCounts = remember {
        AtlasCategory.entries.associateWith { MangaVisualAtlas.countFor(it) }
    }

    zoomedMasterPlate?.let { plate ->
        FullscreenPlateLightbox(
            imageRes = plate.imageRes,
            caption = plate.caption,
            onDismiss = { zoomedMasterPlate = null },
        )
    }

    activePlateIndex?.let { listIdx ->
        val plate = filteredPlates.getOrNull(listIdx)
        if (plate != null) {
            AtlasPlateViewerDialog(
                plate = plate,
                positionLabel = "${listIdx + 1} / ${filteredPlates.size}",
                hasPrevious = listIdx > 0,
                hasNext = listIdx < filteredPlates.lastIndex,
                isSpeaking = isSpeaking && activeUtteranceTag == "atlas_${plate.id}",
                onPrevious = { activePlateIndex = (listIdx - 1).coerceAtLeast(0) },
                onNext = { activePlateIndex = (listIdx + 1).coerceAtMost(filteredPlates.lastIndex) },
                onSpeak = {
                    val stepsText = plate.smartBreakdownSteps().joinToString(" ")
                    onSpeakText("${plate.title}. ${plate.explanation} $stepsText", "atlas_${plate.id}")
                },
                onPractice = {
                    activePlateIndex = null
                    onPracticeInSketchpad("تدرّب على اللوحة #${plate.indexNumber}: ${plate.title} — ${plate.subtitle}")
                },
                onDismiss = { activePlateIndex = null },
            )
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("atlas_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back_desc),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "موسوعة صور الشرح (${MangaVisualAtlas.grandTotalCount} لوحة)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${MangaVisualAtlas.totalCount} مخططاً ذكياً متحركاً + 13 لوحة فاخرة عالية الدقة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = {
                        if (filteredPlates.isNotEmpty()) {
                            activePlateIndex = Random.nextInt(filteredPlates.size)
                        }
                    },
                    modifier = Modifier.testTag("atlas_random_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = "افتح لوحة عشوائية",
                        tint = VermilionRed,
                    )
                }
            }

            // Instant Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    activePlateIndex = null
                },
                placeholder = { Text("ابحث بين 5,140 صورة: Aori، سيف، طيات، عيون، رقم #...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("atlas_search_input"),
            )

            // Smart Quick Keyword Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(smartSearchChips) { chip ->
                    Surface(
                        onClick = {
                            searchQuery = if (searchQuery == chip) "" else chip
                            activePlateIndex = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (searchQuery == chip) DraftingBlue else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "# $chip",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (searchQuery == chip) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // 10 Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("الكل (${MangaVisualAtlas.totalCount})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("atlas_cat_all"),
                    )
                }
                items(AtlasCategory.entries) { cat ->
                    val count = categoryCounts[cat] ?: 0
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text("${cat.japaneseKanji} ${cat.shortLabel} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.accentColor,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("atlas_cat_${cat.name.lowercase()}"),
                    )
                }
            }

            // Virtualized Grid of 5,140 Interactive Plates
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (selectedCategory == null && searchQuery.isBlank()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "اللوحات المرجعية الفاخرة (13 لوحة عالية الدقة)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(masterIllustratedPlates) { mp ->
                                    TutorialPlateCard(
                                        imageRes = mp.imageRes,
                                        caption = mp.caption,
                                        imageHeight = 112.dp,
                                        modifier = Modifier.width(190.dp),
                                        onClick = { zoomedMasterPlate = mp },
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "الموسوعة التفاعلية الذكية (${filteredPlates.size} لوحة متحركة)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }

                items(
                    count = filteredPlates.size,
                    key = { filteredPlates[it].id },
                ) { idx ->
                    val plate = filteredPlates[idx]
                    AtlasPlateCard(
                        plate = plate,
                        onClick = { activePlateIndex = idx },
                    )
                }
            }
        }
    }
}

@Composable
private fun AtlasPlateCard(
    plate: AtlasPlate,
    onClick: () -> Unit,
) {
    MangaPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("atlas_plate_${plate.indexNumber}"),
        onClick = onClick,
        borderColor = plate.category.accentColor.copy(alpha = 0.25f),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.18f),
            ) {
                AtlasDiagramCanvas(
                    plate = plate,
                    stage = 3,
                    isThumbnail = true,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                ) {
                    Text(
                        text = "#${plate.indexNumber.toString().padStart(4, '0')}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = plate.category.accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                ) {
                    Text(
                        text = plate.japaneseTerm,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = plate.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = plate.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AtlasPlateViewerDialog(
    plate: AtlasPlate,
    positionLabel: String,
    hasPrevious: Boolean,
    hasNext: Boolean,
    isSpeaking: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSpeak: () -> Unit,
    onPractice: () -> Unit,
    onDismiss: () -> Unit,
) {
    var stage by remember(plate.id) { mutableIntStateOf(3) }
    var isAutoDrawing by remember(plate.id) { mutableStateOf(false) }
    var sweepTarget by remember(plate.id) { mutableFloatStateOf(1f) }
    var scale by remember(plate.id) { mutableFloatStateOf(1f) }
    var pan by remember(plate.id) { mutableStateOf(Offset.Zero) }
    val smartSteps = remember(plate.id) { plate.smartBreakdownSteps() }

    val drawProgress by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = tween(durationMillis = if (isAutoDrawing) 1050 else 180, easing = LinearEasing),
        label = "atlasDrawSweep",
    )

    // Real-time animated step-by-step playback: Stage 0 -> 1 -> 2 -> 3 with drafting pen sweep!
    LaunchedEffect(isAutoDrawing, plate.id) {
        if (!isAutoDrawing) {
            sweepTarget = 1f
            return@LaunchedEffect
        }
        for (s in 0..3) {
            stage = s
            sweepTarget = 0f
            delay(80L)
            sweepTarget = 1f
            delay(1300L)
        }
        isAutoDrawing = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Dialog Top Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = plate.category.accentColor,
                    ) {
                        Text(
                            text = "#${plate.indexNumber.toString().padStart(4, '0')} • ${plate.japaneseTerm}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = positionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                // Zoomable Animated Procedural Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.08f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFCF9F2))
                        .pointerInput(plate.id) {
                            detectTransformGestures { _, panChange, zoomChange, _ ->
                                val nextScale = (scale * zoomChange).coerceIn(1f, 3.5f)
                                scale = nextScale
                                pan = if (nextScale > 1f) pan + panChange else Offset.Zero
                            }
                        },
                ) {
                    AtlasDiagramCanvas(
                        plate = plate,
                        stage = stage,
                        isThumbnail = false,
                        drawProgress = if (isAutoDrawing) drawProgress else 1f,
                        modifier = Modifier.graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = pan.x,
                            translationY = pan.y,
                        ),
                    )
                    if (scale > 1.05f) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .clickable {
                                    scale = 1f
                                    pan = Offset.Zero
                                },
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                        ) {
                            Text(
                                text = "إعادة الضبط",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                // Auto-Draw Animation Control
                OutlinedButton(
                    onClick = { isAutoDrawing = !isAutoDrawing },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("atlas_autodraw_button"),
                ) {
                    Icon(
                        imageVector = if (isAutoDrawing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = VermilionRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAutoDrawing) "إيقاف العرض المتحرك" else "شغّل رسم هذه اللوحة بالأنيميشن (خطوة بخطوة)",
                        color = VermilionRed,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                // 4-Stage Construction Scrubber
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    stageLabels.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = stage == idx,
                            onClick = {
                                isAutoDrawing = false
                                stage = idx
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = plate.category.accentColor,
                                selectedLabelColor = Color.White,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Title & Prev/Next Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(onClick = onPrevious, enabled = hasPrevious) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "اللوحة السابقة")
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = plate.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = plate.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onNext, enabled = hasNext) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "اللوحة التالية")
                    }
                }

                // Smart Interactive 4-Step Breakdown Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = VermilionRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = "الشرح الذكي خطوة بخطوة",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                        smartSteps.forEachIndexed { idx, stepText ->
                            val isActive = idx == stage
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isActive) plate.category.accentColor.copy(alpha = 0.16f) else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        isAutoDrawing = false
                                        stage = idx
                                    },
                            ) {
                                Text(
                                    text = stepText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                        Text("نصيحة المحترفين: ${plate.proTip}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VermilionRed.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, VermilionRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = VermilionRed, modifier = Modifier.size(18.dp))
                        Text("تجنّب هذا الخطأ: ${plate.commonMistake}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpeakButton(
                        isActive = isSpeaking,
                        label = "استمع للشرح",
                        onClick = onSpeak,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = onPractice,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تدرّب عليها", maxLines = 1)
                    }
                }
            }
        }
    }
}
