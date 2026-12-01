package com.pulsehealth.app.ui.summary

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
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
import com.pulsehealth.app.data.FavoriteCardId
import com.pulsehealth.app.data.TimeRange
import com.pulsehealth.app.data.analytics.HealthInsight
import com.pulsehealth.app.data.medication.MedicationAdherenceSummary
import com.pulsehealth.app.data.medication.ScheduledDoseItem
import com.pulsehealth.app.ui.insights.InsightsSection
import com.pulsehealth.app.ui.medication.MedicationScheduleCard
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.components.NetworkStatusPill
import com.pulsehealth.app.ui.theme.AthleticOrange
import com.pulsehealth.app.ui.theme.AthleticOrangeLight
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.PulseTheme
import com.pulsehealth.app.ui.theme.SoftPillBackground
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.data.nutrition.DailyNutritionSummary
import com.pulsehealth.app.data.nutrition.MealType
import com.pulsehealth.app.ui.nutrition.DailyNutritionCard
import com.pulsehealth.app.ui.nutrition.LogMealBottomSheet
import com.pulsehealth.app.ui.theme.WaterBlue
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
    onEdit: () -> Unit,
    onProfile: () -> Unit,
    onDetail: (String) -> Unit,
    onExitDemo: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit
) {
    var showHydrationLogger by remember { mutableStateOf(false) }
    var showMealLogger by remember { mutableStateOf(false) }
    var selectedMealTypeForLogging by remember { mutableStateOf(MealType.LUNCH) }
    val lazyListState = rememberLazyListState()
    val locale = LocalLocale.current.platformLocale
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600
    val columns = if (isTablet) 4 else 2
    val sourceLabel = remember(state.metrics.source, state.hasHealthPermissions) {
        when (state.metrics.source) {
            DataSource.HEALTH_CONNECT -> "Health Connect"
            DataSource.LOCAL -> "Local records"
            DataSource.DEMO -> "Demo sample data"
            DataSource.NONE -> if (state.hasHealthPermissions) "Health Connect connected" else "No sources connected"
        }
    }
    val freshness = state.freshnessLabel
    val statusText = remember(sourceLabel, freshness, state.metrics.source) {
        if (freshness != null && state.metrics.source != DataSource.NONE) {
            "$sourceLabel · $freshness"
        } else {
            sourceLabel
        }
    }
    val visibleCards = remember(state.hiddenCards) {
        FavoriteCardId.ALL.filterNot { state.isCardHidden(it) }
    }
    val cardRows = remember(visibleCards, columns) { visibleCards.chunked(columns) }

    val hour = remember { java.time.LocalTime.now().hour }
    val greeting = remember(hour) {
        when (hour) {
            in 4..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
    val userName = remember(state.currentUser) {
        state.currentUser?.displayName
            ?: state.currentUser?.email?.substringBefore('@')?.replaceFirstChar { it.uppercase() }
            ?: "Athlete"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // FIXED TOP NAVBAR & HEADER
        // Stays firmly anchored at top while dashboard content scrolls underneath it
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
                            start = 20.dp,
                            end = 20.dp,
                            top = contentPadding.calculateTopPadding() + 8.dp,
                            bottom = 10.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Brand Header Row: Pulse wordmark/icon & Profile avatar pod
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = AthleticOrangeLight,
                                modifier = Modifier.size(34.dp)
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
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Pulse",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepCharcoal,
                                letterSpacing = (-0.5).sp
                            )
                        }

                        Spacer(Modifier.weight(1f))

                        // Profile Avatar Pod
                        Surface(
                            modifier = Modifier
                                .size(42.dp)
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
                                val initial = (state.currentUser?.email?.firstOrNull() ?: 'P').uppercaseChar().toString()
                                Text(
                                    text = if (state.currentUser != null && !state.currentUser.isAnonymous) initial else "A",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = AthleticOrange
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

                    // Greeting Header: "Hi, [Name]" + "Good Morning"
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Hi, $userName",
                            color = Muted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = greeting,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepCharcoal,
                                letterSpacing = (-0.5).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Summary",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepCharcoal,
                                    maxLines = 1
                                )
                                Text(
                                    text = statusText,
                                    color = Muted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Fixed Range Selector: Today | Week | Month
                    RangeSelector(state.selectedRange, onRange)
                }

                HeaderScrollDivider(lazyListState = lazyListState)
            }
        }

        // SCROLLABLE DASHBOARD CONTENT (Glides under the fixed header)
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                item(key = "activity_header", contentType = "section_header") {
                    Text(
                        text = "DAILY ACTIVITY",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
                item(key = "activity", contentType = "activity_card") {
                    ActivityCard(state.metrics) { onDetail("Activity") }
                }

                item(key = "nutrition_header", contentType = "section_header") {
                    Text(
                        text = "NUTRITION & MACROS",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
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

                item(key = "favorites_header", contentType = "section_header") {
                    Column {
                        Text(
                            text = "PINNED FAVORITES",
                            color = Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 4.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Favorites", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF0F4F2),
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onEdit)
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = "Edit favorite cards"
                                    }
                            ) {
                                Text(
                                    "Edit",
                                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = AthleticOrange,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                items(
                    items = cardRows,
                    key = { row -> row.joinToString("_") { it.canonicalId } },
                    contentType = { "fav_row" }
                ) { rowCards ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowCards.forEach { card ->
                            Box(Modifier.weight(1f)) {
                                when (card) {
                                    FavoriteCardId.STEPS -> StepsCard(state.metrics) { onDetail(card.metricRegistryId) }
                                    FavoriteCardId.HEART_RATE -> HeartCard(state.metrics) { onDetail(card.metricRegistryId) }
                                    FavoriteCardId.SLEEP -> SleepCard(state.metrics) { onDetail(card.metricRegistryId) }
                                    FavoriteCardId.WATER -> WaterCard(
                                        metrics = state.metrics,
                                        onAdd = { showHydrationLogger = true },
                                        onClick = { onDetail(card.metricRegistryId) }
                                    )
                                }
                            }
                        }
                        val emptySlots = columns - rowCards.size
                        repeat(emptySlots) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                if (insights.isNotEmpty()) {
                    item(key = "insights", contentType = "insights_section") {
                        InsightsSection(
                            insights = insights,
                            onInsightClick = { insight ->
                                onDetail(insight.metricType)
                            }
                        )
                    }
                }

                item(key = "medications_header", contentType = "section_header") {
                    Text(
                        text = "SCHEDULED CARE",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }
                item(key = "medications", contentType = "medications_card") {
                    MedicationScheduleCard(
                        schedule = medicationSchedule,
                        adherence = medicationAdherence,
                        onTakeDose = onTakeMedicationDose,
                        onSkipDose = onSkipMedicationDose,
                        onUndoDose = onUndoMedicationDose,
                        onAddMedicationClick = onAddMedicationClick
                    )
                }

                item(key = "goals_header", contentType = "section_header") {
                    Text(
                        text = "HEALTH GOALS",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }
                item(key = "goals", contentType = "goals_card") {
                    com.pulsehealth.app.ui.goals.GoalProgressSummaryCard(
                        metrics = state.metrics,
                        onOpenWizard = onOpenGoalWizard
                    )
                }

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
            }
        }
    }

    if (showHydrationLogger) {
        LogHydrationBottomSheet(
            currentWaterLiters = state.metrics.waterLiters,
            waterGoalLiters = state.metrics.waterGoalLiters,
            onLogWater = { amountMl ->
                onWater(amountMl)
            },
            onDismiss = { showHydrationLogger = false }
        )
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
fun LoadingStateCard() {
    HealthCard(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = PulsePink,
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Loading health metrics...",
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
        val lower = message.lowercase(java.util.Locale.ROOT)
        if (lower.contains("apikey") || lower.contains("bearer") || lower.contains("header") || lower.contains("url:") || lower.contains("http")) {
            "Unable to synchronize records. Please verify your connection and try again."
        } else {
            message.substringBefore("\n").substringBefore("URL:").trim()
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Sync notification",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = safeMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onRetry, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Retry",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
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
fun SourceAndFreshnessBadge(state: DashboardUiState) {
    val sourceLabel = when (state.metrics.source) {
        DataSource.HEALTH_CONNECT -> "Health Connect"
        DataSource.LOCAL -> "Local records"
        DataSource.DEMO -> "Demo sample data"
        DataSource.NONE -> if (state.hasHealthPermissions) "Health Connect connected" else "No sources connected"
    }
    val freshness = state.freshnessLabel
    val statusText = if (freshness != null && state.metrics.source != DataSource.NONE) {
        "$sourceLabel · $freshness"
    } else {
        sourceLabel
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Text(
            text = statusText,
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DemoModeBanner(onExit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, null, tint = WarmOrange, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Demo preview data",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Exit",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onExit)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = PulsePink,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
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
            .clip(RoundedCornerShape(20.dp))
            .background(SoftPillBackground)
            .padding(4.dp)
    ) {
        TimeRange.entries.forEach { range ->
            val isCurrentRange = selected == range
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isCurrentRange) Color.White else Color.Transparent)
                    .clickable { onRange(range) }
                    .semantics {
                        role = Role.Tab
                        this.selected = isCurrentRange
                        contentDescription = "${range.label} range"
                    }
            ) {
                Text(
                    range.label,
                    Modifier.padding(vertical = 9.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isCurrentRange) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrentRange) DeepCharcoal else Muted
                )
            }
        }
    }
}

@Composable
fun InsightCard(state: DashboardUiState) {
    val locale = LocalLocale.current.platformLocale
    val steps = state.metrics.steps
    val water = state.metrics.waterLiters
    val goal = state.metrics.stepGoal
    HealthCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Insights, null, tint = ExerciseGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                when {
                    steps != null && steps >= goal -> "Goal achieved"
                    steps != null -> "Daily progress"
                    water > 0.0 -> "Hydration logged"
                    else -> "Data & privacy"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                steps != null && steps >= goal -> "You reached your step goal of ${String.format(locale, "%,d", goal)} steps today!"
                steps != null -> "${String.format(locale, "%,d", goal - steps)} steps remaining to reach your goal of ${String.format(locale, "%,d", goal)} steps."
                water > 0.0 -> "You have logged ${String.format(locale, "%.1f", water)} L of water today."
                state.hasHealthPermissions -> "Health Connect is connected. Sync to view your daily metrics."
                state.healthConnectAvailable -> "Connect Health Connect in Profile to see your steps, heart rate, and sleep."
                else -> "All health data is stored locally on this device."
            },
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
fun HydrationStreakBanner(state: DashboardUiState) {
    val streak = state.streakInfo
    val isMetToday = streak.isGoalMetToday
    val currentStreak = streak.currentStreakDays

    if (currentStreak == 0 && !isMetToday) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMetToday) ExerciseGreen.copy(alpha = 0.12f) else PulsePink.copy(alpha = 0.1f)
        ),
        border = BorderStroke(
            1.dp,
            if (isMetToday) ExerciseGreen.copy(alpha = 0.3f) else PulsePink.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isMetToday) Icons.Default.EmojiEvents else Icons.Default.Whatshot,
                contentDescription = null,
                tint = if (isMetToday) ExerciseGreen else PulsePink,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isMetToday) "Daily Goal Achieved! 🎉" else "$currentStreak-Day Goal Streak 🔥",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isMetToday) {
                        "You reached your ${String.format(java.util.Locale.getDefault(), "%.1f", state.metrics.waterGoalLiters)}L goal!"
                    } else {
                        val remaining = (state.metrics.waterGoalLiters - state.metrics.waterLiters).coerceAtLeast(0.0)
                        "${String.format(java.util.Locale.getDefault(), "%.1f", remaining)}L remaining today"
                    },
                    fontSize = 12.sp,
                    color = Muted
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
        "Target: ${String.format(locale, "%.1f", state.metrics.waterGoalLiters)} L/day"
    }

    HealthCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = WaterBlue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Weekly Hydration",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(Modifier.weight(1f))
            val streak = state.streakInfo.currentStreakDays
            if (streak > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PulsePink.copy(alpha = 0.12f)
                ) {
                    Text(
                        "$streak-day streak 🔥",
                        color = PulsePink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            } else {
                Text(
                    "${state.streakInfo.daysMetThisWeek}/7 days met",
                    color = if (state.streakInfo.daysMetThisWeek >= 4) ExerciseGreen else Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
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
                targetLabel,
                fontSize = 11.sp,
                color = Muted
            )
            if (state.streakInfo.bestStreakDays > 0) {
                Text(
                    "Best: ${state.streakInfo.bestStreakDays} days",
                    fontSize = 11.sp,
                    color = Muted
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

