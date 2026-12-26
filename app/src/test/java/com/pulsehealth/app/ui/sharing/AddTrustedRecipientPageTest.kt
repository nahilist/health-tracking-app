package com.pulsehealth.app.ui.sharing

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pulsehealth.app.data.ShareDuration
import com.pulsehealth.app.data.ShareRelationship
import com.pulsehealth.app.data.TrustedContact
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp")
class AddTrustedRecipientPageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun addTrustedRecipientContent_rendersMinimalHeaderAndAllSections() {
        composeTestRule.setContent {
            PulseTheme {
                AddTrustedRecipientContent(
                    onDismiss = {},
                    onConfirm = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Share Health Data").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()
        composeTestRule.onNodeWithText("Share").assertIsDisplayed()

        composeTestRule.onNodeWithText("RECIPIENT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Recipient Name *").assertIsDisplayed()
        composeTestRule.onNodeWithText("Doctor").assertIsDisplayed()
        composeTestRule.onNodeWithText("Family").assertIsDisplayed()
        composeTestRule.onNodeWithText("Partner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Coach").assertIsDisplayed()
        composeTestRule.onNodeWithText("Friend").assertIsDisplayed()

        composeTestRule.onAllNodesWithText("METRICS (4)").onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Active Calories").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exercise Minutes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stand Hours").assertIsDisplayed()
        composeTestRule.onNodeWithText("Activity Overview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Heart Rate").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hydration").assertIsDisplayed()

        composeTestRule.onNodeWithText("DURATION").assertIsDisplayed()
        composeTestRule.onNodeWithText("7 Days").assertIsDisplayed()
        composeTestRule.onNodeWithText("30 Days").assertIsDisplayed()
        composeTestRule.onNodeWithText("Forever").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Authorize and save trusted recipient").assertIsNotEnabled()
    }

    @Test
    fun addTrustedRecipientContent_authorizesSuccessfullyWithSelectedInputs() {
        var confirmedName: String? = null
        var confirmedRelationship: ShareRelationship? = null
        var confirmedMetrics: Set<String>? = null
        var confirmedDuration: ShareDuration? = null

        composeTestRule.setContent {
            PulseTheme {
                AddTrustedRecipientContent(
                    onDismiss = {},
                    onConfirm = { name, rel, _, metrics, duration ->
                        confirmedName = name
                        confirmedRelationship = rel
                        confirmedMetrics = metrics
                        confirmedDuration = duration
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Name").performTextInput("Dr. House")
        composeTestRule.onNodeWithText("Family").performClick()
        composeTestRule.onNodeWithText("Forever").performClick()

        val authorizeButton = composeTestRule.onNodeWithContentDescription("Authorize and save trusted recipient")
        authorizeButton.assertIsEnabled()
        authorizeButton.performClick()

        assertEquals("Dr. House", confirmedName)
        assertEquals(ShareRelationship.FAMILY, confirmedRelationship)
        assertNotNull(confirmedMetrics)
        val metrics = confirmedMetrics ?: emptySet()
        assertTrue(metrics.contains("Steps"))
        assertTrue(metrics.contains("Heart rate"))
        assertEquals(ShareDuration.INDEFINITE, confirmedDuration)
    }

    @Test
    fun addTrustedRecipientContent_quickActionButtons_modifySelection() {
        composeTestRule.setContent {
            PulseTheme {
                AddTrustedRecipientContent(
                    onDismiss = {},
                    onConfirm = { _, _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("All").performClick()
        composeTestRule.onAllNodesWithText("METRICS (8)").onFirst().assertIsDisplayed()

        composeTestRule.onNodeWithText("Essential").performClick()
        composeTestRule.onAllNodesWithText("METRICS (4)").onFirst().assertIsDisplayed()
    }

    @Test
    fun editMetricsBottomSheet_updatesPermissionsAndSaves() {
        val contact = TrustedContact.create(
            name = "Dr. Lisa Cuddy",
            relationship = ShareRelationship.DOCTOR,
            contactIdentifier = "cuddy@princeton.org",
            sharedMetrics = setOf("Heart rate", "Steps"),
            duration = ShareDuration.ONE_MONTH
        )

        var savedMetrics: Set<String>? = null

        composeTestRule.setContent {
            PulseTheme {
                EditMetricsBottomSheet(
                    contact = contact,
                    onDismiss = {},
                    onSave = { savedMetrics = it }
                )
            }
        }

        composeTestRule.onNodeWithText("Edit Permissions").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dr. Lisa Cuddy").assertIsDisplayed()
        composeTestRule.onNodeWithText("METRICS (2)").assertIsDisplayed()

        composeTestRule.onNodeWithText("All").performClick()
        composeTestRule.onNodeWithText("METRICS (8)").assertIsDisplayed()

        composeTestRule.onNodeWithText("Save Permissions").performClick()

        assertNotNull(savedMetrics)
        val updated = savedMetrics ?: emptySet()
        assertEquals(8, updated.size)
        assertTrue(updated.contains("Sleep"))
        assertTrue(updated.contains("Water"))
    }
}
