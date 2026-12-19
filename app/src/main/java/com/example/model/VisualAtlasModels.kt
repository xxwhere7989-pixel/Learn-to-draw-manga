package com.example.model

import androidx.compose.ui.graphics.Color

enum class AtlasCategory(
    val arabicTitle: String,
    val shortLabel: String,
    val japaneseKanji: String,
    val accentColor: Color,
) {
    EYES("العيون والتعبيرات", "عيون", "目", Color(0xFFE03E2D)),
    HEADS("الرأس والزوايا", "رأس", "頭", Color(0xFF1F5FA8)),
    HANDS("الأيدي والإيماءات", "أيدي", "手", Color(0xFF0F766E)),
    POSES("الوضعيات والحركة", "وضعيات", "動", Color(0xFF7C3AED)),
    HAIR("الشعر والرياح", "شعر", "髪", Color(0xFFD97706)),
    CLOTHING("الملابس والطيات والأحذية", "ملابس", "衣", Color(0xFFBE185D)),
    PERSPECTIVE("المنظور والخلفيات", "منظور", "透", Color(0xFF2563EB)),
    LIGHTING("الإضاءة والظلال", "ظلال", "影", Color(0xFFB45309)),
    FX_ACTION("مؤثرات القتال والطاقة", "مؤثرات", "撃", Color(0xFFDC2626)),
    PANELS("البانلز وتكوين الصفحة", "بانلز", "割", Color(0xFF334155)),
}

data class AtlasPlate(
    val id: String,
    val indexNumber: Int, // 1..5140
    val category: AtlasCategory,
    val title: String,
    val subtitle: String,
    val japaneseTerm: String,
    val keywords: String,
    val explanation: String,
    val proTip: String,
    val commonMistake: String,
    val paramA: Int,
    val paramB: Int,
    val paramC: Int,
    val paramD: Int = 0,
) {
    /** Smart step-by-step geometric breakdown tailored to this plate's exact parameters. */
    fun smartBreakdownSteps(): List<String> = listOf(
        "المرحلة 1 (المسودة الزرقاء): ابنِ الكتلة الهندسية الأساسية لـ«$title» بخفة شديدة دون ضغط.",
        "المرحلة 2 (المحاور والنسب الحمراء): اضبط زاوية المحور ($subtitle) وتأكّد من توازن الكتل قبل أي تفصيل.",
        "المرحلة 3 (التحبير بقلم G-Pen): اسحب الخطوط من حركة الكتف بضربة واحدة واثقة، أسمك عند الانحناءات والظل.",
        "المرحلة 4 (الإنهاء الاحترافي): $proTip وتجنّب تماماً: $commonMistake",
    )
}

/**
 * Massive procedurally indexed Manga Visual Encyclopedia of 5,140 distinct parameterized plates
 * across 10 core drawing disciplines (plus 13 bundled high-res master plates = 5,153 total!).
 */
object MangaVisualAtlas {

    val allPlates: List<AtlasPlate> by lazy { buildAllPlates() }

    val totalCount: Int get() = allPlates.size

    const val MASTER_PLATES_COUNT = 13
    val grandTotalCount: Int get() = totalCount + MASTER_PLATES_COUNT

    fun countFor(category: AtlasCategory): Int =
        allPlates.count { it.category == category }

    fun categoryForDiagram(type: DiagramType): AtlasCategory = when (type) {
        DiagramType.MANGA_EYES -> AtlasCategory.EYES
        DiagramType.LOOMIS_HEAD -> AtlasCategory.HEADS
        DiagramType.BODY_PROPORTIONS, DiagramType.LINE_OF_ACTION -> AtlasCategory.POSES
        DiagramType.HAIR_FLOW -> AtlasCategory.HAIR
        DiagramType.CLOTHING_FOLDS -> AtlasCategory.CLOTHING
        DiagramType.ONE_POINT_PERSPECTIVE,
        DiagramType.TWO_POINT_PERSPECTIVE,
        DiagramType.THREE_POINT_PERSPECTIVE,
        DiagramType.BACKGROUNDS_INTERIOR -> AtlasCategory.PERSPECTIVE
        DiagramType.LINE_WEIGHT -> AtlasCategory.LIGHTING
        DiagramType.PANEL_LAYOUT -> AtlasCategory.PANELS
    }

    fun filter(category: AtlasCategory?, query: String): List<AtlasPlate> {
        val base = if (category == null) allPlates else allPlates.filter { it.category == category }
        val q = query.trim().lowercase().removePrefix("#")
        if (q.isEmpty()) return base
        return base.filter { plate ->
            plate.indexNumber.toString() == q ||
                plate.title.lowercase().contains(q) ||
                plate.subtitle.lowercase().contains(q) ||
                plate.japaneseTerm.lowercase().contains(q) ||
                plate.keywords.lowercase().contains(q) ||
                plate.category.arabicTitle.lowercase().contains(q)
        }
    }

    private fun buildAllPlates(): List<AtlasPlate> {
        val list = ArrayList<AtlasPlate>(5140)
        var counter = 1

        // 1. EYES & EXPRESSIONS: 12 x 6 x 4 x 2 = 576
        val eyeShapes = listOf(
            "شونين حادّ" to "少年鋭",
            "شوجو واسع" to "少女瞳",
            "سينين واقعي" to "青年眼",
            "تسوريمي مرتفعة" to "ツリ目",
            "تاريمي هادئة" to "タレ目",
            "تشيبي لطيف" to "チビ目",
            "غاضب ومشدود" to "怒り目",
            "باكي ولامع" to "涙目",
            "غامز مرح" to "ウインク",
            "مصدوم بؤبؤ صغير" to "驚き瞳",
            "نعسان نصف مغلق" to "ジト目",
            "بطل واثق" to "決意眼",
        )
        val eyeAngles = listOf("أمامي", "¾ يمين", "¾ يسار", "جانبي", "من أعلى", "من أسفل")
        val irisStyles = listOf("بريق نجمي", "حدقة حلقية", "تظليل علوي", "بؤبؤ قتالي مشع")
        val browMoods = listOf("حاجب طبيعي", "حاجب مشدود")
        eyeShapes.forEachIndexed { a, (shapeAr, jp) ->
            eyeAngles.forEachIndexed { b, angle ->
                irisStyles.forEachIndexed { c, iris ->
                    browMoods.forEachIndexed { d, brow ->
                        list += AtlasPlate(
                            id = "eye_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.EYES,
                            title = "عين $shapeAr ($angle)",
                            subtitle = "$iris • $brow",
                            japaneseTerm = jp,
                            keywords = "عين عيون eye eyes $shapeAr $angle $iris $brow تعبير نظرة رموش بؤبؤ",
                            explanation = "نبني كرة العين أولاً بخط أزرق لتحديد انحناء الجفن عند زاوية «$angle»، ثم نضرب الجفن العلوي بقلم جي بين سميك مع «$iris» و«$brow» لنقل المشاعر فوراً.",
                            proTip = "ثبّت اتجاه اللمعة البيضاء في العينين معاً واستخدم سماكة أكبر في زاوية الجفن الخارجية.",
                            commonMistake = "رسم العينين مسطّحتين دون التفافهما حول استدارة الجمجمة في زوايا ¾.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 2. HEADS & ANGLES (LOOMIS): 10 x 7 x 5 x 2 = 700
        val headTypes = listOf(
            "بطل شونين" to "主人公",
            "بطلة شوجو" to "ヒロイン",
            "رجل ناضج" to "成年男性",
            "طفل تشيبي" to "子供頭",
            "فك قوي" to "強顎",
            "وجه ثعلبي حاد" to "鋭顔",
            "شرير درامي" to "悪役顔",
            "وجه دائري" to "丸顔",
            "معلم حكيم" to "師匠顔",
            "شخصية غامضة" to "謎人物",
        )
        val yaws = listOf("-75° يسار", "-50° يسار", "-25° يسار", "0° أمامي", "+25° يمين", "+50° يمين", "+75° يمين")
        val pitches = listOf("Aori حاد", "سفلي خفيف", "مستوى العين", "علوي خفيف", "Fukan طائر")
        val guideModes = listOf("بدون شعر", "بمحور الغرة")
        headTypes.forEachIndexed { a, (typeAr, jp) ->
            yaws.forEachIndexed { b, yaw ->
                pitches.forEachIndexed { c, pitch ->
                    guideModes.forEachIndexed { d, gMode ->
                        list += AtlasPlate(
                            id = "head_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.HEADS,
                            title = "رأس $typeAr — $pitch",
                            subtitle = "دوران $yaw • $gMode",
                            japaneseTerm = jp,
                            keywords = "رأس وجه head loomis لوميس $typeAr $yaw $pitch $gMode aori fukan زاوية فك أذن",
                            explanation = "تطبيق لوميس الاحترافي لرأس «$typeAr» بدوران $yaw وميلان $pitch ($gMode). نقطع جانبَي الكرة ثم نلفّ محور المنتصف الأحمر لتحديد العين والأنف والذقن.",
                            proTip = "في زاوية Aori السفلية يظهر باطن الذقن وتنخفض الأذنان بصرياً أعلى خط الحاجب.",
                            commonMistake = "رسم خط العينين مستقيماً أفقياً بدل انحنائه حول الكرة ثلاثية الأبعاد.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 3. HANDS & GESTURES: 10 x 6 x 4 x 2 = 480
        val handPoses = listOf(
            "كف مفتوح" to "開手",
            "قبضة قتالية" to "拳",
            "إشارة إصبع" to "指差",
            "علامة النصر" to "ピース",
            "مسك القلم" to "ペン持",
            "مسك السيف" to "刀握",
            "يد ممتدّة للأمام" to "伸手",
            "راحة مسترخية" to "自然手",
            "إبهام للأعلى" to "親指",
            "قبض دقيق" to "摘む",
        )
        val handViews = listOf("راحة الكف", "ظهر الكف", "¾ إبهام", "¾ خنصر", "من أعلى", "منظور قريب")
        val handDetails = listOf("صناديق زرقاء", "مفاصل حمراء", "تحبير أساسي", "تفاصيل أظافر وظل")
        val handedness = listOf("يمين", "يسار")
        handPoses.forEachIndexed { a, (poseAr, jp) ->
            handViews.forEachIndexed { b, view ->
                handDetails.forEachIndexed { c, detail ->
                    handedness.forEachIndexed { d, side ->
                        list += AtlasPlate(
                            id = "hand_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.HANDS,
                            title = "يد $side: $poseAr",
                            subtitle = "$view • $detail",
                            japaneseTerm = jp,
                            keywords = "يد أصابع قبضة hand fingers $poseAr $view $detail $side تشريح مفاصل",
                            explanation = "نبني راحة اليد ($side) في وضع «$view» كصندوق مرن مقوّس، ثم نقسّم المفاصل الثلاثة لكل إصبع لتنفيذ حركة «$poseAr» بمستوى $detail.",
                            proTip = "تجمّع الأصابع الثلاثة الأخيرة يعطي قبضة أقوى وأكثر واقعية من فصلها بمسافات متساوية.",
                            commonMistake = "رسم الإبهام من نفس مستوى الأصابع الأربعة بدل قاعدته المثلثة الجانبية.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 4. POSES & ANATOMY: 12 x 7 x 3 x 2 = 504
        val poses = listOf(
            "وقفة Contrapposto" to "立姿",
            "بطل واثق" to "仁王立",
            "لكمة مستقيمة" to "正拳突",
            "ركلة عالية" to "上段蹴",
            "ركض سريع" to "全力走",
            "ضربة سيف" to "斬撃",
            "قفزة هوائية" to "跳躍",
            "جلوس متقاطع" to "座姿",
            "التفات للخلف" to "振返り",
            "دفاع قتالي" to "防御構",
            "هبوط منخفض" to "着地",
            "سقوط حر" to "落下",
        )
        val tilts = listOf("-18° مائل", "-10°", "0° متزن", "+10°", "+18° هجومي", "Aori سفلي", "Fukan علوي")
        val builds = listOf("شونين رياضي", "شوجو رشيق", "تشيبي ديناميكي")
        val props = listOf("بدون سلاح", "مع مسار طاقة")
        poses.forEachIndexed { a, (poseAr, jp) ->
            tilts.forEachIndexed { b, tilt ->
                builds.forEachIndexed { c, build ->
                    props.forEachIndexed { d, prop ->
                        list += AtlasPlate(
                            id = "pose_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.POSES,
                            title = "$poseAr — $build",
                            subtitle = "$tilt • $prop",
                            japaneseTerm = jp,
                            keywords = "جسم وضعية حركة قتال pose body anatomy action $poseAr $tilt $build $prop خط الحركة",
                            explanation = "ابدأ دائماً بخط الحركة الأحمر القوسي لالتقاط زخم «$poseAr»، ثم علّق صندوق القفص الصدري والحوض بنسبة $build وتحت زاوية «$tilt» ($prop).",
                            proTip = "تعاكس ميلان الكتفين مع ميلان الحوض (Contrapposto) يصنع توازناً سينمائياً فوراً.",
                            commonMistake = "وضع القدمين على نفس الخط الأفقي في اللقطات القتالية، مما يقتل الإحساس بالعمق.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 5. HAIR & WIND FLOW: 10 x 6 x 4 x 2 = 480
        val hairStyles = listOf(
            "شونين شوكي" to "ツンツン",
            "طويل ناعم" to "ロング",
            "بوب قصير" to "ボブ",
            "ذيلان جانبيان" to "ツインテ",
            "ذيل حصان عالٍ" to "ポニテ",
            "مموج شوجو" to "ウェーブ",
            "فوضوي طبيعي" to "くせ毛",
            "مسرح للخلف" to "オールバック",
            "ضفيرة" to "三つ編み",
            "وولف كت حديث" to "ウルフ",
        )
        val winds = listOf("ساكن", "نسيم يسار", "هبوب يمين", "عاصفة يمين", "تيار صاعد", "اندفاع قفز")
        val hairLevels = listOf("تاج الدوامة", "شرائط الكتل", "تحبير أساسي", "هالو ولمعان نهائي")
        val densities = listOf("كثافة خفيفة", "كثافة عالية")
        hairStyles.forEachIndexed { a, (styleAr, jp) ->
            winds.forEachIndexed { b, wind ->
                hairLevels.forEachIndexed { c, lvl ->
                    densities.forEachIndexed { d, den ->
                        list += AtlasPlate(
                            id = "hair_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.HAIR,
                            title = "شعر $styleAr ($wind)",
                            subtitle = "$lvl • $den",
                            japaneseTerm = jp,
                            keywords = "شعر خصل رياح hair flow $styleAr $wind $lvl $den هالو تاج",
                            explanation = "ينطلق شعر «$styleAr» من دوامة التاج أعلى الجمجمة (Tsumuji) وينساب بتأثير «$wind» بـ$den، ثم يُفصّل إلى مستوى «$lvl».",
                            proTip = "ارسم مسار الخصلة كشريط متّصل (S-Ribbon) قبل تقسيم أطرافه إلى شعيرات رفيعة.",
                            commonMistake = "لصق الشعر مباشرة على خط الجمجمة بدون مسافة حجم طبيعية فوق الرأس.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 6. CLOTHING FOLDS & FOOTWEAR (NEW!): 8 x 6 x 5 x 2 = 480
        val garments = listOf(
            "طية أنبوبية Pipe" to "筒シワ",
            "طية متعرجة Zigzag" to "稲妻皺",
            "طية منسدلة Drape" to "垂れ皺",
            "طية حلزونية Spiral" to "渦巻き",
            "كم جاكيت مثني" to "袖シワ",
            "تنورة مطوية" to "プリーツ",
            "حذاء سنيكر أنمي" to "靴描き",
            "حذاء قتالي Boots" to "ブーツ",
        )
        val tensions = listOf("ساكن عمودي", "شدّ يمين", "شدّ يسار", "انثناء 45°", "انثناء قوي", "تطاير رياح")
        val shadeSteps = listOf("نقطة الشدّ", "مسودة كتل", "خطوط الطيات", "ظل خفيف", "Beta نهائي")
        val fabrics = listOf("قماش خفيف", "قماش سميك/جلد")
        garments.forEachIndexed { a, (garmentAr, jp) ->
            tensions.forEachIndexed { b, tension ->
                shadeSteps.forEachIndexed { c, step ->
                    fabrics.forEachIndexed { d, fab ->
                        list += AtlasPlate(
                            id = "cloth_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.CLOTHING,
                            title = "$garmentAr — $tension",
                            subtitle = "$step • $fab",
                            japaneseTerm = jp,
                            keywords = "ملابس طيات حذاء أحذية boots sneakers folds cloth clothing $garmentAr $tension $fab",
                            explanation = "نثبّت أولاً نقاط التثبيت والشدّ الحمراء لـ«$garmentAr» تحت حالة «$tension»، ثم نبني ثقل «$fab» وصولاً إلى مرحلة $step.",
                            proTip = "الأقمشة السميكة والجلد تنتج طيات قليلة وعريضة، بينما القماش الخفيف ينتج طيات كثيرة وحادة.",
                            commonMistake = "توزيع خطوط الطيات بشكل عشوائي متماثل لا يرتبط بمفصل أو نقطة شدّ حقيقية.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 7. PERSPECTIVE & BACKGROUNDS: 8 x 6 x 5 x 2 = 480
        val scenes = listOf(
            "ممر مدرسة (1pt)" to "一点廊下",
            "غرفة نوم (1pt)" to "室内一点",
            "ناصية شارع (2pt)" to "二点街角",
            "مقهى ياباني (2pt)" to "二点喫茶",
            "أبراج سفلية Aori (3pt)" to "三点煽り",
            "زقاق علوي Fukan (3pt)" to "三点俯瞰",
            "عدسة عين السمكة (5pt)" to "魚眼透視",
            "سطح مدينة (2pt)" to "屋上背景",
        )
        val horizons = listOf("منخفض جداً", "منخفض", "منتصف", "مرتفع", "عالٍ جداً", "مائل درامي")
        val shifts = listOf("تمركز", "انحراف يمين", "انحراف يسار", "عمق مزدوج", "كادر ضيق")
        val gridModes = listOf("شبكة قياسية", "تقسيم X أقطار")
        scenes.forEachIndexed { a, (sceneAr, jp) ->
            horizons.forEachIndexed { b, horizon ->
                shifts.forEachIndexed { c, shift ->
                    gridModes.forEachIndexed { d, gMode ->
                        list += AtlasPlate(
                            id = "persp_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.PERSPECTIVE,
                            title = sceneAr,
                            subtitle = "أفق $horizon • $shift • $gMode",
                            japaneseTerm = jp,
                            keywords = "منظور خلفية غرفة شارع أبراج perspective background $sceneAr $horizon $shift aori fukan fisheye تلاشي",
                            explanation = "في تكوين «$sceneAr» نثبّت خط الأفق ($horizon) ثم نوجه كل الخطوط الموازية نحو نقاط التلاشي الحمراء بتوزيع «$shift» مع «$gMode».",
                            proTip = "استخدم تقاطع الأقطار (X-Method) لوضع النوافذ وأعمدة الإنارة بمسافات تتناقص رياضياً بدقة.",
                            commonMistake = "رسم الشخصيات بنفس ارتفاع خط الأفق دون مطابقة مستوى عين الكاميرا.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 8. LIGHTING, SHADING & SCREENTONE: 6 x 8 x 4 x 2 = 384
        val subjects = listOf(
            "كرة قياسية" to "球体影",
            "مكعب حاد" to "立方体",
            "أسطوانة" to "円柱影",
            "تمثال رأس" to "頭部光",
            "مخروط مثني" to "円錐衣",
            "زاوية غرفة" to "室角光",
        )
        val lightAngles = listOf(
            "أمامي علوي", "يمين 45°", "جانبي يمين", "خلفي يمين",
            "خلفي Rim", "خلفي يسار", "جانبي يسار", "يسار 45°",
        )
        val renderModes = listOf("Beta حبر أسود", "سكرينتون نقاط", "Kakeami تظليل", "تنقيط Stipple")
        val rimModes = listOf("بدون Rim Light", "مع حافة إضاءة Rim")
        subjects.forEachIndexed { a, (subjAr, jp) ->
            lightAngles.forEachIndexed { b, light ->
                renderModes.forEachIndexed { c, mode ->
                    rimModes.forEachIndexed { d, rim ->
                        list += AtlasPlate(
                            id = "light_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.LIGHTING,
                            title = "ظل $subjAr — $light",
                            subtitle = "$mode • $rim",
                            japaneseTerm = jp,
                            keywords = "ضوء ظل تظليل سكرينتون light shadow beta kakeami screentone $subjAr $light $mode",
                            explanation = "عند إسقاط إضاءة «$light» على «$subjAr» يتحدد خط فاصل الضوء والظل، ثم نُنفذ التدرج بأسلوب «$mode» مع خيار «$rim».",
                            proTip = "حافظ على وحدة اتجاه مصدر الضوء في كل كوما من نفس المشهد لتبدو الصفحة كفيلم سينمائي.",
                            commonMistake = "ملء الرسمة كلها بدرجات رمادي متقاربة تفقدها التباين الياباني القوي بين الأبيض والأسود.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 9. KINETIC FX & BATTLE EFFECTS (NEW!): 8 x 6 x 5 x 2 = 480
        val fxCatalog = listOf(
            "خطوط تركيز Shuchu-sen" to "集中線",
            "ضربة سيف قوسية" to "斬撃弧",
            "صاعقة برق" to "稲妻撃",
            "انفجار طاقة" to "爆発炎",
            "هالة سرعة" to "オーラ",
            "سحابة دخان" to "煙効果",
            "زجاج متناثر" to "破片飛",
            "موجة صدمة" to "衝撃波",
        )
        val intensities = listOf("هادئ", "متوسط", "قوي", "ذروة", "مضاعف", "درامي أقصى")
        val fxDirs = listOf("مركز", "يمين", "يسار", "أعلى", "مائل 45°")
        val contrastModes = listOf("أبيض على أسود", "أسود على أبيض")
        fxCatalog.forEachIndexed { a, (fxAr, jp) ->
            intensities.forEachIndexed { b, inten ->
                fxDirs.forEachIndexed { c, dir ->
                    contrastModes.forEachIndexed { d, contrast ->
                        list += AtlasPlate(
                            id = "fx_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.FX_ACTION,
                            title = "$fxAr ($inten)",
                            subtitle = "اتجاه $dir • $contrast",
                            japaneseTerm = jp,
                            keywords = "مؤثرات قتال طاقة انفجار برق سيف سرعة fx action speed lines $fxAr $inten $dir",
                            explanation = "نصمّم مؤثر «$fxAr» بقوة «$inten» متجهاً نحو «$dir» بتباين «$contrast» لتوجيه عين القارئ فوراً نحو نقطة التصادم.",
                            proTip = "اترك مركز التأثير أبيض ناصعاً (مساحة تنفّس) حتى تبرز الشخصية أو الضربة بوضوح خارق.",
                            commonMistake = "مدّ خطوط التركيز إلى منتصف وجه الشخصية، مما يربك القارئ ويخفي التعبير.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        // 10. PANELS & PAGE COMPOSITION: 12 x 6 x 4 x 2 = 576
        val layouts = listOf(
            "تقسيم رباعي قياسي" to "四コマ",
            "أكشن مائل" to "斜め割",
            "لقطة Splash كاملة" to "大ゴマ",
            "تشويق أفقي ضيق" to "細長割",
            "تحطم الذروة" to "激突割",
            "انتقال حرف L" to "L字割",
            "سقوط عمودي" to "縦長割",
            "مواجهة ثنائية" to "対決割",
            "مشهد صامت واسع" to "余白割",
            "تركيز حلزوني" to "集中割",
            "شريط فلاش باك" to "回想割",
            "توسيع ختامي" to "見開き",
        )
        val panelFx = listOf("Shuchu-sen", "سرعة أفقية", "انفجار", "سكرينتون", "صمت أبيض", "تظليل حاد")
        val pacing = listOf("كلاسيكي RTL", "إيقاف درامي", "قتال سريع", "مشهد عاطفي")
        val gutters = listOf("فاصل قياسي", "فاصل أسود فلاش باك")
        layouts.forEachIndexed { a, (layoutAr, jp) ->
            panelFx.forEachIndexed { b, fx ->
                pacing.forEachIndexed { c, pace ->
                    gutters.forEachIndexed { d, gut ->
                        list += AtlasPlate(
                            id = "panel_${a}_${b}_${c}_${d}",
                            indexNumber = counter++,
                            category = AtlasCategory.PANELS,
                            title = "صفحة: $layoutAr",
                            subtitle = "$fx • $pace • $gut",
                            japaneseTerm = jp,
                            keywords = "بانلز كوما صفحة تقسيم سرعة panel koma layout $layoutAr $fx $pace $gut",
                            explanation = "تخطيط «$layoutAr» يقود عين القارئ من اليمين لليسار بإيقاع «$pace» باستخدام مؤثر $fx وخلفية «$gut».",
                            proTip = "غيّر خلفية الفواصل (Gutters) إلى الأسود الكامل عند الانتقال إلى مشهد ذكريات أو فلاش باك.",
                            commonMistake = "جعل الفاصل العمودي أعرض من الفاصل الأفقي، مما يجعل القارئ يقرأ الصفحة بالخطأ من أعلى لأسفل.",
                            paramA = a, paramB = b, paramC = c, paramD = d,
                        )
                    }
                }
            }
        }

        return list
    }
}
