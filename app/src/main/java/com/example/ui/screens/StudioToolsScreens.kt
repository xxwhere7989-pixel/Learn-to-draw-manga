package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.DifficultyChip
import com.example.ui.components.HankoBadge
import com.example.ui.components.MangaPanelCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SpeakButton
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import com.example.ui.theme.WashiCream
import kotlin.random.Random

private data class PromptCategory(
    val key: String,
    val title: String,
    val options: List<String>,
)

private val promptCategories = listOf(
    PromptCategory(
        "archetype",
        "الشخصية",
        listOf("ساموراي شاب", "ساحرة متدربة", "مخترعة سايبربانك", "حارس مدرسة غامض", "رامي سهام جليدي", "مقاتلة شوارع"),
    ),
    PromptCategory(
        "mood",
        "التعبير والمشاعر",
        listOf("ابتسامة ثقة متحدية", "صدمة بعيون متسعة", "غضب حاد مع ظل فوق العين", "حزن هادئ ومطر خفيف", "تركيز قتالي بارد"),
    ),
    PromptCategory(
        "camera",
        "زاوية الكاميرا",
        listOf("Aori — من الأسفل لإظهار الهيبة", "Fukan — من الأعلى فوق المدينة", "زاوية مائلة Dutch Angle للتوتر", "لقطة قريبة للعيون Close-up", "زاوية 3/4 كلاسيكية"),
    ),
    PromptCategory(
        "lighting",
        "الإضاءة والتظليل",
        listOf("ضوء حواف Rim Light ليلي", "ظل Beta قاسٍ من جانب واحد", "إضاءة سفلية مرعبة", "شمس غروب مع تدرّج سكرينتون", "شرارات وانفجار مضيء من الأمام"),
    ),
    PromptCategory(
        "setting",
        "الخلفية",
        listOf("سطح مدرسة يابانية وقت الغروب", "زقاق طوكيو ممطر بلافتات نيون", "معبد قديم وسط أوراق متطايرة", "قطار مسائي فارغ", "أطلال قصر تحت قمر مكتمل"),
    ),
)

@Composable
fun PromptForgeScreen(
    onPracticePrompt: (String) -> Unit,
    onAskSenseiPrompt: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val selectedIndices = remember {
        mutableStateMapOf<String, Int>().apply {
            promptCategories.forEach { put(it.key, Random.nextInt(it.options.size)) }
        }
    }
    val lockedKeys = remember { mutableStateMapOf<String, Boolean>() }

    fun rerollAll() {
        promptCategories.forEach { cat ->
            if (lockedKeys[cat.key] != true) {
                selectedIndices[cat.key] = Random.nextInt(cat.options.size)
            }
        }
    }

    val fullBrief = promptCategories.joinToString(" • ") { cat ->
        "${cat.title}: ${cat.options[selectedIndices[cat.key] ?: 0]}"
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("prompt_forge_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مصنع الشخصيات والمشاهد",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "اقفل العنصر الذي أعجبك وولّد باقي المشهد فوراً",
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(promptCategories, key = { it.key }) { cat ->
                    val isLocked = lockedKeys[cat.key] == true
                    val value = cat.options[selectedIndices[cat.key] ?: 0]
                    MangaPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (isLocked) VermilionRed.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isLocked) VermilionRed else DraftingBlue,
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (!isLocked) {
                                        selectedIndices[cat.key] = ((selectedIndices[cat.key] ?: 0) + 1) % cat.options.size
                                    }
                                },
                                enabled = !isLocked,
                            ) {
                                Icon(Icons.Rounded.Casino, contentDescription = "تبديل")
                            }
                            IconButton(
                                onClick = { lockedKeys[cat.key] = !isLocked },
                                modifier = Modifier.testTag("lock_${cat.key}_button"),
                            ) {
                                Icon(
                                    imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = if (isLocked) "فك القفل" else "تثبيت",
                                    tint = if (isLocked) VermilionRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = ::rerollAll,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("prompt_reroll_all_button"),
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ولّد فكرة مشهد جديدة", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { onPracticePrompt(fullBrief) },
                            colors = ButtonDefaults.buttonColors(containerColor = VermilionRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("prompt_draw_now_button"),
                        ) {
                            Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ارسمها الآن")
                        }
                        OutlinedButton(
                            onClick = {
                                onAskSenseiPrompt("كيف أرسم هذا المشهد باحترافية؟ $fullBrief")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("prompt_ask_sensei_button"),
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اسأل السينسي")
                        }
                    }
                }
            }
        }
    }
}

private data class MangakaToolInfo(
    val name: String,
    val badge: String,
    val role: String,
    val bestFor: String,
)

private val mangaToolsList = listOf(
    MangakaToolInfo(
        "قلم G-Pen (Gペン)",
        "الأشهر",
        "ريشة مرنة تعطي تبايناً واسعاً بين الخط الرفيع والسميك حسب الضغط.",
        "خطوط الشخصيات الرئيسية، الشونين، والمشاهد القتالية.",
    ),
    MangakaToolInfo(
        "قلم Maru-Pen (丸ペン)",
        "تفاصيل",
        "ريشة دائرية فائقة الدقة لإنتاج خطوط شعرية ثابتة ورقيقة جداً.",
        "تفاصيل العيون، خصل الشعر الدقيقة، والهاشينغ.",
    ),
    MangakaToolInfo(
        "قلم Kabura-Pen (カブラペン)",
        "ثابت",
        "ريشة صلبة تعطي خطاً موحّداً ومنتظماً دون تغيّر كبير مع الضغط.",
        "الخلفيات المعمارية، المباني، والبانلز الهندسية.",
    ),
    MangakaToolInfo(
        "قلم رصاص أزرق (Non-Photo Blue)",
        "مسودة",
        "لا يظهر عند المسح الضوئي الأبيض والأسود، ما يسمح بالتحبير فوقه مباشرة.",
        "التخطيط الأولي لـ لوميس والمنظور قبل التحبير.",
    ),
    MangakaToolInfo(
        "فرشاة حبر Fude (筆ペン)",
        "سواد",
        "تغطية سريعة لمساحات الظلام الحادة (Beta) وخطوط السرعة القوية.",
        "الشعر الأسود، الظلال الدرامية، وتأثيرات الحبر المتناثر.",
    ),
)

private data class JapaneseTerm(
    val romaji: String,
    val kanji: String,
    val meaning: String,
)

private val studioGlossary = listOf(
    JapaneseTerm("Name", "ネーム", "المسودة السريعة لتخطيط صفحات المانجا والحوارات قبل الرسم الفعلي."),
    JapaneseTerm("Koma", "コマ", "الإطار أو المربع الواحد (البانل) داخل صفحة المانجا."),
    JapaneseTerm("Aori", "アオリ", "زاوية كاميرا من الأسفل للأعلى لإعطاء الشخصية مهابة وقوة ضخمة."),
    JapaneseTerm("Fukan", "俯瞰", "زاوية كاميرا من الأعلى للأسفل لعرض الموقع أو إظهار الضعف والعزلة."),
    JapaneseTerm("Beta", "ベタ", "تعبئة مساحات كبيرة بالحبر الأسود الخالص لتعزيز التباين الدرامي."),
    JapaneseTerm("Kakeami", "カケアミ", "تظليل متقاطع يدوي بالريشة لإنتاج تدرجات رمادية غنية."),
    JapaneseTerm("Shuchu-sen", "集中線", "خطوط تركيز متجهة نحو نقطة واحدة لإبراز الصدمة أو ذروة الحركة."),
    JapaneseTerm("Fukidashi", "吹き出し", "فقاعة الحوار؛ شكلها وحجمها يعكسان نبرة الصوت (همس، صراخ، تفكير)."),
    JapaneseTerm("Tonbo", "トンボ", "علامات القص والتسجيل في زوايا ورقة B4 اليابانية للطباعة الاحترافية."),
)

@Composable
fun ProGuideScreen(
    isSpeaking: Boolean,
    activeUtteranceTag: String?,
    onSpeakText: (String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الأدوات", "ورقة B4", "القاموس")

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
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pro_guide_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "دليل المانجاكا المحترف",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "كل ما يحتاجه المبتدئ والرسام في استوديو طوكيو",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            SectionHeaderRow(title = "أدوات التحبير والتخطيط الأساسية")
                        }
                        items(mangaToolsList) { tool ->
                            MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = tool.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.weight(1f),
                                        )
                                        DifficultyChip(label = tool.badge, accentColor = DraftingBlue)
                                    }
                                    Text(
                                        text = tool.role,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "الأفضل لـ: ${tool.bestFor}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = JadeSuccess,
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            SectionHeaderRow(title = "مخطط صفحة المانجا اليابانية B4")
                        }
                        item {
                            MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(270.dp)
                                            .background(WashiCream),
                                    ) {
                                        val w = size.width
                                        val h = size.height
                                        val sheetW = h * 0.72f
                                        val sx = (w - sheetW) / 2f
                                        val sy = 14f
                                        val sh = h - 28f

                                        // Full B4 Paper (257 x 364 mm)
                                        drawRect(Color.White, Offset(sx, sy), Size(sheetW, sh))
                                        drawRect(SumiInk, Offset(sx, sy), Size(sheetW, sh), style = Stroke(2.5f))
                                        // Bleed area (220 x 310 mm)
                                        val bx = sx + sheetW * 0.08f
                                        val by = sy + sh * 0.07f
                                        val bw = sheetW * 0.84f
                                        val bh = sh * 0.86f
                                        drawRect(
                                            DraftingBlue.copy(alpha = 0.08f),
                                            Offset(bx, by),
                                            Size(bw, bh),
                                        )
                                        drawRect(
                                            DraftingBlue,
                                            Offset(bx, by),
                                            Size(bw, bh),
                                            style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))),
                                        )
                                        // Live Safe Frame (180 x 270 mm)
                                        val lx = sx + sheetW * 0.16f
                                        val ly = sy + sh * 0.14f
                                        val lw = sheetW * 0.68f
                                        val lh = sh * 0.72f
                                        drawRect(
                                            VermilionRed.copy(alpha = 0.08f),
                                            Offset(lx, ly),
                                            Size(lw, lh),
                                        )
                                        drawRect(
                                            VermilionRed,
                                            Offset(lx, ly),
                                            Size(lw, lh),
                                            style = Stroke(2.8f),
                                        )
                                    }
                                    Text(
                                        text = "• الإطار الأسود الخارجي: مقاس ورقة B4 الكامل (257 × 364 ملم).",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "• الخط الأزرق المتقطع: منطقة النزف Bleed للرسوم التي تصل لحافة الصفحة (220 × 310 ملم).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DraftingBlue,
                                    )
                                    Text(
                                        text = "• الإطار الأحمر الداخلي: المنطقة الآمنة Live Frame للحوارات والملامح المهمة (180 × 270 ملم).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VermilionRed,
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            SectionHeaderRow(title = "مصطلحات استوديوهات المانجا اليابانية")
                        }
                        items(studioGlossary) { term ->
                            MangaPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        HankoBadge(
                                            label = term.kanji.take(2),
                                            containerColor = SumiInk,
                                            size = 40.dp,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${term.romaji}  •  ${term.kanji}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            )
                                            Text(
                                                text = term.meaning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    SpeakButton(
                                        isActive = isSpeaking && activeUtteranceTag == "gloss_${term.romaji}",
                                        label = "استمع للشرح",
                                        onClick = { onSpeakText("${term.romaji}. ${term.meaning}", "gloss_${term.romaji}") },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
