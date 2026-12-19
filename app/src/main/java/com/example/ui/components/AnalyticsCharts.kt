package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PracticeLogEntity
import com.example.model.SkillScores
import com.example.ui.theme.DraftingBlue
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.VermilionRed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom 5-axis Mangaka Skill Radar Chart plotting real average critique scores:
 * Proportions, Perspective, Line Quality, Dynamics, and Shading.
 */
@Composable
fun SkillRadarChart(
    skills: SkillScores,
    modifier: Modifier = Modifier,
) {
    val values = listOf(
        "النسب" to skills.proportions.coerceIn(0, 100),
        "المنظور" to skills.perspective.coerceIn(0, 100),
        "جودة الخط" to skills.lineQuality.coerceIn(0, 100),
        "الحركة" to skills.dynamics.coerceIn(0, 100),
        "التظليل" to skills.shading.coerceIn(0, 100),
    )

    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val fillColor = VermilionRed.copy(alpha = 0.24f)
    val strokeColor = VermilionRed
    val axisColor = DraftingBlue.copy(alpha = 0.4f)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(185.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = minOf(size.width, size.height) * 0.44f
                val sides = 5

                fun pointAt(index: Int, radius: Float): Offset {
                    val angle = (-PI / 2.0) + (index.toDouble() / sides) * 2.0 * PI
                    return Offset(
                        x = cx + (cos(angle) * radius).toFloat(),
                        y = cy + (sin(angle) * radius).toFloat(),
                    )
                }

                // Concentric pentagonal grid rings (25%, 50%, 75%, 100%)
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { level ->
                    val ring = Path().apply {
                        for (i in 0 until sides) {
                            val pt = pointAt(i, maxR * level)
                            if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(ring, color = gridColor, style = Stroke(width = 1.6f))
                }

                // Axis spokes
                for (i in 0 until sides) {
                    drawLine(axisColor, Offset(cx, cy), pointAt(i, maxR), strokeWidth = 1.4f)
                }

                // Filled Skill Polygon
                val poly = Path().apply {
                    values.forEachIndexed { idx, (_, score) ->
                        val r = maxR * (score.coerceAtLeast(8) / 100f)
                        val pt = pointAt(idx, r)
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                    close()
                }
                drawPath(poly, color = fillColor)
                drawPath(poly, color = strokeColor, style = Stroke(width = 3.2f))

                // Data vertices
                values.forEachIndexed { idx, (_, score) ->
                    val r = maxR * (score.coerceAtLeast(8) / 100f)
                    val pt = pointAt(idx, r)
                    drawCircle(color = Color.White, radius = 6.5f, center = pt)
                    drawCircle(color = strokeColor, radius = 4.5f, center = pt)
                }
            }
        }

        // Crisp legend row with live numeric scores
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            values.forEach { (label, score) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$score%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (score >= 75) JadeSuccess else VermilionRed,
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * 7-day persisted studio training activity heatmap built from Room practice_logs.
 */
@Composable
fun WeeklyActivityHeatmap(
    logs: List<PracticeLogEntity>,
    modifier: Modifier = Modifier,
) {
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("EEE", Locale("ar"))

    val minutesByDate = logs.groupBy { it.dateKey }.mapValues { entry ->
        entry.value.sumOf { it.minutesSpent }
    }

    val last7Days = (6 downTo 0).map { offset ->
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -offset)
        val key = keyFmt.format(cal.time)
        Triple(dayFmt.format(cal.time), key, minutesByDate[key] ?: 0)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        last7Days.forEach { (dayLabel, _, mins) ->
            val cellColor = when {
                mins >= 40 -> VermilionRed
                mins >= 20 -> VermilionRed.copy(alpha = 0.65f)
                mins > 0 -> VermilionRed.copy(alpha = 0.30f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(cellColor)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (mins > 0) "${mins}د" else "-",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (mins >= 20) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Calculates real consecutive daily streak from Room practice logs. */
fun calculateStreakDays(logs: List<PracticeLogEntity>): Int {
    if (logs.isEmpty()) return 0
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val activeDates = logs.map { it.dateKey }.toSet()
    val cal = Calendar.getInstance()
    var streak = 0
    while (streak < 365) {
        val key = keyFmt.format(cal.time)
        if (activeDates.contains(key)) {
            streak += 1
            cal.add(Calendar.DAY_OF_YEAR, -1)
        } else if (streak == 0) {
            // Allow continuing streak if user trained yesterday and hasn't logged today yet
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yKey = keyFmt.format(cal.time)
            if (activeDates.contains(yKey)) {
                streak += 1
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        } else {
            break
        }
    }
    return streak
}
