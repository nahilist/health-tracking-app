package com.pulsehealth.app.ui.sharing

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.ExportedHealthPackage
import com.pulsehealth.app.data.ShareDuration
import com.pulsehealth.app.data.ShareRelationship
import com.pulsehealth.app.data.TrustedContact
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp")
class SharingScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sharingScreen_rendersMinimalEmptyStateAndTopActions() {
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
                        ExportedHealthPackage(periodRange = "Today", sharedMetrics = emptyMap())
                    },
                    onFormatShareText = { "" }
                )
            }
        }

        composeTestRule.onNodeWithText("Sharing").assertIsDisplayed()
        composeTestRule.onNodeWithText("Encrypted · Invite only").assertIsDisplayed()
        composeTestRule.onNodeWithText("Add Contact").assertIsDisplayed()
        composeTestRule.onNodeWithText("Export Report").assertIsDisplayed()
        composeTestRule.onNodeWithText("TRUSTED RECIPIENTS (0)").assertIsDisplayed()
        composeTestRule.onNodeWithText("No active shares").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tap Add Contact to share").assertIsDisplayed()
    }

    @Test
    fun sharingScreen_contactCardRendersFlowChipsAndActions() {
        var revokedId = ""
        val contact = TrustedContact.create(
            name = "Dr. Sarah Chen",
            relationship = ShareRelationship.DOCTOR,
            contactIdentifier = "chen@clinic.org",
            sharedMetrics = setOf("Steps", "Heart rate", "Sleep", "Water"),
            duration = ShareDuration.INDEFINITE
        )

        composeTestRule.setContent {
            PulseTheme {
                SharingScreen(
                    state = DashboardUiState(trustedContacts = listOf(contact)),
                    padding = PaddingValues(0.dp),
                    onAddContact = { _, _, _, _, _ -> },
                    onUpdateMetrics = { _, _ -> },
                    onRevokeContact = { revokedId = it },
                    onDeleteContact = {},
                    onExportPackage = { _, _, _ ->
                        ExportedHealthPackage(periodRange = "Today", sharedMetrics = emptyMap())
                    },
                    onFormatShareText = { "" }
                )
            }
        }

        composeTestRule.onNodeWithText("Dr. Sarah Chen").assertIsDisplayed()
        composeTestRule.onNodeWithText("Doctor · chen@clinic.org").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Heart Rate").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hydration").assertIsDisplayed()
        composeTestRule.onNodeWithText("Forever").assertIsDisplayed()

        composeTestRule.onNodeWithText("Revoke").performClick()
        assertEquals(contact.id, revokedId)
    }
}
