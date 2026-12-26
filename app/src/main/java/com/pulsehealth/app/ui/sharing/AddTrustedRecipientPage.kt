package com.pulsehealth.app.ui.sharing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.ShareDuration
import com.pulsehealth.app.data.ShareRelationship
import com.pulsehealth.app.data.TrustedContact
import com.pulsehealth.app.ui.theme.AthleticOrange
import com.pulsehealth.app.ui.theme.AthleticOrangeLight
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.SleepPurple
import com.pulsehealth.app.ui.theme.StandCyan
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.ui.theme.WaterBlue

data class SharingMetricItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val color: Color,
    val icon: ImageVector
)

val DEFAULT_SHARING_METRICS: List<SharingMetricItem> = listOf(
    SharingMetricItem(
        key = "Steps",
        title = "Steps",
        subtitle = "Daily step count",
        category = "Activity",
        color = WarmOrange,
        icon = Icons.AutoMirrored.Filled.DirectionsRun
    ),
    SharingMetricItem(
        key = "Active calories",
        title = "Active Calories",
        subtitle = "Burned kcal",
        category = "Activity",
        color = PulsePink,
        icon = Icons.Default.Whatshot
    ),
    SharingMetricItem(
        key = "Exercise",
        title = "Exercise Minutes",
        subtitle = "Active duration",
        category = "Activity",
        color = ExerciseGreen,
        icon = Icons.Default.FitnessCenter
    ),
    SharingMetricItem(
        key = "Stand",
        title = "Stand Hours",
        subtitle = "Hourly standing",
        category = "Activity",
        color = StandCyan,
        icon = Icons.Default.AccessibilityNew
    ),
    SharingMetricItem(
        key = "Activity",
        title = "Activity Overview",
        subtitle = "Daily rings",
        category = "Activity",
        color = AthleticOrange,
        icon = Icons.AutoMirrored.Filled.DirectionsRun
    ),
    SharingMetricItem(
        key = "Heart rate",
        title = "Heart Rate",
        subtitle = "Resting & pulse",
        category = "Vitals",
        color = PulsePink,
        icon = Icons.Default.MonitorHeart
    ),
    SharingMetricItem(
        key = "Sleep",
        title = "Sleep",
        subtitle = "Nightly duration",
        category = "Sleep",
        color = SleepPurple,
        icon = Icons.Default.NightsStay
    ),
    SharingMetricItem(
        key = "Water",
        title = "Hydration",
        subtitle = "Daily water",
        category = "Hydration",
        color = WaterBlue,
        icon = Icons.Default.LocalDrink
    )
)

private val ESSENTIAL_METRIC_KEYS = setOf("Steps", "Heart rate", "Sleep", "Water")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTrustedRecipientBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: (String, ShareRelationship, String, Set<String>, ShareDuration) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color(0xFFF7F9FB),
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        AddTrustedRecipientContent(
            onDismiss = onDismiss,
            onConfirm = onConfirm
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTrustedRecipientContent(
    onDismiss: () -> Unit,
    onConfirm: (String, ShareRelationship, String, Set<String>, ShareDuration) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf(ShareRelationship.DOCTOR) }
    var contactIdentifier by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf(ShareDuration.ONE_MONTH) }
    var selectedMetrics by remember { mutableStateOf(ESSENTIAL_METRIC_KEYS) }

    val canSubmit = name.trim().isNotBlank() && selectedMetrics.isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            color = Muted,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Text(
                        text = "Share Health Data",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = {
                            if (canSubmit) {
                                onConfirm(
                                    name.trim(),
                                    relationship,
                                    contactIdentifier.trim(),
                                    selectedMetrics,
                                    duration
                                )
                            }
                        },
                        enabled = canSubmit,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Share",
                            color = if (canSubmit) AthleticOrange else Muted.copy(alpha = 0.4f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            item {
                Text(
                    text = "RECIPIENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE8ECEF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Recipient Name *",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepCharcoal,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = { Text("Name", color = Muted, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (name.isNotBlank()) AthleticOrange else Muted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticOrange,
                                    unfocusedBorderColor = Color(0xFFE5E7EB),
                                    focusedContainerColor = Color(0xFFFAFAFA),
                                    unfocusedContainerColor = Color(0xFFFAFAFA)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column {
                            Text(
                                text = "Relationship",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepCharcoal,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ShareRelationship.entries.forEach { rel ->
                                    val isSelected = relationship == rel
                                    val label = rel.shortLabel()
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) DeepCharcoal else Color(0xFFF1F3F5),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) DeepCharcoal else Color(0xFFE5E7EB)
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { relationship = rel }
                                            .semantics {
                                                role = Role.RadioButton
                                                contentDescription = "$label relationship"
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else DeepCharcoal,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Optional",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepCharcoal,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = contactIdentifier,
                                onValueChange = { contactIdentifier = it },
                                placeholder = { Text("Email or handle", color = Muted, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.AlternateEmail,
                                        contentDescription = null,
                                        tint = Muted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AthleticOrange,
                                    unfocusedBorderColor = Color(0xFFE5E7EB),
                                    focusedContainerColor = Color(0xFFFAFAFA),
                                    unfocusedContainerColor = Color(0xFFFAFAFA)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                PermissionsHeaderRow(
                    title = "METRICS (${selectedMetrics.size})",
                    onSelectAll = { selectedMetrics = DEFAULT_SHARING_METRICS.map { it.key }.toSet() },
                    onSelectEssential = { selectedMetrics = ESSENTIAL_METRIC_KEYS }
                )
            }

            item {
                MetricsToggleCard(
                    selectedMetrics = selectedMetrics,
                    onToggleMetric = { key ->
                        selectedMetrics = if (key in selectedMetrics) {
                            selectedMetrics - key
                        } else {
                            selectedMetrics + key
                        }
                    }
                )
            }

            item {
                Text(
                    text = "DURATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareDuration.entries.forEach { dur ->
                        val isSelected = duration == dur
                        val label = dur.shortLabel()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) DeepCharcoal else Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) DeepCharcoal else Color(0xFFE5E7EB)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { duration = dur }
                                .semantics {
                                    role = Role.RadioButton
                                    contentDescription = "$label duration"
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else DeepCharcoal,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            color = Color.White.copy(alpha = 0.96f),
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        if (canSubmit) {
                            onConfirm(
                                name.trim(),
                                relationship,
                                contactIdentifier.trim(),
                                selectedMetrics,
                                duration
                            )
                        }
                    },
                    enabled = canSubmit,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AthleticOrange,
                        disabledContainerColor = Color(0xFFE5E7EB),
                        disabledContentColor = Muted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .semantics {
                            contentDescription = "Authorize and save trusted recipient"
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Authorize & Save",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = when {
                        name.isBlank() -> "Enter recipient name"
                        selectedMetrics.isEmpty() -> "Select a metric"
                        else -> "Encrypted · Invite only"
                    },
                    fontSize = 11.sp,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMetricsBottomSheet(
    contact: TrustedContact,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMetrics by remember { mutableStateOf(contact.sharedMetrics) }
    val canSave = selectedMetrics.isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = Color(0xFFF7F9FB),
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F9FB))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 120.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Cancel",
                                color = Muted,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Text(
                            text = "Edit Permissions",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = { if (canSave) onSave(selectedMetrics) },
                            enabled = canSave,
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Save",
                                color = if (canSave) AthleticOrange else Muted.copy(alpha = 0.4f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE8ECEF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AthleticOrangeLight,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = AthleticOrange,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepCharcoal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${contact.relationship.shortLabel()}${if (contact.contactIdentifier.isNotBlank()) " · ${contact.contactIdentifier}" else ""}",
                                    fontSize = 12.sp,
                                    color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                item {
                    PermissionsHeaderRow(
                        title = "METRICS (${selectedMetrics.size})",
                        onSelectAll = { selectedMetrics = DEFAULT_SHARING_METRICS.map { it.key }.toSet() },
                        onSelectEssential = { selectedMetrics = ESSENTIAL_METRIC_KEYS }
                    )
                }

                item {
                    MetricsToggleCard(
                        selectedMetrics = selectedMetrics,
                        onToggleMetric = { key ->
                            selectedMetrics = if (key in selectedMetrics) {
                                selectedMetrics - key
                            } else {
                                selectedMetrics + key
                            }
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { if (canSave) onSave(selectedMetrics) },
                        enabled = canSave,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AthleticOrange,
                            disabledContainerColor = Color(0xFFE5E7EB),
                            disabledContentColor = Muted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Save Permissions",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (canSave) "Encrypted · Invite only" else "Select a metric",
                        fontSize = 11.sp,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionsHeaderRow(
    title: String,
    onSelectAll: () -> Unit,
    onSelectEssential: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Muted,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickActionChip(label = "All", onClick = onSelectAll)
            QuickActionChip(label = "Essential", onClick = onSelectEssential)
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AthleticOrangeLight,
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics { role = Role.Button }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AthleticOrange,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun MetricsToggleCard(
    selectedMetrics: Set<String>,
    onToggleMetric: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE8ECEF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            DEFAULT_SHARING_METRICS.forEachIndexed { index, metric ->
                val isChecked = metric.key in selectedMetrics

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleMetric(metric.key) }
                        .padding(vertical = 8.dp)
                        .semantics {
                            role = Role.Switch
                            contentDescription = "${metric.title} sharing toggle, ${if (isChecked) "authorized" else "not authorized"}"
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = metric.color.copy(alpha = 0.12f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = metric.icon,
                                contentDescription = null,
                                tint = metric.color,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metric.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = DeepCharcoal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = metric.subtitle,
                            fontSize = 12.sp,
                            color = Muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Switch(
                        checked = isChecked,
                        onCheckedChange = { onToggleMetric(metric.key) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AthleticOrange,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFE5E7EB),
                            uncheckedBorderColor = Color.Transparent
                        )
                    )
                }

                if (index < DEFAULT_SHARING_METRICS.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 50.dp),
                        color = Color(0xFFF1F3F5),
                        thickness = 1.dp
                    )
                }
            }
        }
    }
}
