package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.SumiInk

/** Maps stored string keys safely to bundled manga tutorial drawable resources. */
fun resolveTutorialDrawable(key: String?): Int? = when (key) {
    "img_studio_hero" -> R.drawable.img_studio_hero
    "img_lesson_perspective" -> R.drawable.img_lesson_perspective
    "img_lesson_anatomy" -> R.drawable.img_lesson_anatomy
    "img_tutorial_eyes_expressions" -> R.drawable.img_tutorial_eyes_expressions
    "img_tutorial_body_action" -> R.drawable.img_tutorial_body_action
    "img_tutorial_hands_feet" -> R.drawable.img_tutorial_hands_feet
    "img_tutorial_hair_clothes" -> R.drawable.img_tutorial_hair_clothes
    "img_tutorial_panels_inking" -> R.drawable.img_tutorial_panels_inking
    "img_tutorial_lighting_shading" -> R.drawable.img_tutorial_lighting_shading
    "img_tutorial_head_angles" -> R.drawable.img_tutorial_head_angles
    "img_tutorial_line_control" -> R.drawable.img_tutorial_line_control
    "img_tutorial_persp_1pt_room" -> R.drawable.img_tutorial_persp_1pt_room
    "img_tutorial_persp_3pt_city" -> R.drawable.img_tutorial_persp_3pt_city
    "img_tutorial_clothing_shoes" -> R.drawable.img_tutorial_clothing_shoes
    else -> null
}

/**
 * Clickable illustrated manga plate card with subtle zoom indicator and caption.
 * Tapping opens [FullscreenPlateLightbox] so students can pinch-zoom and study linework up close.
 */
@Composable
fun TutorialPlateCard(
    imageRes: Int,
    caption: String,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 185.dp,
    onClick: () -> Unit,
) {
    MangaPanelCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("tutorial_plate_card"),
        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .background(Color(0xFFFAF6EE))
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SumiInk.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "تكبير اللوحة",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "تكبير",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

/**
 * Fullscreen pinch-to-zoom lightbox viewer for studying manga illustration plates closely.
 */
@Composable
fun FullscreenPlateLightbox(
    imageRes: Int,
    caption: String,
    onDismiss: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SumiInk.copy(alpha = 0.96f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 3.8f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                offset + pan
                            } else {
                                Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        },
                )
            }

            // Close button (48.dp touch target)
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .testTag("lightbox_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "إغلاق",
                    tint = Color.White,
                )
            }

            // Caption + zoom hint footer
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E1C26).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                    Text(
                        text = "استخدم إصبعيك للتكبير والتحريك لدراسة تفاصيل الخطوط والتظليل.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD6D0C4),
                    )
                }
            }
        }
    }
}
