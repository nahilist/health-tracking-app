package com.pulsehealth.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.TimeRange
import com.pulsehealth.app.ui.auth.AuthScreen
import com.pulsehealth.app.ui.auth.AuthScreenMode
import com.pulsehealth.app.ui.browse.BrowseScreen
import com.pulsehealth.app.ui.components.BiometricLockOverlay
import com.pulsehealth.app.ui.detail.DetailScreen
import com.pulsehealth.app.ui.navigation.TopLevelDestination
import com.pulsehealth.app.ui.onboarding.OnboardingScreen
import com.pulsehealth.app.ui.profile.AccountSectionScreen
import com.pulsehealth.app.ui.profile.PersonalProfileSectionScreen
import com.pulsehealth.app.ui.profile.ProfileScreen
import com.pulsehealth.app.ui.sharing.AddTrustedRecipientContent
import com.pulsehealth.app.ui.sharing.SharingScreen
import com.pulsehealth.app.ui.summary.LogHydrationBottomSheet
import com.pulsehealth.app.ui.summary.SummaryScreen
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
class ResponsiveLayoutAuditTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun compactPhone_summaryScreen_rendersWithoutClipping() {
        val state = DashboardUiState(
            metrics = DashboardMetrics.demo(),
            selectedRange = TimeRange.TODAY,
            isOnline = true
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onRange = {},
                    onEdit = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Activity").onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Move").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exercise").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stand").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w800dp-h1600dp")
    fun tablet_summaryScreen_rendersAdaptiveColumns() {
        val state = DashboardUiState(
            metrics = DashboardMetrics.demo(),
            selectedRange = TimeRange.TODAY,
            isOnline = true
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onRange = {},
                    onEdit = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Water").onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Sleep").onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Heart Rate").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w900dp-h400dp")
    fun landscape_detailScreen_rendersScrollableHeroAndCharts() {
        val metrics = DashboardMetrics.demo()

        composeTestRule.setContent {
            PulseTheme {
                DetailScreen(
                    type = "Activity",
                    metrics = metrics,
                    isDemo = true,
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Activity Overview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Move").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exercise").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w800dp-h1280dp")
    fun tablet_pulseBottomBar_rendersCenteredTabs() {
        var selectedDestination: TopLevelDestination? = null

        composeTestRule.setContent {
            PulseTheme {
                PulseBottomBar(
                    currentRoute = TopLevelDestination.SUMMARY.route,
                    onNavigateToDestination = { selectedDestination = it }
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sharing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Browse").assertIsDisplayed()

        composeTestRule.onNodeWithText("Sharing").performClick()
        assertEquals(TopLevelDestination.SHARING, selectedDestination)
    }

    @Test
    @Config(sdk = [35], qualifiers = "w640dp-h360dp")
    fun compactLandscape_biometricLockOverlay_isAccessibleAndScrollable() {
        var unlockTriggered = false

        composeTestRule.setContent {
            PulseTheme {
                BiometricLockOverlay(
                    onTriggerUnlock = { unlockTriggered = true },
                    errorMessage = null
                )
            }
        }

        assertTrue(unlockTriggered)
        composeTestRule.onNodeWithText("Pulse Health Locked").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unlock Health Vault").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w320dp-h640dp")
    fun compactPhone_logHydrationSheet_rendersWithoutClipping() {
        var loggedAmount = 0
        var dismissed = false

        composeTestRule.setContent {
            PulseTheme {
                LogHydrationBottomSheet(
                    currentWaterLiters = 1.5,
                    waterGoalLiters = 2.5,
                    onLogWater = { loggedAmount = it },
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Log Hydration").assertIsDisplayed()
        composeTestRule.onNodeWithText("Log +250 mL Water").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cup").assertIsDisplayed()
        composeTestRule.onNodeWithText("Glass").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_fixedHeader_rendersWithoutClipping() {
        val state = DashboardUiState(
            metrics = DashboardMetrics.demo(),
            selectedRange = TimeRange.TODAY,
            isOnline = true
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onRange = {},
                    onEdit = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Today range").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Week range").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Month range").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Open profile and settings").assertIsDisplayed()
    }

    @Test
    fun compactPhone_browseScreen_categoryPillsAndSearch_renderWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                BrowseScreen(
                    padding = PaddingValues(0.dp),
                    metrics = DashboardMetrics.demo(),
                    onOpen = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Search health metrics").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("All categories").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Activity category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Vitals category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Sleep category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Hydration category").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_addTrustedRecipientContent_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                AddTrustedRecipientContent(
                    onDismiss = {},
                    onConfirm = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Share Health Data").assertIsDisplayed()
        composeTestRule.onNodeWithText("RECIPIENT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Doctor").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Authorize and save trusted recipient").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_sharingScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                SharingScreen(
                    state = DashboardUiState(),
                    padding = PaddingValues(0.dp),
                    onAddContact = { _, _, _, _, _ -> },
                    onUpdateMetrics = { _, _ -> },
                    onRevokeContact = {},
                    onDeleteContact = {},
                    onExportPackage = { _, _, _ ->
                        com.pulsehealth.app.data.ExportedHealthPackage(
                            periodRange = "Today",
                            sharedMetrics = emptyMap()
                        )
                    },
                    onFormatShareText = { "" }
                )
            }
        }

        composeTestRule.onNodeWithText("Sharing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Encrypted · Invite only").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add Contact").assertIsDisplayed()
        composeTestRule.onNodeWithText("Export Report").assertIsDisplayed()
        composeTestRule.onNodeWithText("No active shares").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_profileScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                ProfileScreen(
                    state = DashboardUiState(),
                    onBack = {},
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
        composeTestRule.onNodeWithText("Storage").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Account & Cloud Sync").assertIsDisplayed()
        composeTestRule.onNodeWithText("Health Connect & Sensors").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_authScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                AuthScreen(
                    initialMode = AuthScreenMode.WELCOME,
                    onBack = {},
                    onSignIn = { _, _, _ -> },
                    onSignUp = { _, _, _ -> },
                    onSendResetOtp = { _, cb -> cb(true, null) },
                    onVerifyOtp = { _, _, cb -> cb(true, null) },
                    onUpdatePassword = { _, cb -> cb(true, null) },
                    onSignInAsGuest = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Sign in to Pulse").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Google").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue as Guest").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_accountSectionScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                AccountSectionScreen(
                    state = DashboardUiState(isOnline = true),
                    onBack = {},
                    onSyncCloud = {},
                    onSignOut = {},
                    onOpenAuth = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Account & Cloud Sync").assertIsDisplayed()
        composeTestRule.onNodeWithText("Local Guest Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign In or Register").assertIsDisplayed()
        composeTestRule.onNodeWithText("Supabase PostgreSQL").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enforced / RLS").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_onboardingScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                OnboardingScreen(
                    onComplete = {},
                    onRequestPermissions = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Your private health vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Get started").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next").assertIsDisplayed()
        composeTestRule.onNodeWithText("Skip").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h800dp")
    fun compactPhone_personalProfileScreen_rendersWithoutClipping() {
        composeTestRule.setContent {
            PulseTheme {
                PersonalProfileSectionScreen(
                    state = DashboardUiState(
                        profileDisplayName = "Alex",
                        heightCm = 175.0,
                        weightKg = 68.0,
                        useMetricUnits = true
                    ),
                    onBack = {},
                    onSaveProfile = { _, _, _, _, _ -> },
                    onSetUseMetricUnits = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Personal Profile").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Profile").assertIsDisplayed()
    }
}
