package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CritiqueIssue
import com.example.model.IssueSeverity
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.VermilionRed
import java.io.File

/**
 * Displays the student's uploaded manga drawing with toggleable numbered error pins
 * and an educational Rule-of-Thirds / center-axis proportion overlay grid.
 */
@Composable
fun CritiqueAnnotationImage(
    imagePath: String,
    issues: List<CritiqueIssue>,
    selectedIssueIndex: Int?,
    showPins: Boolean,
    showProportionGrid: Boolean,
    onPinSelected: (Int) -> Unit,
    onTogglePins: () -> Unit,
    onToggleGrid: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MangaPanelCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val widthDp = maxWidth
            val heightDp = maxHeight

            AsyncImage(
                model = File(imagePath),
                contentDescription = stringResource(R.string.upload_drawing_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Optional proportion & rule-of-thirds overlay
            if (showProportionGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val blue = DraftingBlue.copy(alpha = 0.72f)
                    // Rule of thirds
                    drawLine(blue, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 2.5f)
                    drawLine(blue, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 2.5f)
                    drawLine(blue, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 2.5f)
                    drawLine(blue, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 2.5f)
                    // Center axis cross
                    drawLine(VermilionRed.copy(alpha = 0.65f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 2f)
                    drawLine(VermilionRed.copy(alpha = 0.65f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 2f)
                }
            }

            // Numbered AI mistake pins plotted with 48.dp interactive touch targets
            if (showPins) {
                issues.forEach { issue ->
                    val isSelected = selectedIssueIndex == issue.index
                    val pinColor = when (issue.severity) {
                        IssueSeverity.HIGH -> VermilionRed
                        IssueSeverity.MEDIUM -> Color(0xFFD9820B)
                        IssueSeverity.LOW -> DraftingBlue
                    }
                    val visualSize by animateDpAsState(
                        targetValue = if (isSelected) 34.dp else 28.dp,
                        label = "pinSize",
                    )

                    val offsetX = (widthDp * issue.xFraction) - 24.dp
                    val offsetY = (heightDp * issue.yFraction) - 24.dp

                    Box(
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onPinSelected(issue.index) }
                            .testTag("error_pin_${issue.index}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(visualSize)
                                .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(pinColor)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) Color.White else pinColor,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = Color.White,
                                ),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = issue.index.toString(),
                                        color = if (isSelected) pinColor else Color.White,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlay control bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OverlayToggleChip(
                active = showPins,
                label = "علامات الأخطاء",
                icon = Icons.Rounded.Place,
                onClick = onTogglePins,
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_error_pins"),
            )
            OverlayToggleChip(
                active = showProportionGrid,
                label = "شبكة النسب",
                icon = Icons.Rounded.GridOn,
                onClick = onToggleGrid,
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_proportion_grid"),
            )
        }
    }
}

@Composable
private fun OverlayToggleChip(
    active: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f) else Color.Transparent,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                modifier = Modifier.padding(start = 6.dp),
                maxLines = 1,
            )
        }
    }
}
