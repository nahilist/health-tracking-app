package com.pulsehealth.app.ui.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.notifications.NotificationHelper
import com.pulsehealth.app.notifications.ReminderSettings
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthCardSurface
import com.pulsehealth.app.ui.auth.AuthErrorRed
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthMutedInk
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthPulseAccent
import com.pulsehealth.app.ui.auth.AuthSecondaryInk
import com.pulsehealth.app.ui.auth.AuthSuccessGreen
import com.pulsehealth.app.ui.theme.WaterBlue
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

internal fun formatNextReminderLabel(
    triggerEpochMillis: Long,
    zoneId: ZoneId = ZoneId.systemDefault()
): String {
    val trigger = Instant.ofEpochMilli(triggerEpochMillis).atZone(zoneId)
    val today = LocalDate.now(zoneId)
    val dayPrefix = when (trigger.toLocalDate()) {
        today -> "Today"
        today.plusDays(1) -> "Tomorrow"
        else -> trigger.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercaseChar() }
    }
    val hh = trigger.hour.toString().padStart(2, '0')
    val mm = trigger.minute.toString().padStart(2, '0')
    return "$dayPrefix $hh:$mm"
}

@Composable
fun RemindersSectionScreen(
    state: DashboardUiState,
    onBack: () -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onSetReminderInterval: (Int) -> Unit,
    onSendTestReminder: () -> Unit,
    onSetQuietHours: (startHour: Int, endHour: Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var systemNotificationsEnabled by remember {
        mutableStateOf(NotificationHelper.areNotificationsEnabled(context))
    }
    var permissionDeniedNotice by remember { mutableStateOf(false) }
    var testFeedback by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = NotificationHelper.hasNotificationPermission(context)
                systemNotificationsEnabled = NotificationHelper.areNotificationsEnabled(context)
                if (systemNotificationsEnabled) {
                    permissionDeniedNotice = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = NotificationHelper.hasNotificationPermission(context)
        systemNotificationsEnabled = NotificationHelper.areNotificationsEnabled(context)
        if (isGranted) {
            permissionDeniedNotice = false
            onToggleReminders(true)
        } else {
            permissionDeniedNotice = true
        }
    }

    val settings = remember(
        state.remindersEnabled,
        state.reminderIntervalHours,
        state.quietHoursStartHour,
        state.quietHoursEndHour
    ) {
        ReminderSettings(
            enabled = state.remindersEnabled,
            intervalHours = state.reminderIntervalHours,
            quietHoursStartHour = state.quietHoursStartHour,
            quietHoursEndHour = state.quietHoursEndHour
        )
    }

    val isQuietNow = remember(settings) {
        settings.hasQuietHours && settings.isQuietTime(LocalTime.now().hour)
    }
    val nextAlertLabel = remember(settings) {
        formatNextReminderLabel(settings.nextTriggerEpochMillis())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileSectionHeader(
            title = "Hydration Reminders",
            subtitle = null,
            onBack = onBack
        )

        if (!systemNotificationsEnabled || permissionDeniedNotice) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthPulseAccent.copy(alpha = 0.35f)),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = AuthPulseAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notifications blocked",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "Allow notifications so reminders arrive when Pulse is closed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuthSecondaryInk
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission && !permissionDeniedNotice) {
                            Button(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuthPrimaryInk,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                            ) {
                                Text("Allow Alerts", maxLines = 1, softWrap = false)
                            }
                        }
                        OutlinedButton(
                            onClick = { NotificationHelper.openNotificationSettings(context) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text(
                                text = "Open Settings",
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AuthCardSurface,
            border = BorderStroke(1.dp, AuthHairlineBorder),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WaterBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = WaterBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Alerts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = AuthPrimaryInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusDotBadge(
                            label = if (state.remindersEnabled) {
                                "Every ${state.reminderIntervalHours}h · Alarm"
                            } else {
                                "Off"
                            },
                            color = if (state.remindersEnabled) AuthSuccessGreen else AuthMutedInk
                        )
                    }

                    Switch(
                        checked = state.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleReminders(true)
                                }
                            } else {
                                onToggleReminders(false)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AuthPrimaryInk,
                            uncheckedBorderColor = AuthHairlineBorder
                        )
                    )
                }

                if (state.remindersEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AuthCanvasBackground)
                            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isQuietNow) AuthPulseAccent else AuthSuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isQuietNow) {
                                "Quiet hours active · Next $nextAlertLabel"
                            } else {
                                "Next alert · $nextAlertLabel"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isQuietNow) AuthPulseAccent else AuthPrimaryInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (state.remindersEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "INTERVAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = AuthMutedInk,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AuthCardSurface,
                    border = BorderStroke(1.dp, AuthHairlineBorder),
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1 to "1h", 2 to "2h", 3 to "3h", 4 to "4h").forEach { (hours, label) ->
                                val selected = state.reminderIntervalHours == hours
                                ReminderOptionPill(
                                    label = label,
                                    selected = selected,
                                    onClick = { onSetReminderInterval(hours) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = "Fires via AlarmManager every ${state.reminderIntervalHours}h even when closed.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = AuthSecondaryInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUIET HOURS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = AuthMutedInk,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AuthCardSurface,
                    border = BorderStroke(1.dp, AuthHairlineBorder),
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = AuthSecondaryInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Sleep Silence",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                            val quietStart = state.quietHoursStartHour.toString().padStart(2, '0')
                            val quietEnd = state.quietHoursEndHour.toString().padStart(2, '0')
                            Text(
                                text = if (settings.hasQuietHours) "$quietStart:00–$quietEnd:00" else "Off",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple(22, 8, "22–08"),
                                Triple(23, 7, "23–07"),
                                Triple(21, 6, "21–06"),
                                Triple(0, 0, "Off")
                            ).forEach { (start, end, label) ->
                                val selected = state.quietHoursStartHour == start && state.quietHoursEndHour == end
                                ReminderOptionPill(
                                    label = label,
                                    selected = selected,
                                    onClick = { onSetQuietHours(start, end) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            testFeedback?.let { (message, isError) ->
                val tint = if (isError) AuthErrorRed else AuthSuccessGreen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(tint.copy(alpha = 0.08f))
                        .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = tint,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val enabled = NotificationHelper.areNotificationsEnabled(context)
                    onSendTestReminder()
                    testFeedback = if (enabled) {
                        "Test alert sent" to false
                    } else {
                        "Enable notifications in Settings to preview alerts" to true
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AuthHairlineBorder),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("send_test_reminder_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        tint = AuthPrimaryInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Send Test Alert",
                        color = AuthPrimaryInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ReminderOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AuthPrimaryInk else AuthCanvasBackground,
        border = BorderStroke(1.dp, if (selected) AuthPrimaryInk else AuthHairlineBorder),
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = if (selected) Color.White else AuthPrimaryInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
