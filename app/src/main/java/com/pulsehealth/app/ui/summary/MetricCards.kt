package com.pulsehealth.app.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.SleepPurple
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.ui.theme.WaterBlue

private val StepsSampleBars = listOf(.25f, .4f, .33f, .7f, .5f, .86f, .65f, .48f, .72f, .55f, .9f, .61f, 1f)
private val HeartSampleSparkline = listOf(.25f, .35f, .28f, .52f, .39f, .34f, .66f, .45f, .58f, .4f, .5f, .7f, .61f, .76f)
private val SleepSampleBlocks = listOf(0.65f, 0.42f, 0.8f, 0.55f, 0.88f, 0.7f, 0.38f, 0.74f, 0.58f)

@Composable
fun StepsCard(metrics: DashboardMetrics, onClick: () -> Unit) {
    val locale = LocalLocale.current.platformLocale
    val steps = metrics.steps
    val stepsText = remember(steps, locale) { steps?.let { String.format(locale, "%,d", it) } }
    val goalText = remember(metrics.stepGoal, locale) { String.format(locale, "%,d", metrics.stepGoal) }
    val description = if (stepsText != null) {
        "Steps: $stepsText of $goalText steps goal"
    } else {
        "Steps: No steps recorded"
    }
    MetricCard("Steps", Icons.AutoMirrored.Filled.DirectionsRun, WarmOrange, onClick, description) {
        if (stepsText != null) {
            Text(stepsText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("of $goalText steps", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            MiniBars(WarmOrange, StepsSampleBars)
        } else {
            Text("—", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Muted)
            Text("No steps recorded", color = Muted, fontSize = 11.sp)
            EmptyMetricPlaceholder()
        }
    }
}

@Composable
fun HeartCard(metrics: DashboardMetrics, onClick: () -> Unit) {
    val hr = metrics.heartRate
    val description = if (hr != null) {
        "Heart rate: $hr bpm resting"
    } else {
        "Heart rate: No reading available"
    }
    MetricCard("Heart rate", Icons.Default.Favorite, PulsePink, onClick, description) {
        if (hr != null) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$hr", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(" bpm", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
            }
            Text("Resting", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            Sparkline(PulsePink, HeartSampleSparkline)
        } else {
            Text("—", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Muted)
            Text("No reading available", color = Muted, fontSize = 11.sp)
            EmptyMetricPlaceholder()
        }
    }
}

@Composable
fun SleepCard(metrics: DashboardMetrics, onClick: () -> Unit) {
    val sleep = metrics.sleepMinutes
    val description = if (sleep != null) {
        "Sleep: ${sleep / 60} hours ${sleep % 60} minutes"
    } else {
        "Sleep: No sleep recorded"
    }
    MetricCard("Sleep", Icons.Default.NightsStay, SleepPurple, onClick, description) {
        if (sleep != null) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${sleep / 60}", fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(" hr ", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp), maxLines = 1)
                Text("${sleep % 60}", fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(" min", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 3.dp), maxLines = 1)
            }
            Text("Sleep duration", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            SleepBlocks()
        } else {
            Text("—", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Muted)
            Text("No sleep recorded", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            EmptyMetricPlaceholder()
        }
    }
}

@Composable
fun WaterCard(metrics: DashboardMetrics, onAdd: () -> Unit, onClick: () -> Unit) {
    val locale = LocalLocale.current.platformLocale
    val waterValueText = remember(metrics.waterLiters, locale) { String.format(locale, "%.1f", metrics.waterLiters) }
    val waterGoalText = remember(metrics.waterGoalLiters, locale) { String.format(locale, "%.1f", metrics.waterGoalLiters) }
    val description = "Water: $waterValueText of ${metrics.waterGoalLiters.toInt()} liters daily goal"
    val targetProgress = (metrics.waterLiters / metrics.waterGoalLiters.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
    val progressState = animateFloatAsState(targetProgress, label = "water")
    val trackColor = WaterBlue.copy(alpha = 0.15f)

    MetricCard("Water", Icons.Default.LocalDrink, WaterBlue, onClick, description) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(waterValueText, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(" L", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp), maxLines = 1)
        }
        Text("of $waterGoalText L goal", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = radius
                )
                val fillWidth = size.width * progressState.value
                if (fillWidth > 0f) {
                    drawRoundRect(
                        color = WaterBlue,
                        size = Size(fillWidth, size.height),
                        cornerRadius = radius
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = onAdd,
                modifier = Modifier
                    .size(36.dp)
                    .semantics { contentDescription = "Quick add 250 milliliters of water" }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(WaterBlue.copy(alpha = 0.12f))
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = WaterBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    cardDescription: String = "$title card",
    content: @Composable ColumnScope.() -> Unit
) {
    HealthCard(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 132.dp)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = cardDescription
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                title,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun EmptyMetricPlaceholder() {
    val barColor = Muted.copy(alpha = 0.2f)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(top = 10.dp)
    ) {
        val count = 7
        val gap = 4.dp.toPx()
        val barWidth = (size.width - gap * (count - 1)) / count
        val barHeight = 3.dp.toPx()
        val y = (size.height - barHeight) / 2f
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        for (i in 0 until count) {
            drawRoundRect(
                color = barColor,
                topLeft = Offset(i * (barWidth + gap), y),
                size = Size(barWidth, barHeight),
                cornerRadius = radius
            )
        }
    }
}

@Composable
fun MiniBars(color: Color, values: List<Float>) {
    val mutedColor = color.copy(alpha = 0.35f)
    val activeColor = color.copy(alpha = 0.95f)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(top = 6.dp)
    ) {
        if (values.isEmpty()) return@Canvas
        val gap = 2.dp.toPx()
        val barWidth = (size.width - gap * (values.size - 1)) / values.size
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val lastActiveThreshold = values.lastIndex - 3
        values.forEachIndexed { i, value ->
            val h = size.height * value.coerceIn(0.1f, 1.0f)
            drawRoundRect(
                color = if (i > lastActiveThreshold) activeColor else mutedColor,
                topLeft = Offset(i * (barWidth + gap), size.height - h),
                size = Size(barWidth, h),
                cornerRadius = radius
            )
        }
    }
}

@Composable
fun Sparkline(color: Color, values: List<Float>) {
    Canvas(Modifier.fillMaxWidth().height(32.dp).padding(top = 8.dp)) {
        if (values.size < 2) return@Canvas
        val step = size.width / (values.size - 1)
        for (i in 0 until values.size - 1) {
            val x1 = i * step
            val x2 = (i + 1) * step
            val y1 = size.height * (1f - values[i])
            val y2 = size.height * (1f - values[i + 1])
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = 2f)
        }
    }
}

@Composable
fun SleepBlocks() {
    val blockColor = SleepPurple.copy(alpha = 0.65f)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .padding(top = 6.dp)
    ) {
        val gap = 2.5.dp.toPx()
        val barWidth = (size.width - gap * (SleepSampleBlocks.size - 1)) / SleepSampleBlocks.size
        val maxBlockHeight = 24.dp.toPx()
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        SleepSampleBlocks.forEachIndexed { i, value ->
            val h = maxBlockHeight * value
            drawRoundRect(
                color = blockColor,
                topLeft = Offset(i * (barWidth + gap), (size.height - h) / 2f),
                size = Size(barWidth, h),
                cornerRadius = radius
            )
        }
    }
}
