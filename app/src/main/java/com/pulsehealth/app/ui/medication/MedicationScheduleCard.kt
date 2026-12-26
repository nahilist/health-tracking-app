package com.pulsehealth.app.ui.medication

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.medication.DoseStatus
import com.pulsehealth.app.data.medication.MedicationAdherenceSummary
import com.pulsehealth.app.data.medication.ScheduledDoseItem

@Composable
fun MedicationScheduleCard(
    schedule: List<ScheduledDoseItem>,
    adherence: MedicationAdherenceSummary,
    modifier: Modifier = Modifier,
    minimal: Boolean = false,
    onTakeDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit,
    onSkipDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit,
    onUndoDose: (medicationId: String, scheduledTimeEpochMillis: Long) -> Unit,
    onAddMedicationClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("medication_schedule_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Color(0xFFEEF1F4))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0D5C58).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Medication,
                            contentDescription = null,
                            tint = Color(0xFF0D5C58),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (minimal) "Meds" else "Daily Medications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!minimal) {
                            val streakText = if (adherence.currentStreakDays > 0) {
                                " · ${adherence.currentStreakDays}d streak 🔥"
                            } else ""
                            Text(
                                text = "${adherence.adherencePercentage}% adherence$streakText",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0D5C58),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = onAddMedicationClick,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("add_medication_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add medication or supplement",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (schedule.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No medications scheduled for today",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onAddMedicationClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0D5C58)
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add Medication",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    schedule.forEach { dose ->
                        ScheduledDoseRow(
                            dose = dose,
                            minimal = minimal,
                            onTake = { onTakeDose(dose.medication.id, dose.scheduledTimeEpochMillis) },
                            onSkip = { onSkipDose(dose.medication.id, dose.scheduledTimeEpochMillis) },
                            onUndo = { onUndoDose(dose.medication.id, dose.scheduledTimeEpochMillis) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduledDoseRow(
    dose: ScheduledDoseItem,
    onTake: () -> Unit,
    onSkip: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
    minimal: Boolean = false
) {
    val med = dose.medication
    val medColor = remember(med.colorHex) {
        try {
            Color(android.graphics.Color.parseColor(med.colorHex))
        } catch (_: Exception) {
            Color(0xFF0D5C58)
        }
    }

    val dosageText = if (med.dosage % 1.0 == 0.0) {
        "${med.dosage.toInt()} ${med.unit}"
    } else {
        "${med.dosage} ${med.unit}"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dose_item_${med.id}"),
        shape = RoundedCornerShape(14.dp),
        color = when (dose.status) {
            DoseStatus.TAKEN -> Color(0xFFE6F4EA).copy(alpha = 0.7f)
            DoseStatus.SKIPPED -> Color(0xFFFCE8E6).copy(alpha = 0.7f)
            DoseStatus.PENDING -> Color(0xFFF8FAFC)
        },
        border = BorderStroke(
            1.dp,
            when (dose.status) {
                DoseStatus.TAKEN -> Color(0xFF34A853).copy(alpha = 0.4f)
                DoseStatus.SKIPPED -> Color(0xFFEA4335).copy(alpha = 0.3f)
                DoseStatus.PENDING -> Color(0xFFEEF1F4)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(medColor)
                )

                Column(modifier = Modifier.weight(1f)) {
                    if (minimal) {
                        Text(
                            text = med.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2
                        )
                        Text(
                            text = "$dosageText · ${dose.timeLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = med.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = dose.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        val instructionsSuffix = if (!med.instructions.isNullOrBlank()) {
                            " · ${med.instructions}"
                        } else ""

                        Text(
                            text = "$dosageText$instructionsSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when (dose.status) {
                DoseStatus.PENDING -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onSkip,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                .testTag("skip_dose_${med.id}"),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Button(
                            onClick = onTake,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                .testTag("take_dose_${med.id}"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0D5C58)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Take",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                DoseStatus.TAKEN -> {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF34A853).copy(alpha = 0.15f))
                            .clickable(onClick = onUndo)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("taken_badge_${med.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Taken. Tap to undo",
                            tint = Color(0xFF137333),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Taken",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF137333),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                DoseStatus.SKIPPED -> {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFEA4335).copy(alpha = 0.15f))
                            .clickable(onClick = onUndo)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("skipped_badge_${med.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Skipped. Tap to undo",
                            tint = Color(0xFFC5221F),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Skipped",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC5221F),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
