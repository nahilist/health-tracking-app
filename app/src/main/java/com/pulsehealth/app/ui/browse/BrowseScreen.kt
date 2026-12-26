package com.pulsehealth.app.ui.browse

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.data.HealthCategory
import com.pulsehealth.app.data.MetricRegistry
import com.pulsehealth.app.data.MetricTypeInfo
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.Muted
import java.util.Locale

@Composable
fun BrowseScreen(
    padding: PaddingValues,
    metrics: DashboardMetrics = DashboardMetrics(),
    onOpen: (String) -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HealthCategory?>(null) }

    val filteredMetrics = remember(searchQuery, selectedCategory) {
        val base = MetricRegistry.search(searchQuery)
        if (selectedCategory != null) {
            base.filter { it.category == selectedCategory }
        } else {
            base
        }
    }

    val metricsByCategory = remember {
        HealthCategory.entries.associateWith { category ->
            MetricRegistry.allMetrics.filter { it.category == category }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = padding.calculateTopPadding() + 16.dp,
            end = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "browse_header", contentType = "header") {
            Text(
                text = "Browse",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        item(key = "browse_search", contentType = "search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Search health metrics" },
                placeholder = {
                    Text(
                        text = "Search...",
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Clear, "Clear search", tint = Muted, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
        }

        item(key = "browse_filters", contentType = "filters") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "filter_all") {
                    val isAll = selectedCategory == null
                    CategoryFilterChip(
                        label = "All",
                        selected = isAll,
                        description = "All categories",
                        onClick = { selectedCategory = null }
                    )
                }
                items(HealthCategory.entries, key = { it.name }) { cat ->
                    val isCatSelected = selectedCategory == cat
                    val chipLabel = cat.browseLabel()
                    CategoryFilterChip(
                        label = chipLabel,
                        selected = isCatSelected,
                        description = "$chipLabel category",
                        onClick = { selectedCategory = if (isCatSelected) null else cat }
                    )
                }
            }
        }

        if (searchQuery.isNotBlank() || selectedCategory != null) {
            if (filteredMetrics.isEmpty()) {
                item(key = "browse_empty", contentType = "empty") {
                    EmptySearchResults(searchQuery.ifBlank { selectedCategory?.browseLabel() ?: "" })
                }
            } else {
                item(key = "search_results_header", contentType = "section_header") {
                    val headerText = if (searchQuery.isNotBlank()) {
                        "RESULTS (${filteredMetrics.size})"
                    } else {
                        selectedCategory?.browseLabel()?.uppercase(locale).orEmpty()
                    }
                    Text(
                        text = headerText,
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                item(key = "search_results_card", contentType = "metric_group_card") {
                    MetricGroupCard(
                        metricsList = filteredMetrics,
                        dashboardMetrics = metrics,
                        locale = locale,
                        onOpen = onOpen
                    )
                }
            }
        } else {
            HealthCategory.entries.forEach { category ->
                val categoryMetrics = metricsByCategory[category].orEmpty()
                if (categoryMetrics.isNotEmpty()) {
                    item(key = "cat_header_${category.name}", contentType = "section_header") {
                        Text(
                            text = category.browseLabel().uppercase(locale),
                            color = Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                    item(key = "cat_card_${category.name}", contentType = "metric_group_card") {
                        MetricGroupCard(
                            metricsList = categoryMetrics,
                            dashboardMetrics = metrics,
                            locale = locale,
                            onOpen = onOpen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
        border = if (selected) null else BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = description
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else DeepCharcoal,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun MetricGroupCard(
    metricsList: List<MetricTypeInfo>,
    dashboardMetrics: DashboardMetrics,
    locale: Locale,
    onOpen: (String) -> Unit
) {
    HealthCard(
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        metricsList.forEachIndexed { index, metric ->
            if (index > 0) {
                HorizontalDivider(
                    color = Color(0xFFEEF1F4),
                    modifier = Modifier.padding(start = 64.dp)
                )
            }
            MetricRowItem(
                metric = metric,
                valueText = formatBrowseValue(metric.id, dashboardMetrics, locale),
                onClick = { onOpen(metric.id) }
            )
        }
    }
}

@Composable
fun MetricRowItem(
    metric: MetricTypeInfo,
    valueText: String,
    onClick: () -> Unit
) {
    val title = remember(metric.id, metric.title) { browseTitle(metric) }
    val hasValue = valueText != "No data" && valueText != "—" && valueText != "No activity"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { contentDescription = "$title: $valueText" }
    ) {
        Surface(
            shape = CircleShape,
            color = metric.color.copy(alpha = 0.12f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = metric.icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = metric.color
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(min = 0.dp)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.CenterVertically)
        ) {
            Text(
                text = valueText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (hasValue) DeepCharcoal else Muted,
                maxLines = 1,
                softWrap = false
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Muted.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun MetricListItem(
    metric: MetricTypeInfo,
    valueText: String,
    onClick: () -> Unit
) {
    MetricRowItem(metric = metric, valueText = valueText, onClick = onClick)
}

@Composable
fun EmptySearchResults(query: String) {
    HealthCard(
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = Muted.copy(alpha = 0.12f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No matches",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false
            )
            if (query.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "\"$query\"",
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun HealthCategory.browseLabel(): String = when (this) {
    HealthCategory.ACTIVITY -> "Activity"
    HealthCategory.VITALS -> "Vitals"
    HealthCategory.SLEEP -> "Sleep"
    HealthCategory.NUTRITION -> "Hydration"
}

private fun browseTitle(metric: MetricTypeInfo): String = when (metric.id) {
    "Activity" -> "Activity Overview"
    "Steps" -> "Steps"
    "Active calories" -> "Active Calories"
    "Exercise" -> "Exercise"
    "Stand" -> "Stand"
    "Heart rate" -> "Resting Heart Rate"
    "Blood pressure" -> "Blood Pressure"
    "Sleep" -> "Sleep"
    "Water" -> "Water"
    else -> metric.title
}

private fun formatBrowseValue(id: String, metrics: DashboardMetrics, locale: Locale): String {
    return if (MetricRegistry.normalizeId(id) == "Activity") {
        val cal = metrics.activeCalories
        val ex = metrics.exerciseMinutes
        val st = metrics.standHours
        when {
            cal != null -> "${String.format(locale, "%,d", cal)} kcal"
            ex != null -> "$ex min"
            st != null -> "$st hr"
            else -> "No activity"
        }
    } else {
        MetricRegistry.formatValue(id, metrics, locale)
    }
}
