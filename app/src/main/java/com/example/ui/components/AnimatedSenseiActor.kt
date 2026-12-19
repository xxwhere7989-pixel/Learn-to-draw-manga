package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.SumiInk
import com.example.ui.theme.VermilionRed
import kotlinx.coroutines.delay

enum class SenseiMood(val badge: String, val accent: Color) {
    IDLE("جاهز", DraftingBlue),
    TALKING("يشرح الآن", VermilionRed),
    POINTING("ركّز هنا!", VermilionRed),
    EXCITED("ممتاز!", JadeSuccess),
    THINKING("يفكّر...", DraftingBlue),
}

private val senseiTapLines = listOf(
    "رائع! استمر في التمرّن اليومي، فخطك يصبح أقوى كل يوم!",
    "نصيحة سريعة: ارسم الخطوط الطويلة من حركة الكتف لا من أصابعك.",
    "هل جرّبت قلب المرآة في لوحة جي بين؟ هي أسرع طريقة لاكتشاف ميلان الوجه!",
    "لا تخف من الأخطاء في المسودة الزرقاء؛ المحترفون يعيدونها ثلاث مرات قبل التحبير!",
    "كل مانجاكا عظيم بدأ برسمة بسيطة مثلك تماماً. واصل!",
)

/**
 * Interactive animated Sensei Ren mentor presenter with:
 * - Natural breathing bob & tilt animation
 * - Animated speaking soundwave halo & live lip-sync indicator badge
 * - Mood-colored manga focus sparkles (TALKING, POINTING, EXCITED, THINKING)
 * - Tap-to-interact bounce + encouraging studio voice line
 */
@Composable
fun AnimatedSenseiActor(
    isSpeaking: Boolean,
    mood: SenseiMood = if (isSpeaking) SenseiMood.TALKING else SenseiMood.IDLE,
    size: Dp = 74.dp,
    showMoodChip: Boolean = false,
    onInteractSpeak: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var tapBounce by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(tapBounce) {
        if (tapBounce) {
            delay(420L)
            tapBounce = false
        }
    }

    val scaleBounce by animateFloatAsState(
        targetValue = if (tapBounce) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "senseiBounce",
    )

    val inf = rememberInfiniteTransition(label = "senseiLife")
    val breathBob by inf.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 480 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val tiltDeg by inf.animateFloat(
        initialValue = if (isSpeaking) -3.5f else -1.1f,
        targetValue = if (isSpeaking) 3.5f else 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 560 else 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt",
    )
    val haloPulse by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo",
    )
    val lipBar1 by inf.animateFloat(
        initialValue = 4f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(240), RepeatMode.Reverse),
        label = "lip1",
    )
    val lipBar2 by inf.animateFloat(
        initialValue = 14f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(190), RepeatMode.Reverse),
        label = "lip2",
    )
    val lipBar3 by inf.animateFloat(
        initialValue = 6f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(280), RepeatMode.Reverse),
        label = "lip3",
    )

    val ringColor = if (isSpeaking) VermilionRed else mood.accent

    Box(
        modifier = modifier
            .clickable(enabled = onInteractSpeak != null) {
                tapBounce = true
                val line = senseiTapLines[tapCount % senseiTapLines.size]
                tapCount += 1
                onInteractSpeak?.invoke(line)
            }
            .testTag("animated_sensei_actor"),
        contentAlignment = Alignment.Center,
    ) {
        // Animated manga energy/soundwave ring behind avatar
        Canvas(modifier = Modifier.size(size + 18.dp)) {
            val r = (this.size.minDimension / 2f) - 2f
            if (isSpeaking || tapBounce || mood == SenseiMood.EXCITED) {
                drawCircle(
                    color = ringColor.copy(alpha = haloPulse * 0.35f),
                    radius = r,
                    style = Stroke(width = 4f),
                )
                // Action speed ticks orbiting Sensei
                val ticks = 8
                for (i in 0 until ticks) {
                    val angle = (i.toFloat() / ticks) * Math.PI * 2.0 + (haloPulse * 0.25)
                    val inner = r - 6f
                    val outer = r + 2f + (if (i % 2 == 0) 4f * haloPulse else 0f)
                    drawLine(
                        color = ringColor.copy(alpha = haloPulse * 0.75f),
                        start = Offset(center.x + (Math.cos(angle) * inner).toFloat(), center.y + (Math.sin(angle) * inner).toFloat()),
                        end = Offset(center.x + (Math.cos(angle) * outer).toFloat(), center.y + (Math.sin(angle) * outer).toFloat()),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        // Animated living avatar
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    translationY = breathBob
                    rotationZ = tiltDeg
                    scaleX = scaleBounce
                    scaleY = scaleBounce
                }
                .clip(CircleShape)
                .border(
                    width = if (isSpeaking) 3.dp else 2.dp,
                    color = ringColor,
                    shape = CircleShape,
                ),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sensei_avatar),
                contentDescription = stringResource(R.string.sensei_avatar_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Live talking equalizer pill at bottom edge of Sensei when speaking
        if (isSpeaking) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SumiInk)
                    .border(1.dp, VermilionRed, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(lipBar1, lipBar2, lipBar3).forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(h.dp.coerceIn(4.dp, 14.dp))
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
        } else if (showMoodChip) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ringColor,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 6.dp),
            ) {
                Text(
                    text = mood.badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}
