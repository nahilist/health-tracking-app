package com.pulsehealth.app.ui.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pulsehealth.app.data.AuthUser
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.HealthConnectAvailability
import com.pulsehealth.app.data.HydrationStreakInfo
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h1200dp")
class ProfileScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun profileScreen_rendersMinimalVaultCardStatsAndSettingRows() {
        var backClicked = false

        composeTestRule.setContent {
            PulseTheme {
                ProfileScreen(
                    state = DashboardUiState(
                        streakInfo = HydrationStreakInfo(currentStreakDays = 4),
                        healthConnectAvailability = HealthConnectAvailability.AVAILABLE,
                        hasHealthPermissions = true,
                        remindersEnabled = false,
                        isDemoMode = false
                    ),
                    onBack = { backClicked = true },
                    onConnect = {},
                    onSync = {},
                    onToggleDemo = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Profile & Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Local Guest Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("On-device · Encrypted").assertIsDisplayed()

        composeTestRule.onNodeWithText("Streak").assertIsDisplayed()
        composeTestRule.onNodeWithText("4d").assertIsDisplayed()
        composeTestRule.onNodeWithText("Storage").assertIsDisplayed()
        composeTestRule.onNodeWithText("Room v1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Keystore").assertIsDisplayed()

        composeTestRule.onNodeWithText("Account & Cloud Sync").assertIsDisplayed()
        composeTestRule.onNodeWithText("Personal Profile").assertIsDisplayed()
        composeTestRule.onNodeWithText("Set up").assertIsDisplayed()
        composeTestRule.onNodeWithText("Guest").assertIsDisplayed()
        composeTestRule.onNodeWithText("Health Connect & Sensors").assertIsDisplayed()
        composeTestRule.onNodeWithText("Synced").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hydration Reminders").assertIsDisplayed()
        composeTestRule.onNodeWithText("Off").assertIsDisplayed()
        composeTestRule.onNodeWithText("Data Vault & Privacy").assertIsDisplayed()
        composeTestRule.onNodeWithText("AES-256").assertIsDisplayed()
        composeTestRule.onNodeWithText("Preferences & About").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("v1.0.0").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithText("Supabase cloud backup, auth & multi-device sync").assertDoesNotExist()
        composeTestRule.onNodeWithText("Android permissions, data sources & water write-back").assertDoesNotExist()

        composeTestRule.onNodeWithContentDescription("Back to dashboard").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun profileScreen_navigatesToDetailSectionAndBack() {
        composeTestRule.setContent {
            PulseTheme {
                ProfileScreen(
                    state = DashboardUiState(
                        currentUser = AuthUser(id = "u1", email = "alex@pulse.app", isAnonymous = false)
                    ),
                    onBack = {},
                    onConnect = {},
                    onSync = {},
                    onToggleDemo = {}
                )
            }
        }

        composeTestRule.onNodeWithText("alex@pulse.app").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cloud Synced").assertIsDisplayed()

        composeTestRule.onNodeWithText("Hydration Reminders").performClick()
        composeTestRule.onNodeWithContentDescription("Navigate back to Profile Hub").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Navigate back to Profile Hub").performClick()
        composeTestRule.onNodeWithText("Profile & Settings").assertIsDisplayed()
    }
}
