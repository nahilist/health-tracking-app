package com.pulsehealth.app.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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
class OnboardingScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun fullProgressiveOnboarding_completesConsentProfileSecurityAndHealthConnect() {
        var guestSignedIn = false
        var consentRecorded = false
        var marketingOptInSaved = false
        var savedName: String? = null
        var savedHeightCm: Double? = null
        var biometricEnabled = false
        var permissionsRequested = false
        var completed = false

        composeTestRule.setContent {
            PulseTheme {
                OnboardingScreen(
                    onComplete = { completed = true },
                    onRequestPermissions = { permissionsRequested = true },
                    onContinueAsGuest = { guestSignedIn = true },
                    onRecordConsent = { marketing ->
                        consentRecorded = true
                        marketingOptInSaved = marketing
                    },
                    onSaveProfile = { name, _, _, heightCm, _ ->
                        savedName = name
                        savedHeightCm = heightCm
                    },
                    onEnableBiometricLock = { biometricEnabled = true }
                )
            }
        }

        // Step 0: Value Carousel
        composeTestRule.onNodeWithText("Your private health vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Get started").performClick()

        // Step 1: Account Choice -> Continue as Guest
        composeTestRule.onNodeWithText("Choose how to start").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue as Guest").performClick()
        assertTrue(guestSignedIn)

        // Step 2: Explicit Consent Gate (Continue disabled until required boxes checked)
        composeTestRule.onNodeWithText("Your health data & terms").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_consent_continue").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("consent_privacy_checkbox").performClick()
        composeTestRule.onNodeWithTag("onboarding_consent_continue").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("consent_terms_checkbox").performClick()
        composeTestRule.onNodeWithTag("consent_marketing_checkbox").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("onboarding_consent_continue").performScrollTo().assertIsEnabled()
        composeTestRule.onNodeWithTag("onboarding_consent_continue").performClick()

        assertTrue(consentRecorded)
        assertTrue(marketingOptInSaved)

        // Step 3: Profile Setup
        composeTestRule.onNodeWithText("Set up your profile").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_name_input").performTextInput("Jordan")
        composeTestRule.onNodeWithTag("profile_height_input").performTextInput("178")
        composeTestRule.onNodeWithText("Continue").performScrollTo().performClick()

        assertEquals("Jordan", savedName)
        assertEquals(178.0, savedHeightCm!!, 0.01)

        // Step 4: Biometric Security Opt-in
        composeTestRule.onNodeWithText("Protect with Biometric Lock").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enable Biometric Lock").performClick()
        assertTrue(biometricEnabled)

        // Step 5: Health Connect Priming
        composeTestRule.onNodeWithText("Sync Health Connect").assertIsDisplayed()
        composeTestRule.onNodeWithText("Steps & Active Calories").assertIsDisplayed()
        composeTestRule.onNodeWithText("Connect Health Connect").performClick()

        assertTrue(permissionsRequested)
        assertTrue(completed)
    }

    @Test
    fun onboardingSkip_exitsImmediately() {
        var completed = false

        composeTestRule.setContent {
            PulseTheme {
                OnboardingScreen(
                    onComplete = { completed = true },
                    onRequestPermissions = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Skip").performClick()
        assertTrue(completed)
    }
}
