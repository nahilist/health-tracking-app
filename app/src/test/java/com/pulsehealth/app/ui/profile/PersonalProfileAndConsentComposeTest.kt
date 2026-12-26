package com.pulsehealth.app.ui.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pulsehealth.app.BuildConfig
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.HealthConnectAvailability
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class PersonalProfileAndConsentComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun personalProfileScreen_allowsEditingNameDobSexHeightWeightAndSaves() {
        var savedName: String? = null
        var savedDob: String? = null
        var savedSex: String? = null
        var savedHeight: Double? = null
        var savedWeight: Double? = null

        composeTestRule.setContent {
            PulseTheme {
                PersonalProfileSectionScreen(
                    state = DashboardUiState(useMetricUnits = true),
                    onBack = {},
                    onSaveProfile = { name, dob, sex, height, weight ->
                        savedName = name
                        savedDob = dob
                        savedSex = sex
                        savedHeight = height
                        savedWeight = weight
                    },
                    onSetUseMetricUnits = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Personal Profile").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_name_input").performTextInput("Sam Rivera")

        composeTestRule.onNodeWithTag("profile_dob_selector").performClick()
        composeTestRule.onNodeWithText("Date of birth").assertIsDisplayed()
        composeTestRule.onNodeWithText("Done").performClick()

        composeTestRule.onNodeWithTag("profile_sex_selector").performClick()
        composeTestRule.onNodeWithText("Female").performClick()
        composeTestRule.onNodeWithText("Done").performClick()

        composeTestRule.onNodeWithTag("profile_height_input").performTextInput("168")
        composeTestRule.onNodeWithTag("profile_weight_input").performTextInput("62")

        composeTestRule.onNodeWithTag("save_personal_profile_button").performScrollTo().performClick()

        assertEquals("Sam Rivera", savedName)
        assertEquals("1995-02-18", savedDob)
        assertEquals("Female", savedSex)
        assertEquals(168.0, savedHeight!!, 0.01)
        assertEquals(62.0, savedWeight!!, 0.01)
        composeTestRule.onNodeWithText("Profile saved").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun personalProfileScreen_rejectsOutOfRangeMeasurements() {
        composeTestRule.setContent {
            PulseTheme {
                PersonalProfileSectionScreen(
                    state = DashboardUiState(useMetricUnits = true),
                    onBack = {},
                    onSaveProfile = { _, _, _, _, _ -> },
                    onSetUseMetricUnits = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("profile_height_input").performTextInput("999")
        composeTestRule.onNodeWithTag("save_personal_profile_button").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Height must be 50–280 cm").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun profileSubScreens_renderUnifiedCleanSectionsOnCompactPhone() {
        var quietStartSaved = -1
        var quietEndSaved = -1

        composeTestRule.setContent {
            PulseTheme {
                RemindersSectionScreen(
                    state = DashboardUiState(
                        remindersEnabled = true,
                        reminderIntervalHours = 2,
                        quietHoursStartHour = 22,
                        quietHoursEndHour = 8
                    ),
                    onBack = {},
                    onToggleReminders = {},
                    onSetReminderInterval = {},
                    onSendTestReminder = {},
                    onSetQuietHours = { s, e ->
                        quietStartSaved = s
                        quietEndSaved = e
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Hydration Reminders").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daily Alerts").assertIsDisplayed()
        composeTestRule.onNodeWithText("22:00–08:00").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Off").performScrollTo().performClick()
        assertEquals(0, quietStartSaved)
        assertEquals(0, quietEndSaved)
        composeTestRule.onNodeWithText("Send Test Alert").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun preferencesScreen_displaysUpdatedCleanCopy() {
        composeTestRule.setContent {
            PulseTheme {
                PreferencesSectionScreen(
                    state = DashboardUiState(
                        metrics = DashboardMetrics(waterGoalLiters = 2.5, stepGoal = 8_000L),
                        isDemoMode = false
                    ),
                    onBack = {},
                    onToggleDemo = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Preferences & About").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daily Targets").assertIsDisplayed()
        composeTestRule.onNodeWithText("${BuildConfig.VERSION_NAME} (MVP)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Demo Simulator").assertIsDisplayed()
    }

    @Test
    fun healthConnectScreen_displaysCleanPermissionsAndPhoneSource() {
        var rationaleShown = false

        composeTestRule.setContent {
            PulseTheme {
                HealthConnectSectionScreen(
                    state = DashboardUiState(
                        healthConnectAvailability = HealthConnectAvailability.AVAILABLE,
                        hasHealthPermissions = false
                    ),
                    onBack = {},
                    onConnect = {},
                    onSync = {},
                    onToggleSyncWater = {},
                    onRequestWritePermissions = {},
                    onShowRationale = { rationaleShown = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Health Connect & Sensors").assertIsDisplayed()
        composeTestRule.onNodeWithText("Connect").performClick()
        assertTrue(rationaleShown)
        composeTestRule.onNodeWithText("Phone Manual & Local Tracking").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun dataPrivacyScreen_displaysVaultLockAndConsentDate() {
        var deletedAll = false
        composeTestRule.setContent {
            PulseTheme {
                DataPrivacySectionScreen(
                    onBack = {},
                    biometricLockEnabled = true,
                    biometricLockTimeoutSeconds = 0L,
                    onExportData = {},
                    onDeleteAllData = { deletedAll = true },
                    consentAcceptedAtMillis = 1_700_000_000_000L
                )
            }
        }

        composeTestRule.onNodeWithText("Data Vault & Privacy").assertIsDisplayed()
        composeTestRule.onNodeWithText("Biometric Vault Lock").assertIsDisplayed()
        composeTestRule.onNodeWithText("Export JSON").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Erase Local Storage").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Erase local storage?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Erase").performClick()
        assertTrue(deletedAll)
    }
}
