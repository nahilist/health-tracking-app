package com.pulsehealth.app.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.DataSource
import com.pulsehealth.app.data.TimeRange
import com.pulsehealth.app.data.analytics.HealthInsight
import com.pulsehealth.app.data.medication.MedicationAdherenceSummary
import com.pulsehealth.app.data.medication.ScheduledDoseItem
import com.pulsehealth.app.data.nutrition.DailyNutritionSummary
import com.pulsehealth.app.data.nutrition.MealType
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.components.NetworkStatusPill
import com.pulsehealth.app.ui.goals.GoalProgressSummaryCard
import com.pulsehealth.app.ui.medication.MedicationScheduleCard
import com.pulsehealth.app.ui.nutrition.DailyNutritionCard
import com.pulsehealth.app.ui.nutrition.LogMealBottomSheet
import com.pulsehealth.app.ui.theme.AthleticOrange
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.PulseTheme
import com.pulsehealth.app.ui.theme.SoftPillBackground
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.ui.theme.WaterBlue
import java.util.Locale

@Composable
fun SummaryScreen(
    state: DashboardUiState,
    contentPadding: PaddingValues,
    insights: List<HealthInsight> = emptyList(),
    medicationSchedule: List<ScheduledDoseItem> = emptyList(),
    medicationAdherence: MedicationAdherenceSummary = MedicationAdherenceSummary(0, 0, 0, 100, 0),
    nutritionSummary: DailyNutritionSummary = DailyNutritionSummary(),
    onLogMeal: (MealType, String, Int, Double, Double, Double, String?) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteMeal: (String) -> Unit = {},
    onRange: (TimeRange) -> Unit,
    onWater: (Int) -> Unit = {},
    onTakeMedicationDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit = { _, _ -> },
    onSkipMedicationDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit = { _, _ -> },
    onUndoMedicationDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit = { _, _ -> },
    onAddMedicationClick: () -> Unit = {},
    onOpenGoalWizard: () -> Unit = {},
    onEdit: () -> Unit = {},
    onProfile: () -> Unit,
    onDetail: (String) -> Unit,
    onExitDemo: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit
) {
    var showMealLogger by remember { mutableStateOf(false) }
    var selectedMealTypeForLogging by remember { mutableStateOf(MealType.LUNCH) }
    val lazyListState = rememberLazyListState()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val sourceLabel = remember(state.metrics.source, state.hasHealthPermissions) {
        when (state.metrics.source) {
            DataSource.HEALTH_CONNECT -> "Health Connect"
            DataSource.LOCAL -> "Local"
            DataSource.DEMO -> "Demo"
            DataSource.NONE -> if (state.hasHealthPermissions) "Health Connect" else "Local"
        }
    }
    val freshness = state.freshnessLabel
    val statusText = remember(sourceLabel, freshness, state.metrics.source) {
        if (freshness != null && state.metrics.source != DataSource.NONE) {
            val shortFreshness = freshness
                .removePrefix("Updated ")
                .replaceFirstChar { it.uppercase() }
            "$sourceLabel · $shortFreshness"
        } else {
            sourceLabel
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(1f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        .widthIn(max = 840.dp)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentPadding.calculateTopPadding() + 12.dp,
                            bottom = 12.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Summary",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepCharcoal,
                                letterSpacing = (-0.5).sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = statusText,
                                color = Muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onProfile)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "Open profile and settings"
                                },
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEEF1F4))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val initial = (state.currentUser?.email?.firstOrNull() ?: 'P')
                                    .uppercaseChar()
                                    .toString()
                                Text(
                                    text = if (state.currentUser != null && !state.currentUser.isAnonymous) initial else "A",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = AthleticOrange,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (state.currentUser != null && !state.currentUser.isAnonymous) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(3.dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(if (state.isCloudSyncing) WarmOrange else ExerciseGreen)
                                    )
                                }
                            }
                        }
                    }

                    RangeSelector(state.selectedRange, onRange)
                }

                HeaderScrollDivider(lazyListState = lazyListState)
            }
        }

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 840.dp)
                .testTag("summary_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isDemoMode) {
                item(key = "demo_banner", contentType = "banner") {
                    DemoModeBanner(onExit = onExitDemo)
                }
            }
            if (!state.isOnline || state.isCloudSyncing) {
                item(key = "network_pill", contentType = "banner") {
                    NetworkStatusPill(
                        isOnline = state.isOnline,
                        isSyncing = state.isCloudSyncing
                    )
                }
            }
            if (state.errorMessage != null) {
                item(key = "error_banner", contentType = "banner") {
                    ErrorBanner(
                        message = state.errorMessage,
                        onRetry = onRetry,
                        onDismiss = onDismissError
                    )
                }
            }

            if (state.isLoading && state.isEmpty) {
                item(key = "loading_card", contentType = "card") {
                    LoadingStateCard()
                }
            } else {
                when (state.selectedRange) {
                    TimeRange.TODAY -> {
                        item(key = "activity", contentType = "activity_card") {
                            ActivityCard(state.metrics) { onDetail("Activity") }
                        }

                        item(key = "core_metrics", contentType = "core_metrics_grid") {
                            CoreMetricsGrid(
                                metrics = state.metrics,
                                isTablet = isTablet,
                                onAddWater = { onWater(250) },
                                onDetail = onDetail
                            )
                        }

                        item(key = "nutrition", contentType = "nutrition_card") {
                            DailyNutritionCard(
                                summary = nutritionSummary,
                                onAddMealClick = { type ->
                                    selectedMealTypeForLogging = type
                                    showMealLogger = true
                                },
                                onDeleteMealClick = onDeleteMeal
                            )
                        }

                        if (medicationSchedule.isNotEmpty()) {
                            item(key = "medications", contentType = "medications_card") {
                                MedicationScheduleCard(
                                    schedule = medicationSchedule,
                                    adherence = medicationAdherence,
                                    minimal = true,
                                    onTakeDose = onTakeMedicationDose,
                                    onSkipDose = onSkipMedicationDose,
                                    onUndoDose = onUndoMedicationDose,
                                    onAddMedicationClick = onAddMedicationClick
                                )
                            }
                        }
                    }

                    TimeRange.WEEK -> {
                        if (state.weeklyWellnessDigest != null) {
                            item(key = "digest", contentType = "digest_card") {
                                WeeklyDigestCard(digest = state.weeklyWellnessDigest)
                            }
                        }

                        if (state.weeklyHydrationProgress.isNotEmpty()) {
                            item(key = "hydration", contentType = "hydration_card") {
                                WeeklyHydrationTrendCard(state)
                            }
                        }

                        item(key = "week_activity", contentType = "activity_card") {
                            ActivityCard(state.metrics) { onDetail("Activity") }
                        }

                        item(key = "week_core_metrics", contentType = "core_metrics_grid") {
                            CoreMetricsGrid(
                                metrics = state.metrics,
                                isTablet = isTablet,
                                onAddWater = { onWater(250) },
                                onDetail = onDetail
                            )
                        }
                    }

                    TimeRange.MONTH -> {
                        item(key = "month_activity", contentType = "activity_card") {
                            ActivityCard(state.metrics) { onDetail("Activity") }
                        }

                        item(key = "month_core_metrics", contentType = "core_metrics_grid") {
                            CoreMetricsGrid(
                                metrics = state.metrics,
                                isTablet = isTablet,
                                onAddWater = { onWater(250) },
                                onDetail = onDetail
                            )
                        }

                        item(key = "month_goals", contentType = "goals_card") {
                            GoalProgressSummaryCard(
                                metrics = state.metrics,
                                onOpenWizard = onOpenGoalWizard
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMealLogger) {
        LogMealBottomSheet(
            initialMealType = selectedMealTypeForLogging,
            onLogMeal = { type, name, cal, p, c, f, notes ->
                onLogMeal(type, name, cal, p, c, f, notes)
            },
            onDismiss = { showMealLogger = false }
        )
    }
}

@Composable
private fun CoreMetricsGrid(
    metrics: DashboardMetrics,
    isTablet: Boolean,
    onAddWater: () -> Unit,
    onDetail: (String) -> Unit
) {
    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StepsCard(
                metrics = metrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onDetail("Steps") }
            )
            WaterCard(
                metrics = metrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onAdd = onAddWater,
                onClick = { onDetail("Water") }
            )
            SleepCard(
                metrics = metrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onDetail("Sleep") }
            )
            HeartCard(
                metrics = metrics,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onDetail("Heart rate") }
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StepsCard(
                    metrics = metrics,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onDetail("Steps") }
                )
                WaterCard(
                    metrics = metrics,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onAdd = onAddWater,
                    onClick = { onDetail("Water") }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SleepCard(
                    metrics = metrics,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onDetail("Sleep") }
                )
                HeartCard(
                    metrics = metrics,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onDetail("Heart rate") }
                )
            }
        }
    }
}

@Composable
fun LoadingStateCard() {
    HealthCard(
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = PulsePink,
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Loading...",
                    color = Muted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val safeMessage = remember(message) {
        val lower = message.lowercase(Locale.ROOT)
        if (lower.contains("apikey") || lower.contains("bearer") || lower.contains("header") || lower.contains("url:") || lower.contains("http")) {
            "Sync failed"
        } else {
            message.substringBefore("\n").substringBefore("URL:").trim()
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = safeMessage,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRetry, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Retry",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun DemoModeBanner(onExit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, null, tint = WarmOrange, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Demo data",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onExit)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = "Exit",
                    color = PulsePink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun HeaderScrollDivider(lazyListState: LazyListState) {
    val isScrolled by remember(lazyListState) {
        derivedStateOf {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0
        }
    }
    val dividerAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        label = "headerDividerAlpha"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .graphicsLayer { alpha = dividerAlpha }
            .background(Color(0xFFE5E7EB))
    )
}

@Composable
fun RangeSelector(selected: TimeRange, onRange: (TimeRange) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SoftPillBackground)
            .padding(4.dp)
    ) {
        TimeRange.entries.forEach { range ->
            val isCurrentRange = selected == range
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isCurrentRange) Color.White else Color.Transparent)
                    .clickable { onRange(range) }
                    .semantics {
                        role = Role.Tab
                        this.selected = isCurrentRange
                        contentDescription = "${range.label} range"
                    }
            ) {
                Text(
                    text = range.label,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isCurrentRange) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrentRange) DeepCharcoal else Muted
                )
            }
        }
    }
}

@Composable
fun WeeklyHydrationTrendCard(state: DashboardUiState) {
    val days = state.weeklyHydrationProgress
    if (days.isEmpty()) return
    val locale = LocalLocale.current.platformLocale
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val targetLabel = remember(state.metrics.waterGoalLiters, locale) {
        "Goal ${String.format(locale, "%.1f", state.metrics.waterGoalLiters)} L"
    }

    HealthCard(
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = WaterBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Weekly Hydration",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            val streak = state.streakInfo.currentStreakDays
            if (streak > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PulsePink.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "${streak}d streak",
                        color = PulsePink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            } else {
                Text(
                    text = "${state.streakInfo.daysMetThisWeek}/7 days",
                    color = if (state.streakInfo.daysMetThisWeek >= 4) ExerciseGreen else Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            val count = days.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = 8.dp.toPx()
            val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            days.forEachIndexed { index, day ->
                val x = index * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = radius
                )
                val fillHeight = (day.progressRatio.coerceIn(0.08f, 1.0f) * size.height)
                drawRoundRect(
                    color = if (day.isGoalAchieved) ExerciseGreen else WaterBlue,
                    topLeft = Offset(x, size.height - fillHeight),
                    size = Size(barWidth, fillHeight),
                    cornerRadius = radius
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { day ->
                Text(
                    text = day.dayLabel,
                    fontSize = 10.sp,
                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (day.isToday) PulsePink else Muted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = targetLabel,
                fontSize = 11.sp,
                color = Muted,
                maxLines = 1,
                softWrap = false
            )
            if (state.streakInfo.bestStreakDays > 0) {
                Text(
                    text = "Best ${state.streakInfo.bestStreakDays}d",
                    fontSize = 11.sp,
                    color = Muted,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Preview(name = "Dashboard Real Empty State", showBackground = true)
@Composable
private fun SummaryScreenEmptyPreview() {
    PulseTheme {
        SummaryScreen(
            state = DashboardUiState(),
            contentPadding = PaddingValues(),
            onRange = {},
            onWater = {},
            onEdit = {},
            onProfile = {},
            onDetail = {},
            onExitDemo = {},
            onRetry = {},
            onDismissError = {}
        )
    }
}

@Preview(name = "Dashboard Error State", showBackground = true)
@Composable
private fun SummaryScreenErrorPreview() {
    PulseTheme {
        SummaryScreen(
            state = DashboardUiState(
                errorMessage = "Could not connect to Health Connect"
            ),
            contentPadding = PaddingValues(),
            onRange = {},
            onWater = {},
            onEdit = {},
            onProfile = {},
            onDetail = {},
            onExitDemo = {},
            onRetry = {},
            onDismissError = {}
        )
    }
}
