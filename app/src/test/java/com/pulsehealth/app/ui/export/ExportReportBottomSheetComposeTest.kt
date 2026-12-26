package com.pulsehealth.app.ui.export

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pulsehealth.app.data.export.ReportFormat
import com.pulsehealth.app.data.export.ReportSectionConfig
import com.pulsehealth.app.data.export.ReportTimeRange
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w400dp-h900dp")
class ExportReportBottomSheetComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun exportReportBottomSheet_rendersMinimalFormatPeriodAndSections() {
        composeTestRule.setContent {
            PulseTheme {
                ExportReportBottomSheet(
                    onDismiss = {},
                    onGenerateAndShare = { _, _, _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithText("Export Health Report").assertIsDisplayed()
        composeTestRule.onNodeWithText("PDF").assertIsDisplayed()
        composeTestRule.onNodeWithText("CSV").assertIsDisplayed()
        composeTestRule.onNodeWithText("7D").assertIsDisplayed()
        composeTestRule.onNodeWithText("30D").assertIsDisplayed()
        composeTestRule.onNodeWithText("90D").assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vitals").assertIsDisplayed()
        composeTestRule.onNodeWithText("Activity").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hydration").assertIsDisplayed()
        composeTestRule.onNodeWithText("Export PDF").assertIsDisplayed()
    }

    @Test
    fun exportReportBottomSheet_switchesFormatAndInvokesCallback() {
        var generatedFormat: ReportFormat? = null
        var generatedRange: ReportTimeRange? = null
        var generatedConfig: ReportSectionConfig? = null

        composeTestRule.setContent {
            PulseTheme {
                ExportReportBottomSheet(
                    onDismiss = {},
                    onGenerateAndShare = { format, range, config, _ ->
                        generatedFormat = format
                        generatedRange = range
                        generatedConfig = config
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("CSV").performClick()
        composeTestRule.onNodeWithText("Export CSV").assertIsDisplayed()

        composeTestRule.onNodeWithText("7D").performClick()
        composeTestRule.onNodeWithText("Export CSV").performClick()

        assertEquals(ReportFormat.CSV, generatedFormat)
        assertEquals(ReportTimeRange.LAST_7_DAYS, generatedRange)
        assertTrue(generatedConfig?.includeVitals == true)
        assertTrue(generatedConfig?.includeWorkouts == true)
        assertTrue(generatedConfig?.includeSleep == true)
        assertTrue(generatedConfig?.includeHydration == true)
    }
}
