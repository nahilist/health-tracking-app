package com.pulsehealth.app.ui.sharing

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.ExportedHealthPackage
import com.pulsehealth.app.data.MetricRegistry
import com.pulsehealth.app.data.ShareDuration
import com.pulsehealth.app.data.ShareRelationship
import com.pulsehealth.app.data.ShareStatus
import com.pulsehealth.app.data.TimeRange
import com.pulsehealth.app.data.TrustedContact
import com.pulsehealth.app.data.export.ReportFormat
import com.pulsehealth.app.data.export.ReportSectionConfig
import com.pulsehealth.app.data.export.ReportTimeRange
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.export.ExportReportBottomSheet
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.WarmOrange
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun SharingScreen(
    state: DashboardUiState,
    padding: PaddingValues,
    onAddContact: (String, ShareRelationship, String, Set<String>, ShareDuration) -> Unit,
    onUpdateMetrics: (String, Set<String>) -> Unit,
    onRevokeContact: (String) -> Unit,
    onDeleteContact: (String) -> Unit,
    onExportPackage: suspend (String?, Set<String>, TimeRange) -> ExportedHealthPackage,
    onFormatShareText: (ExportedHealthPackage) -> String,
    onGenerateAndShareReport: (suspend (ReportFormat, ReportTimeRange, ReportSectionConfig, String?) -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<TrustedContact?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showExecutiveExportSheet by remember { mutableStateOf(false) }
    var previewPackage by remember { mutableStateOf<ExportedHealthPackage?>(null) }
    var previewShareText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            top = padding.calculateTopPadding() + 16.dp,
            end = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Sharing",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepCharcoal,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = ExerciseGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Encrypted · Invite only",
                        color = Muted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PulsePink)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add Contact",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (onGenerateAndShareReport != null) {
                            showExecutiveExportSheet = true
                        } else {
                            showExportDialog = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Export Report",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item {
            Text(
                text = "TRUSTED RECIPIENTS (${state.trustedContacts.size})",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        if (state.trustedContacts.isEmpty()) {
            item {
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
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Muted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No active shares",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DeepCharcoal,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap Add Contact to share",
                            color = Muted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            items(state.trustedContacts, key = { it.id }) { contact ->
                ContactCard(
                    contact = contact,
                    onEditMetrics = { editingContact = contact },
                    onRevoke = { onRevokeContact(contact.id) },
                    onDelete = { onDeleteContact(contact.id) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddTrustedRecipientBottomSheet(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, rel, contactId, metrics, duration ->
                onAddContact(name, rel, contactId, metrics, duration)
                showAddDialog = false
            }
        )
    }

    editingContact?.let { contact ->
        EditMetricsBottomSheet(
            contact = contact,
            onDismiss = { editingContact = null },
            onSave = { updatedMetrics ->
                onUpdateMetrics(contact.id, updatedMetrics)
                editingContact = null
            }
        )
    }

    if (showExecutiveExportSheet && onGenerateAndShareReport != null) {
        ExportReportBottomSheet(
            onDismiss = { showExecutiveExportSheet = false },
            onGenerateAndShare = { format, range, config, doctorNotes ->
                onGenerateAndShareReport(format, range, config, doctorNotes)
            }
        )
    }

    if (showExportDialog) {
        ConfigureExportDialog(
            state = state,
            onDismiss = { showExportDialog = false },
            onGenerate = { recipientName, selectedMetrics, range ->
                coroutineScope.launch {
                    val pkg = onExportPackage(recipientName, selectedMetrics, range)
                    val text = onFormatShareText(pkg)
                    previewPackage = pkg
                    previewShareText = text
                    showExportDialog = false
                }
            }
        )
    }

    previewPackage?.let { pkg ->
        previewShareText?.let { text ->
            PreviewShareDialog(
                pkg = pkg,
                shareText = text,
                onDismiss = {
                    previewPackage = null
                    previewShareText = null
                },
                onShare = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, text)
                        putExtra(Intent.EXTRA_TITLE, "Pulse Health Summary")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Share Report")
                    context.startActivity(shareIntent)
                    previewPackage = null
                    previewShareText = null
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactCard(
    contact: TrustedContact,
    onEditMetrics: () -> Unit,
    onRevoke: () -> Unit,
    onDelete: () -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    val expiryDateFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
    val shortRelLabel = remember(contact.relationship) { contact.relationship.shortLabel() }

    HealthCard(
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Contact ${contact.name}, $shortRelLabel, Status ${contact.status.name}"
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = contact.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (contact.status) {
                            ShareStatus.ACTIVE -> if (contact.isExpired) WarmOrange.copy(alpha = 0.15f) else ExerciseGreen.copy(alpha = 0.15f)
                            ShareStatus.REVOKED -> MaterialTheme.colorScheme.errorContainer
                            else -> Muted.copy(alpha = 0.15f)
                        }
                    ) {
                        Text(
                            text = if (contact.isExpired) "EXPIRED" else contact.status.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            color = when (contact.status) {
                                ShareStatus.ACTIVE -> if (contact.isExpired) WarmOrange else ExerciseGreen
                                ShareStatus.REVOKED -> MaterialTheme.colorScheme.error
                                else -> Muted
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$shortRelLabel${if (contact.contactIdentifier.isNotBlank()) " · ${contact.contactIdentifier}" else ""}",
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete contact",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (contact.sharedMetrics.isEmpty()) {
            Text(
                text = "No metrics",
                fontSize = 12.sp,
                color = Muted,
                maxLines = 1
            )
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                contact.sharedMetrics.forEach { metricKey ->
                    val info = MetricRegistry.getById(metricKey)
                    val chipLabel = shortSharingMetricTitle(metricKey, info.title)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = info.color.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = chipLabel,
                            color = info.color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val durationText = if (contact.expiresAtEpochMillis != null) {
                val expDate = Instant.ofEpochMilli(contact.expiresAtEpochMillis)
                    .atZone(ZoneId.systemDefault())
                    .format(expiryDateFormatter)
                "Until $expDate"
            } else {
                "Forever"
            }
            Text(
                text = durationText,
                fontSize = 11.sp,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onEditMetrics,
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, maxLines = 1, softWrap = false)
                }

                if (contact.isEffectivelyActive) {
                    TextButton(
                        onClick = onRevoke,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Revoke", fontSize = 12.sp, color = MaterialTheme.colorScheme.error, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

private fun shortSharingMetricTitle(key: String, fallback: String): String {
    return when (MetricRegistry.normalizeId(key)) {
        "Steps" -> "Steps"
        "Active calories" -> "Active Calories"
        "Exercise" -> "Exercise Minutes"
        "Stand" -> "Stand Hours"
        "Activity" -> "Activity Overview"
        "Heart rate" -> "Heart Rate"
        "Sleep" -> "Sleep"
        "Water" -> "Hydration"
        else -> fallback
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, ShareRelationship, String, Set<String>, ShareDuration) -> Unit
) {
    AddTrustedRecipientBottomSheet(
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun EditMetricsDialog(
    contact: TrustedContact,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    EditMetricsBottomSheet(
        contact = contact,
        onDismiss = onDismiss,
        onSave = onSave
    )
}

@Composable
fun ConfigureExportDialog(
    state: DashboardUiState,
    onDismiss: () -> Unit,
    onGenerate: (String?, Set<String>, TimeRange) -> Unit
) {
    var recipientName by remember { mutableStateOf("") }
    var selectedRange by remember { mutableStateOf(state.selectedRange) }
    var selectedMetrics by remember {
        mutableStateOf(setOf("Steps", "Heart rate", "Sleep", "Water", "Activity"))
    }
    val allMetricKeys = listOf("Activity", "Steps", "Active calories", "Exercise", "Stand", "Heart rate", "Sleep", "Water")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Report", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = recipientName,
                    onValueChange = { recipientName = it },
                    label = { Text("Recipient (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Period", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TimeRange.entries.forEach { range ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .clickable { selectedRange = range },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedRange == range) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = range.label,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (selectedRange == range) MaterialTheme.colorScheme.onPrimary else Muted
                                )
                            }
                        }
                    }
                }

                Text("Metrics", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                allMetricKeys.forEach { key ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable {
                                selectedMetrics = if (key in selectedMetrics) selectedMetrics - key else selectedMetrics + key
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = key in selectedMetrics,
                            onCheckedChange = { isChecked ->
                                selectedMetrics = if (isChecked) selectedMetrics + key else selectedMetrics - key
                            }
                        )
                        Text(
                            text = shortSharingMetricTitle(key, key),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(recipientName, selectedMetrics, selectedRange) },
                enabled = selectedMetrics.isNotEmpty(),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Preview", maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) { Text("Cancel", maxLines = 1, softWrap = false) }
        }
    )
}

@Composable
fun PreviewShareDialog(
    pkg: ExportedHealthPackage,
    shareText: String,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Preview", maxLines = 1) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = shareText,
                        modifier = Modifier.padding(12.dp),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onShare,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share", maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) { Text("Close", maxLines = 1, softWrap = false) }
        }
    )
}
