package com.pulsehealth.app.ui.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthPulseAccent
import com.pulsehealth.app.ui.auth.AuthSuccessGreen
import com.pulsehealth.app.ui.theme.StandCyan
import com.pulsehealth.app.ui.theme.WaterBlue

enum class ProfileSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    PERSONAL_INFO(
        title = "Personal Profile",
        subtitle = "Name, body metrics & units",
        icon = Icons.Default.Person,
        accentColor = AuthPulseAccent
    ),
    ACCOUNT(
        title = "Account & Cloud Sync",
        subtitle = "Cloud sync & session",
        icon = Icons.Default.CloudDone,
        accentColor = AuthPrimaryInk
    ),
    HEALTH_CONNECT(
        title = "Health Connect & Sensors",
        subtitle = "Permissions & water write-back",
        icon = Icons.Default.MonitorHeart,
        accentColor = StandCyan
    ),
    NOTIFICATIONS(
        title = "Hydration Reminders",
        subtitle = "Local alerts & quiet hours",
        icon = Icons.Default.NotificationsActive,
        accentColor = WaterBlue
    ),
    DATA_PRIVACY(
        title = "Data Vault & Privacy",
        subtitle = "Biometric lock, export & wipe",
        icon = Icons.Default.Lock,
        accentColor = AuthSuccessGreen
    ),
    PREFERENCES(
        title = "Preferences & About",
        subtitle = "Demo mode, goals & app info",
        icon = Icons.Default.Tune,
        accentColor = AuthPulseAccent
    )
}
