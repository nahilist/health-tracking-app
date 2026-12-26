package com.pulsehealth.app.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.pulsehealth.app.ui.theme.AthleticCyan
import com.pulsehealth.app.ui.theme.AthleticOrange
import com.pulsehealth.app.ui.theme.AthleticOrangeLight
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import kotlin.math.roundToInt

@Composable
fun ActivityCard(metrics: DashboardMetrics, onClick: () -> Unit) {
    val locale = LocalLocale.current.platformLocale
    val calories = metrics.activeCalories
    val goal = metrics.calorieGoal.coerceAtLeast(1L)
    val percentage = if (calories != null) {
        ((calories.toDouble() / goal.toDouble()) * 100.0).roundToInt().coerceIn(0, 999)
    } else {
        0
    }
    val targetProgress = if (calories != null) {
        (calories.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(targetProgress, label = "activityProgress")
    val caloriesText = remember(calories, locale) {
        calories?.let { String.format(locale, "%,d", it) } ?: "—"
    }
    val moveText = remember(metrics.activeCalories, locale) {
        metrics.activeCalories?.let { "${String.format(locale, "%,d", it)} kcal" } ?: "—"
    }
    val exerciseText = remember(metrics.exerciseMinutes) {
        metrics.exerciseMinutes?.let { "$it min" } ?: "—"
    }
    val standText = remember(metrics.standHours) {
        metrics.standHours?.let { "$it hr" } ?: "—"
    }
    val description =
        "Activity: Move ${metrics.activeCalories ?: 0} of ${metrics.calorieGoal} kcal, " +
            "Exercise ${metrics.exerciseMinutes ?: 0} of ${metrics.exerciseGoalMinutes} minutes, " +
            "Stand ${metrics.standHours ?: 0} of ${metrics.standGoalHours} hours. Tap for details."

    val trackColor = AthleticOrange.copy(alpha = 0.14f)

    HealthCard(
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = description
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AthleticOrangeLight,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = AthleticOrange,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Activity",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AthleticOrange
            ) {
                Text(
                    text = "$percentage%",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = caloriesText,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (calories != null) DeepCharcoal else Muted,
                letterSpacing = (-1).sp,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "kcal",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Muted,
                modifier = Modifier.padding(bottom = 5.dp),
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = trackColor,
                size = size,
                cornerRadius = radius
            )
            val fillWidth = size.width * progress
            if (fillWidth > 0f) {
                drawRoundRect(
                    color = AthleticOrange,
                    size = Size(fillWidth, size.height),
                    cornerRadius = radius
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF8FAFC))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActivityStatItem(
                label = "Move",
                value = moveText,
                dotColor = AthleticOrange,
                alignment = Alignment.Start,
                modifier = Modifier.weight(1f)
            )
            ActivityStatItem(
                label = "Exercise",
                value = exerciseText,
                dotColor = ExerciseGreen,
                alignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            )
            ActivityStatItem(
                label = "Stand",
                value = standText,
                dotColor = AthleticCyan,
                alignment = Alignment.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActivityStatItem(
    label: String,
    value: String,
    dotColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = Muted,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (value == "—") Muted else DeepCharcoal,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ActivityRings(metrics: DashboardMetrics, modifier: Modifier = Modifier) {
    val progresses = remember(
        metrics.activeCalories,
        metrics.calorieGoal,
        metrics.exerciseMinutes,
        metrics.exerciseGoalMinutes,
        metrics.standHours,
        metrics.standGoalHours
    ) {
        listOf(
            (metrics.activeCalories?.toFloat()?.div(metrics.calorieGoal) ?: 0f) to AthleticOrange,
            (metrics.exerciseMinutes?.toFloat()?.div(metrics.exerciseGoalMinutes) ?: 0f) to ExerciseGreen,
            (metrics.standHours?.toFloat()?.div(metrics.standGoalHours) ?: 0f) to AthleticCyan
        )
    }
    Canvas(modifier.semantics { contentDescription = "Activity progress rings" }) {
        val stroke = size.minDimension * 0.105f
        progresses.forEachIndexed { index, pair ->
            val inset = stroke / 2 + index * stroke * 1.34f
            drawArc(
                pair.second.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2, size.height - inset * 2)
            )
            val sweep = (pair.first * 360f).coerceIn(0f, 360f)
            if (sweep > 0f) {
                drawArc(
                    pair.second,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2)
                )
            }
        }
    }
}
