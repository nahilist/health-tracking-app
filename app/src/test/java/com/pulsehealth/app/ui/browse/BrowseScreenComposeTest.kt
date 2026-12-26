package com.pulsehealth.app.ui.browse

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h1400dp")
class BrowseScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun browseScreen_rendersMinimalHeaderFilterChipsAndSections() {
        composeTestRule.setContent {
            PulseTheme {
                BrowseScreen(
                    padding = PaddingValues(0.dp),
                    metrics = DashboardMetrics.demo(),
                    onOpen = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Browse").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search...").assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Activity category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Vitals category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Sleep category").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Hydration category").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Sleep").assertCountEquals(2)

        composeTestRule.onNodeWithText("ACTIVITY").assertIsDisplayed()
        composeTestRule.onNodeWithText("VITALS").assertIsDisplayed()
        composeTestRule.onNodeWithText("SLEEP").assertIsDisplayed()
        composeTestRule.onNodeWithText("HYDRATION").assertIsDisplayed()

        composeTestRule.onNodeWithText("Activity Overview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertIsDisplayed()
        composeTestRule.onNodeWithText("8,432 steps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Resting Heart Rate").assertIsDisplayed()
        composeTestRule.onNodeWithText("62 bpm").assertIsDisplayed()
        composeTestRule.onNodeWithText("Blood Pressure").assertIsDisplayed()
        composeTestRule.onNodeWithText("120 / 80 mmHg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Water").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.50 L").assertIsDisplayed()

        composeTestRule.onNodeWithText("Health categories & measurements").assertDoesNotExist()
        composeTestRule.onNodeWithText("Systolic & diastolic cardiovascular tracking").assertDoesNotExist()
    }

    @Test
    fun browseScreen_filtersByCategoryAndNavigatesOnRowClick() {
        var openedId = ""

        composeTestRule.setContent {
            PulseTheme {
                BrowseScreen(
                    padding = PaddingValues(0.dp),
                    metrics = DashboardMetrics(),
                    onOpen = { openedId = it }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Vitals category").performClick()
        composeTestRule.onNodeWithText("Resting Heart Rate").assertIsDisplayed()
        composeTestRule.onNodeWithText("Blood Pressure").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertDoesNotExist()

        composeTestRule.onNodeWithText("Blood Pressure").performClick()
        assertEquals("Blood pressure", openedId)
    }

    @Test
    fun browseScreen_searchFiltersMetricsAndShowsEmptyState() {
        composeTestRule.setContent {
            PulseTheme {
                BrowseScreen(
                    padding = PaddingValues(0.dp),
                    metrics = DashboardMetrics(),
                    onOpen = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Search health metrics").performTextInput("water")
        composeTestRule.onNodeWithText("Water").assertIsDisplayed()
        composeTestRule.onNodeWithText("0.0 L").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertDoesNotExist()

        composeTestRule.onNodeWithContentDescription("Clear search").performClick()
        composeTestRule.onNodeWithContentDescription("Search health metrics").performTextInput("zzzz")
        composeTestRule.onNodeWithText("No matches").assertIsDisplayed()
    }
}
