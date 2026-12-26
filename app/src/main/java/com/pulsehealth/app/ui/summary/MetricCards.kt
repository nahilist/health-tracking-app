package com.pulsehealth.app.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.SleepPurple
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.ui.theme.WaterBlue

@Composable
fun StepsCard(
    metrics: DashboardMetrics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    val steps = metrics.steps
    val stepsText = remember(steps, locale) { steps?.let { String.format(locale, "%,d", it) } }
    val goalText = remember(metrics.stepGoal, locale) { String.format(locale, "%,d", metrics.stepGoal) }
    val targetProgress = if (steps != null) {
        (steps.toFloat() / metrics.stepGoal.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(targetProgress, label = "stepsProgress")
    val description = if (stepsText != null) {
        "Steps: $stepsText of $goalText steps goal"
    } else {
        "Steps: No steps recorded"
    }

    MetricCard(
        title = "Steps",
        icon = Icons.AutoMirrored.Filled.DirectionsRun,
        color = WarmOrange,
        onClick = onClick,
        cardDescription = description,
        modifier = modifier
    ) {
        if (stepsText != null) {
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stepsText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = " / $goalText",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 2.dp),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = "—",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Muted,
                maxLines = 1
            )
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))
        SlimMetricProgressBar(color = WarmOrange, progress = progress)
    }
}

@Composable
fun WaterCard(
    metrics: DashboardMetrics,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit,
    onClick: () -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    val waterValueText = remember(metrics.waterLiters, locale) { String.format(locale, "%.1f", metrics.waterLiters) }
    val waterGoalText = remember(metrics.waterGoalLiters, locale) { String.format(locale, "%.1f", metrics.waterGoalLiters) }
    val description = "Water: $waterValueText of ${metrics.waterGoalLiters.toInt()} liters daily goal"
    val targetProgress = (metrics.waterLiters / metrics.waterGoalLiters.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
    val progress by animateFloatAsState(targetProgress, label = "waterProgress")

    MetricCard(
        title = "Water",
        icon = Icons.Default.LocalDrink,
        color = WaterBlue,
        onClick = onClick,
        cardDescription = description,
        modifier = modifier,
        headerAction = {
            IconButton(
                onClick = onAdd,
                modifier = Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Quick add 250 milliliters of water" }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(WaterBlue.copy(alpha = 0.14f))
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
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = waterValueText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = " / $waterGoalText L",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 2.dp),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))
        SlimMetricProgressBar(color = WaterBlue, progress = progress)
    }
}

@Composable
fun SleepCard(
    metrics: DashboardMetrics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val sleep = metrics.sleepMinutes
    val description = if (sleep != null) {
        "Sleep: ${sleep / 60} hours ${sleep % 60} minutes"
    } else {
        "Sleep: No sleep recorded"
    }

    MetricCard(
        title = "Sleep",
        icon = Icons.Default.NightsStay,
        color = SleepPurple,
        onClick = onClick,
        cardDescription = description,
        modifier = modifier
    ) {
        if (sleep != null) {
            val hours = sleep / 60
            val mins = sleep % 60
            val valueText = if (mins == 0L) "${hours}h" else "${hours}h ${mins}m"
            Text(
                text = valueText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false
            )
        } else {
            Text(
                text = "—",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Muted,
                maxLines = 1
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun HeartCard(
    metrics: DashboardMetrics,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val hr = metrics.heartRate
    val description = if (hr != null) {
        "Heart rate: $hr bpm resting"
    } else {
        "Heart rate: No reading available"
    }

    MetricCard(
        title = "Heart Rate",
        icon = Icons.Default.Favorite,
        color = PulsePink,
        onClick = onClick,
        cardDescription = description,
        modifier = modifier
    ) {
        if (hr != null) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$hr",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = " bpm",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 2.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        } else {
            Text(
                text = "—",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Muted,
                maxLines = 1
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
fun MetricCard(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardDescription: String = "$title card",
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    HealthCard(
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 114.dp)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = cardDescription
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 32.dp)
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (headerAction != null) {
                headerAction()
            }
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SlimMetricProgressBar(color: Color, progress: Float) {
    val trackColor = color.copy(alpha = 0.14f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = radius
        )
        val fillWidth = size.width * progress.coerceIn(0f, 1f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = color,
                size = Size(fillWidth, size.height),
                cornerRadius = radius
            )
        }
    }
}
