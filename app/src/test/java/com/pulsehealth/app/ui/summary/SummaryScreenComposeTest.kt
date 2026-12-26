package com.pulsehealth.app.ui.summary

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.dp
import com.pulsehealth.app.data.DailyHydrationProgress
import com.pulsehealth.app.data.DashboardMetrics
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.data.DataSource
import com.pulsehealth.app.data.TimeRange
import com.pulsehealth.app.data.WeeklyDigestCalculator
import com.pulsehealth.app.data.local.MedicationEntity
import com.pulsehealth.app.data.medication.DoseStatus
import com.pulsehealth.app.data.medication.MedicationAdherenceSummary
import com.pulsehealth.app.data.medication.ScheduledDoseItem
import com.pulsehealth.app.data.nutrition.DailyNutritionSummary
import com.pulsehealth.app.ui.theme.PulseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w400dp-h900dp")
class SummaryScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun summaryScreen_rendersHeaderTimeRangeTabsAndProfileButton() {
        var profileClicked = false
        var selectedRange: TimeRange? = null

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
                    onRange = { selectedRange = it },
                    onEdit = {},
                    onProfile = { profileClicked = true },
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
        composeTestRule.onNodeWithText("Week").assertIsDisplayed()
        composeTestRule.onNodeWithText("Month").assertIsDisplayed()

        composeTestRule.onNodeWithText("Week").performClick()
        assertEquals(TimeRange.WEEK, selectedRange)

        composeTestRule.onNodeWithContentDescription("Open profile and settings").performClick()
        assertTrue(profileClicked)
    }

    @Test
    fun summaryScreen_displaysOfflinePill_whenDeviceIsOffline() {
        val offlineState = DashboardUiState(
            metrics = DashboardMetrics(source = DataSource.LOCAL),
            isOnline = false,
            isCloudSyncing = false
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = offlineState,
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

        composeTestRule.onNodeWithText("Offline • Local records safe").assertIsDisplayed()
    }

    @Test
    fun summaryScreen_todayTab_showsPureMinimalSectionsAndHidesWeeklyCards() {
        val now = System.currentTimeMillis()
        val digest = WeeklyDigestCalculator.calculateDemo()
        val state = DashboardUiState(
            metrics = DashboardMetrics(
                steps = 6_147,
                stepGoal = 10_000,
                activeCalories = 374,
                calorieGoal = 500,
                exerciseMinutes = 24,
                standHours = 8,
                waterLiters = 0.0,
                waterGoalLiters = 1.9,
                sleepMinutes = null,
                heartRate = null,
                source = DataSource.HEALTH_CONNECT,
                lastUpdatedEpochMillis = now
            ),
            lastSyncedEpochMillis = now,
            selectedRange = TimeRange.TODAY,
            weeklyWellnessDigest = digest,
            weeklyHydrationProgress = listOf(
                DailyHydrationProgress(LocalDate.now(), "Today", 0.5, 2.0, true)
            )
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    nutritionSummary = DailyNutritionSummary(totalCalories = 0, calorieGoal = 500),
                    onRange = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Health Connect · Just now").assertIsDisplayed()
        composeTestRule.onNodeWithText("Activity").assertIsDisplayed()
        composeTestRule.onNodeWithText("75%").assertIsDisplayed()
        composeTestRule.onNodeWithText("374").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Water").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Heart Rate").assertIsDisplayed()

        composeTestRule.onNodeWithTag("summary_list").performScrollToKey("nutrition")
        composeTestRule.onNodeWithText("Nutrition").assertIsDisplayed()
        composeTestRule.onNodeWithText("Breakfast").assertIsDisplayed()
        composeTestRule.onNodeWithText("Snacks").assertIsDisplayed()

        composeTestRule.onNodeWithText("Weekly Wellness Digest").assertDoesNotExist()
        composeTestRule.onNodeWithText("Weekly Hydration").assertDoesNotExist()
        composeTestRule.onNodeWithText("Daily Wellness Targets").assertDoesNotExist()
        composeTestRule.onNodeWithText("No medications scheduled for today").assertDoesNotExist()
    }

    @Test
    fun summaryScreen_waterQuickAdd_logs250MlInOneTap() {
        var addedMl = 0
        val state = DashboardUiState(
            metrics = DashboardMetrics(waterLiters = 0.0, waterGoalLiters = 1.9),
            selectedRange = TimeRange.TODAY
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onRange = {},
                    onWater = { addedMl = it },
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Quick add 250 milliliters of water").performClick()
        assertEquals(250, addedMl)
    }

    @Test
    fun summaryScreen_medsCard_rendersWhenScheduled_withTakeAndSkipActions() {
        var takenId = ""
        var skippedId = ""
        val med1 = MedicationEntity(
            id = "med_1",
            name = "Vitamin D3",
            dosage = 2000.0,
            unit = "IU",
            frequency = "DAILY",
            scheduledTimes = "08:00",
            instructions = "Take with food",
            colorHex = "#0D5C58",
            isActive = true,
            createdAtEpochMillis = 1000L
        )
        val med2 = MedicationEntity(
            id = "med_2",
            name = "Magnesium",
            dosage = 250.0,
            unit = "mg",
            frequency = "DAILY",
            scheduledTimes = "21:00",
            instructions = "Before bed",
            colorHex = "#7C3AED",
            isActive = true,
            createdAtEpochMillis = 1000L
        )
        val schedule = listOf(
            ScheduledDoseItem(med1, 1731600000000L, "08:00 AM", DoseStatus.PENDING),
            ScheduledDoseItem(med2, 1731646800000L, "09:00 PM", DoseStatus.PENDING)
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = DashboardUiState(selectedRange = TimeRange.TODAY),
                    contentPadding = PaddingValues(0.dp),
                    medicationSchedule = schedule,
                    medicationAdherence = MedicationAdherenceSummary(2, 0, 0, 100, 0),
                    onTakeMedicationDose = { id, _ -> takenId = id },
                    onSkipMedicationDose = { id, _ -> skippedId = id },
                    onRange = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("summary_list").performScrollToKey("medications")
        composeTestRule.onNodeWithText("Meds").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vitamin D3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("take_dose_med_1").performScrollTo().performClick()
        assertEquals("med_1", takenId)

        composeTestRule.onNodeWithTag("skip_dose_med_2").performScrollTo().performClick()
        assertEquals("med_2", skippedId)
    }

    @Test
    fun summaryScreen_weekTab_showsWeeklyDigestAndWeeklyHydration() {
        val digest = WeeklyDigestCalculator.calculateDemo()
        val state = DashboardUiState(
            metrics = DashboardMetrics.demo(),
            selectedRange = TimeRange.WEEK,
            weeklyWellnessDigest = digest,
            weeklyHydrationProgress = listOf(
                DailyHydrationProgress(LocalDate.now(), "Today", 1.5, 2.0, true)
            )
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onRange = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Weekly Wellness Digest").assertIsDisplayed()
        composeTestRule.onNodeWithText("${digest.consistencyScore}% Score").assertIsDisplayed()
        composeTestRule.onNodeWithTag("summary_list").performScrollToKey("hydration")
        composeTestRule.onNodeWithText("Weekly Hydration").assertIsDisplayed()
    }

    @Test
    fun summaryScreen_monthTab_showsDailyTargetsWithAdjustButton() {
        var wizardOpened = false
        val state = DashboardUiState(
            metrics = DashboardMetrics.demo(),
            selectedRange = TimeRange.MONTH
        )

        composeTestRule.setContent {
            PulseTheme {
                SummaryScreen(
                    state = state,
                    contentPadding = PaddingValues(0.dp),
                    onOpenGoalWizard = { wizardOpened = true },
                    onRange = {},
                    onProfile = {},
                    onDetail = {},
                    onExitDemo = {},
                    onRetry = {},
                    onDismissError = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("summary_list").performScrollToKey("month_goals")
        composeTestRule.onNodeWithText("Daily Wellness Targets").assertIsDisplayed()
        composeTestRule.onNodeWithText("Adjust").performClick()
        assertTrue(wizardOpened)
    }

    @Test
    fun weeklyDigestCard_rendersConsistencyScoreAndPillarsWithoutVerboseSentence() {
        val digest = WeeklyDigestCalculator.calculateDemo()

        composeTestRule.setContent {
            PulseTheme {
                WeeklyDigestCard(digest = digest)
            }
        }

        composeTestRule.onNodeWithText("Weekly Wellness Digest").assertIsDisplayed()
        composeTestRule.onNodeWithText("${digest.consistencyScore}% Score").assertIsDisplayed()
        composeTestRule.onNodeWithText("STEPS TOTAL").assertIsDisplayed()
        composeTestRule.onNodeWithText("WATER TOTAL").assertIsDisplayed()
        composeTestRule.onNodeWithText(digest.milestoneMessage).assertDoesNotExist()
    }
}
