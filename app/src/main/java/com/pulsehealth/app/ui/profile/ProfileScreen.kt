package com.pulsehealth.app.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.HealthConnectAvailability
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.components.AuthDialog
import com.pulsehealth.app.ui.components.HealthCard
import com.pulsehealth.app.ui.components.HealthConnectRationaleDialog
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.ExerciseGreen
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import com.pulsehealth.app.ui.theme.WarmOrange
import com.pulsehealth.app.ui.theme.WaterBlue

@Composable
fun ProfileScreen(
    state: DashboardUiState,
    onBack: () -> Unit,
    onConnect: () -> Unit,
    onSync: () -> Unit,
    onToggleDemo: () -> Unit,
    onToggleSyncWater: (Boolean) -> Unit = {},
    onRequestWritePermissions: () -> Unit = {},
    onExportData: ((String) -> Unit) -> Unit = {},
    onExportDataCsv: ((String) -> Unit) -> Unit = {},
    onExportClinicalSummary: ((String) -> Unit) -> Unit = {},
    onDeleteAllData: () -> Unit = {},
    onDeleteAccount: (alsoDeleteLocalData: Boolean) -> Unit = {},
    onSignIn: (email: String, password: String, onError: (String) -> Unit) -> Unit = { _, _, _ -> },
    onSignUp: (email: String, password: String, onError: (String) -> Unit) -> Unit = { _, _, _ -> },
    onSignInAsGuest: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onSyncCloud: () -> Unit = {},
    onToggleReminders: (Boolean) -> Unit = {},
    onSetReminderInterval: (Int) -> Unit = {},
    onSetQuietHours: (startHour: Int, endHour: Int) -> Unit = { _, _ -> },
    onSendTestReminder: () -> Unit = {},
    onSaveGoals: (waterLiters: Double, steps: Long, calories: Long, sleepMinutes: Long) -> Unit = { _, _, _, _ -> },
    onToggleBiometricLock: (Boolean) -> Unit = {},
    onSetBiometricLockTimeoutSeconds: (Long) -> Unit = {},
    onOpenAuth: (() -> Unit)? = null,
    onSavePersonalProfile: (name: String?, birthDateIso: String?, assignedSex: String?, heightCm: Double?, weightKg: Double?) -> Unit = { _, _, _, _, _ -> },
    onSetUseMetricUnits: (Boolean) -> Unit = {}
) {
    var selectedSection by remember { mutableStateOf<ProfileSection?>(null) }
    var showRationaleDialog by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }

    val launchAuth = {
        if (onOpenAuth != null) {
            onOpenAuth()
        } else {
            showAuthDialog = true
        }
    }

    BackHandler(enabled = selectedSection != null) {
        selectedSection = null
    }

    AnimatedContent(
        targetState = selectedSection,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "ProfileSectionTransition"
    ) { section ->
        when (section) {
            ProfileSection.PERSONAL_INFO -> {
                PersonalProfileSectionScreen(
                    state = state,
                    onBack = { selectedSection = null },
                    onSaveProfile = onSavePersonalProfile,
                    onSetUseMetricUnits = onSetUseMetricUnits,
                    onSaveGoals = onSaveGoals
                )
            }
            ProfileSection.ACCOUNT -> {
                AccountSectionScreen(
                    state = state,
                    onBack = { selectedSection = null },
                    onSyncCloud = onSyncCloud,
                    onSignOut = onSignOut,
                    onOpenAuth = launchAuth,
                    onDeleteAccount = onDeleteAccount
                )
            }
            ProfileSection.HEALTH_CONNECT -> {
                HealthConnectSectionScreen(
                    state = state,
                    onBack = { selectedSection = null },
                    onConnect = onConnect,
                    onSync = onSync,
                    onToggleSyncWater = onToggleSyncWater,
                    onRequestWritePermissions = onRequestWritePermissions,
                    onShowRationale = { showRationaleDialog = true }
                )
            }
            ProfileSection.NOTIFICATIONS -> {
                RemindersSectionScreen(
                    state = state,
                    onBack = { selectedSection = null },
                    onToggleReminders = onToggleReminders,
                    onSetReminderInterval = onSetReminderInterval,
                    onSendTestReminder = onSendTestReminder
                )
            }
            ProfileSection.DATA_PRIVACY -> {
                DataPrivacySectionScreen(
                    biometricLockEnabled = state.biometricLockEnabled,
                    biometricLockTimeoutSeconds = state.biometricLockTimeoutSeconds,
                    onToggleBiometricLock = onToggleBiometricLock,
                    onSetLockTimeoutSeconds = onSetBiometricLockTimeoutSeconds,
                    onBack = { selectedSection = null },
                    onExportData = onExportData,
                    onExportCsv = onExportDataCsv,
                    onExportClinicalSummary = onExportClinicalSummary,
                    onDeleteAllData = onDeleteAllData,
                    consentAcceptedAtMillis = state.consentAcceptedAtMillis
                )
            }
            ProfileSection.PREFERENCES -> {
                PreferencesSectionScreen(
                    state = state,
                    onBack = { selectedSection = null },
                    onToggleDemo = onToggleDemo,
                    onSaveGoals = onSaveGoals
                )
            }
            null -> {
                ProfileHubContent(
                    state = state,
                    onBack = onBack,
                    onOpenSection = { targetSection -> selectedSection = targetSection }
                )
            }
        }
    }

    if (showRationaleDialog) {
        HealthConnectRationaleDialog(
            onDismiss = { showRationaleDialog = false },
            onContinue = {
                showRationaleDialog = false
                onConnect()
            }
        )
    }

    if (showAuthDialog) {
        AuthDialog(
            onDismiss = { showAuthDialog = false },
            onSignIn = { email, password, onError ->
                onSignIn(email, password) { err ->
                    if (err.isEmpty()) showAuthDialog = false
                    else onError(err)
                }
            },
            onSignUp = { email, password, onError ->
                onSignUp(email, password) { err ->
                    if (err.isEmpty()) showAuthDialog = false
                    else onError(err)
                }
            },
            onGuest = {
                onSignInAsGuest()
                showAuthDialog = false
            }
        )
    }
}

@Composable
private fun ProfileHubContent(
    state: DashboardUiState,
    onBack: () -> Unit,
    onOpenSection: (ProfileSection) -> Unit
) {
    val user = state.currentUser
    val isSignedIn = user != null && !user.isAnonymous

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 840.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to dashboard")
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Profile & Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepCharcoal,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        HealthCard(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AuthHairlineBorder),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 76.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onOpenSection(ProfileSection.ACCOUNT) }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSignedIn) ExerciseGreen.copy(alpha = 0.12f) else PulsePink.copy(alpha = 0.12f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val displaySource = if (isSignedIn) {
                            user.displayName?.takeIf { it.isNotBlank() } ?: user.email ?: state.effectiveDisplayName
                        } else {
                            state.effectiveDisplayName
                        }
                        Text(
                            text = if (!displaySource.isNullOrBlank()) {
                                displaySource.first().uppercaseChar().toString()
                            } else "G",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (isSignedIn) ExerciseGreen else PulsePink,
                            maxLines = 1
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 0.dp)
                ) {
                    val heroTitle = if (isSignedIn) {
                        user.displayName?.takeIf { it.isNotBlank() }
                            ?: user.email
                            ?: state.effectiveDisplayName
                            ?: "Member"
                    } else {
                        state.effectiveDisplayName ?: "Local Guest Vault"
                    }
                    Text(
                        text = heroTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = AuthPrimaryInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    val vaultSubtitle = if (isSignedIn) {
                        val freshness = state.cloudFreshnessLabel
                        if (freshness != null) "Cloud Synced · $freshness" else "Cloud Synced"
                    } else {
                        "On-device · Encrypted"
                    }
                    StatusDotBadge(
                        label = vaultSubtitle,
                        color = if (isSignedIn) ExerciseGreen else WarmOrange
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Muted.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.CenterVertically)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStatCard(
                label = "Streak",
                value = "${state.streakInfo.currentStreakDays}d",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            ProfileStatCard(
                label = "Storage",
                value = "Room v1",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            ProfileStatCard(
                label = "Vault",
                value = "Keystore",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Column {
            Text(
                text = "SETTINGS",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            HealthCard(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AuthHairlineBorder),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val personalSummary = when {
                    state.heightCm != null && state.weightKg != null -> {
                        val h = formatHeightValue(state.heightCm, state.useMetricUnits)
                        val w = formatWeightValue(state.weightKg, state.useMetricUnits)
                        val hUnit = if (state.useMetricUnits) "cm" else "in"
                        val wUnit = if (state.useMetricUnits) "kg" else "lb"
                        "$h $hUnit · $w $wUnit"
                    }
                    !state.effectiveDisplayName.isNullOrBlank() || !state.birthDateIso.isNullOrBlank() -> "Configured"
                    else -> "Set up"
                }

                SettingsTile(
                    section = ProfileSection.PERSONAL_INFO,
                    statusLabel = personalSummary,
                    statusColor = if (state.hasPersonalProfile) ExerciseGreen else WarmOrange,
                    onClick = { onOpenSection(ProfileSection.PERSONAL_INFO) }
                )

                HorizontalDivider(
                    color = AuthHairlineBorder,
                    modifier = Modifier.padding(start = 66.dp)
                )

                SettingsTile(
                    section = ProfileSection.ACCOUNT,
                    statusLabel = if (isSignedIn) "Synced" else "Guest",
                    statusColor = if (isSignedIn) ExerciseGreen else WarmOrange,
                    onClick = { onOpenSection(ProfileSection.ACCOUNT) }
                )

                HorizontalDivider(
                    color = AuthHairlineBorder,
                    modifier = Modifier.padding(start = 66.dp)
                )

                SettingsTile(
                    section = ProfileSection.HEALTH_CONNECT,
                    statusLabel = when (state.healthConnectAvailability) {
                        HealthConnectAvailability.AVAILABLE -> if (state.hasHealthPermissions) "Synced" else "Setup"
                        HealthConnectAvailability.UPDATE_REQUIRED -> "Update"
                        HealthConnectAvailability.NOT_SUPPORTED -> "N/A"
                    },
                    statusColor = when (state.healthConnectAvailability) {
                        HealthConnectAvailability.AVAILABLE -> if (state.hasHealthPermissions) ExerciseGreen else WarmOrange
                        HealthConnectAvailability.UPDATE_REQUIRED -> WarmOrange
                        HealthConnectAvailability.NOT_SUPPORTED -> MaterialTheme.colorScheme.error
                    },
                    onClick = { onOpenSection(ProfileSection.HEALTH_CONNECT) }
                )

                HorizontalDivider(
                    color = Color(0xFFEEF1F4),
                    modifier = Modifier.padding(start = 66.dp)
                )

                SettingsTile(
                    section = ProfileSection.NOTIFICATIONS,
                    statusLabel = if (state.remindersEnabled) "${state.reminderIntervalHours}h" else "Off",
                    statusColor = if (state.remindersEnabled) WaterBlue else Muted,
                    onClick = { onOpenSection(ProfileSection.NOTIFICATIONS) }
                )

                HorizontalDivider(
                    color = Color(0xFFEEF1F4),
                    modifier = Modifier.padding(start = 66.dp)
                )

                SettingsTile(
                    section = ProfileSection.DATA_PRIVACY,
                    statusLabel = "AES-256",
                    statusColor = ExerciseGreen,
                    onClick = { onOpenSection(ProfileSection.DATA_PRIVACY) }
                )

                HorizontalDivider(
                    color = Color(0xFFEEF1F4),
                    modifier = Modifier.padding(start = 66.dp)
                )

                SettingsTile(
                    section = ProfileSection.PREFERENCES,
                    statusLabel = if (state.isDemoMode) "Demo" else "v1.0.0",
                    statusColor = if (state.isDemoMode) WarmOrange else Muted,
                    onClick = { onOpenSection(ProfileSection.PREFERENCES) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    HealthCard(
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = DeepCharcoal,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}