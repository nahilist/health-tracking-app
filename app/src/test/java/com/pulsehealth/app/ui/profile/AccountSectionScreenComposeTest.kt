package com.pulsehealth.app.ui.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pulsehealth.app.data.AuthState
import com.pulsehealth.app.data.AuthUser
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class AccountSectionScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun guestState_rendersMinimalVaultCardAndMetadata() {
        var openAuthCalled = false

        composeTestRule.setContent {
            PulseTheme {
                AccountSectionScreen(
                    state = DashboardUiState(isOnline = true),
                    onBack = {},
                    onSyncCloud = {},
                    onSignOut = {},
                    onOpenAuth = { openAuthCalled = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Account & Cloud Sync").assertIsDisplayed()
        composeTestRule.onNodeWithText("Local Guest Vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("On-device · Encrypted").assertIsDisplayed()
        composeTestRule.onNodeWithText("Guest").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign In or Register").assertIsDisplayed()

        composeTestRule.onNodeWithText("SYNC STATUS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cloud Freshness").assertIsDisplayed()
        composeTestRule.onNodeWithText("Not yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Network").assertIsDisplayed()
        composeTestRule.onNodeWithText("Connected").assertIsDisplayed()
        composeTestRule.onNodeWithText("Backend").assertIsDisplayed()
        composeTestRule.onNodeWithText("Supabase PostgreSQL").assertIsDisplayed()
        composeTestRule.onNodeWithText("Security").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enforced / RLS").assertIsDisplayed()

        composeTestRule.onNodeWithText("Sign In or Register").performClick()
        assertTrue(openAuthCalled)
    }

    @Test
    fun signedInState_supportsSyncSignOutAndDeleteConfirmation() {
        val user = AuthUser(
            id = "user-1",
            email = "alex@pulse.app",
            displayName = "Alex Morgan",
            isAnonymous = false
        )
        var syncClicked = false
        var signOutClicked = false
        var deleteCalled = false

        composeTestRule.setContent {
            PulseTheme {
                AccountSectionScreen(
                    state = DashboardUiState(
                        currentUser = user,
                        authState = AuthState.Authenticated(user),
                        isOnline = true,
                        lastCloudSyncedEpochMillis = System.currentTimeMillis()
                    ),
                    onBack = {},
                    onSyncCloud = { syncClicked = true },
                    onSignOut = { signOutClicked = true },
                    onOpenAuth = {},
                    onDeleteAccount = { alsoDeleteLocal ->
                        assertFalse(alsoDeleteLocal)
                        deleteCalled = true
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Alex Morgan").assertIsDisplayed()
        composeTestRule.onNodeWithText("alex@pulse.app").assertIsDisplayed()
        composeTestRule.onNodeWithText("Updated just now").assertIsDisplayed()

        composeTestRule.onNodeWithText("Sync Now").performClick()
        assertTrue(syncClicked)

        composeTestRule.onNodeWithText("Sign Out").performClick()
        assertTrue(signOutClicked)

        composeTestRule.onNodeWithText("Delete Account").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Delete account?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Delete").performClick()
        assertTrue(deleteCalled)
    }

    @Test
    fun signedInState_disablesSyncButtonWhileSyncingAndShowsError() {
        val user = AuthUser(
            id = "user-2",
            email = "jamie@pulse.app",
            displayName = null,
            isAnonymous = false
        )

        composeTestRule.setContent {
            PulseTheme {
                AccountSectionScreen(
                    state = DashboardUiState(
                        currentUser = user,
                        authState = AuthState.Authenticated(user),
                        isOnline = false,
                        isCloudSyncing = true,
                        cloudSyncError = "Sync timed out at https://hidden.supabase.co/rest"
                    ),
                    onBack = {},
                    onSyncCloud = {},
                    onSignOut = {},
                    onOpenAuth = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Syncing...").assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_sync_now_button").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Sync timed out at").assertIsDisplayed()
    }
}
