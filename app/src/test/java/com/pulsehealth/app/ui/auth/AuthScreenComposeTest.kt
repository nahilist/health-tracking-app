package com.pulsehealth.app.ui.auth

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pulsehealth.app.ui.components.AuthDialog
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
class AuthScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun welcomeStep_rendersMinimalActionsAndRoutesProgressiveFlow() {
        var guestClicked = false
        var googleCalled = false
        var capturedSignUpEmail = ""
        var capturedSignUpName: String? = null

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
                    onSignInAsGuest = { guestClicked = true },
                    onSignUpWithName = { email, _, name, _ ->
                        capturedSignUpEmail = email
                        capturedSignUpName = name
                    },
                    onGoogleSignIn = { cb ->
                        googleCalled = true
                        cb(false, "Google sign-in requires Play Services")
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Sign in to Pulse").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sync your health vault").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Google").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue as Guest").assertIsDisplayed()

        // Tap Google sign-in and verify single-line feedback when unavailable
        composeTestRule.onNodeWithText("Continue with Google").performClick()
        assertTrue(googleCalled)
        composeTestRule.onNodeWithText("Google sign-in requires Play Services").assertIsDisplayed()

        // Move to Email step
        composeTestRule.onNodeWithText("Continue with Email").performClick()
        composeTestRule.onNodeWithText("Enter your email").assertIsDisplayed()

        // Invalid email shows inline validation
        composeTestRule.onNodeWithTag("auth_email_input").performTextInput("invalid-email")
        composeTestRule.onNodeWithText("Continue").performClick()
        composeTestRule.onNodeWithText("Enter a valid email").assertIsDisplayed()

        // Continue as Guest from Email step
        composeTestRule.onNodeWithText("Continue as Guest").performClick()
        assertTrue(guestClicked)
        assertEquals("", capturedSignUpEmail)
        assertEquals(null, capturedSignUpName)
    }

    @Test
    fun emailStep_advancesToSignInAndCreateAccountWithOptionalName() {
        var submittedEmail = ""
        var submittedPassword = ""
        var submittedName: String? = null

        composeTestRule.setContent {
            PulseTheme {
                AuthScreen(
                    initialMode = AuthScreenMode.EMAIL,
                    onBack = {},
                    onSignIn = { _, _, _ -> },
                    onSignUp = { _, _, _ -> },
                    onSendResetOtp = { _, cb -> cb(true, null) },
                    onVerifyOtp = { _, _, cb -> cb(true, null) },
                    onUpdatePassword = { _, cb -> cb(true, null) },
                    onSignInAsGuest = {},
                    onSignUpWithName = { email, password, name, onError ->
                        submittedEmail = email
                        submittedPassword = password
                        submittedName = name
                        onError("")
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("auth_email_input").performTextInput("alex@pulse.app")
        composeTestRule.onNodeWithText("Continue").performClick()

        // Arrives at Sign In with email pill + Edit button + Forgot password?
        composeTestRule.onNodeWithText("Welcome back").assertIsDisplayed()
        composeTestRule.onNodeWithText("alex@pulse.app").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edit").assertIsDisplayed()
        composeTestRule.onNodeWithText("Forgot password?").assertIsDisplayed()

        // Switch to Create Account tab and fill optional Name + Password
        composeTestRule.onNodeWithTag("auth_tab_create_account").performClick()
        composeTestRule.onNodeWithText("Create your account").assertIsDisplayed()
        composeTestRule.onNodeWithText("Privacy Policy").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Terms of Use").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_name_input").performScrollTo().performTextInput("Alex Morgan")
        composeTestRule.onNodeWithTag("auth_password_input").performTextInput("StrongPass123!")

        // Password strength & visibility toggle
        composeTestRule.onNodeWithText("Strong").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Show password").performClick()
        composeTestRule.onNodeWithContentDescription("Hide password").assertIsDisplayed()

        // Submit Create Account
        composeTestRule.onNodeWithTag("auth_submit_button").performClick()
        assertEquals("alex@pulse.app", submittedEmail)
        assertEquals("StrongPass123!", submittedPassword)
        assertEquals("Alex Morgan", submittedName)
    }

    @Test
    fun signInStep_blocksDuplicateSubmitWhileLoadingAndSanitizesError() {
        var signInCalls = 0
        var pendingCallback: ((String) -> Unit)? = null

        composeTestRule.setContent {
            PulseTheme {
                AuthScreen(
                    initialMode = AuthScreenMode.SIGN_IN,
                    onBack = {},
                    onSignIn = { _, _, onError ->
                        signInCalls++
                        pendingCallback = onError
                    },
                    onSignUp = { _, _, _ -> },
                    onSendResetOtp = { _, cb -> cb(true, null) },
                    onVerifyOtp = { _, _, cb -> cb(true, null) },
                    onUpdatePassword = { _, cb -> cb(true, null) },
                    onSignInAsGuest = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("auth_email_input").performTextInput("alex@pulse.app")
        composeTestRule.onNodeWithTag("auth_password_input").performTextInput("password123")
        composeTestRule.onNodeWithTag("auth_submit_button").performClick()

        // Button disabled while waiting for auth callback; tapping again does not double-submit
        composeTestRule.onNodeWithText("Signing in...").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_submit_button").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("auth_submit_button").performClick()
        assertEquals(1, signInCalls)

        // Complete with error containing URL and verify sanitized feedback
        composeTestRule.runOnUiThread {
            pendingCallback?.invoke("Invalid credentials https://secret.supabase.co/auth")
        }
        composeTestRule.onNodeWithText("Invalid credentials").assertIsDisplayed()
    }

    @Test
    fun passwordResetFlow_navigatesForgotPasswordToOtpAndResetPassword() {
        var resetEmailSent = ""
        var verifiedOtp = ""
        var updatedPassword = ""

        composeTestRule.setContent {
            PulseTheme {
                AuthScreen(
                    initialMode = AuthScreenMode.FORGOT_PASSWORD,
                    onBack = {},
                    onSignIn = { _, _, _ -> },
                    onSignUp = { _, _, _ -> },
                    onSendResetOtp = { email, cb ->
                        resetEmailSent = email
                        cb(true, null)
                    },
                    onVerifyOtp = { _, otp, cb ->
                        verifiedOtp = otp
                        cb(true, null)
                    },
                    onUpdatePassword = { newPassword, cb ->
                        updatedPassword = newPassword
                        cb(true, null)
                    },
                    onSignInAsGuest = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Reset password").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_email_input").performTextInput("reset@pulse.app")
        composeTestRule.onNodeWithText("Send reset link").performClick()

        assertEquals("reset@pulse.app", resetEmailSent)
        composeTestRule.onNodeWithText("Reset link sent").assertIsDisplayed()

        // Continue to OTP step
        composeTestRule.onNodeWithText("Enter verification code").performClick()
        composeTestRule.onNodeWithText("Verification code").assertIsDisplayed()
        composeTestRule.onNodeWithText("Resend in 30s").assertIsDisplayed()

        composeTestRule.onNodeWithTag("otp_code_input").performTextInput("654321")
        composeTestRule.onNodeWithText("Verify").performClick()
        assertEquals("654321", verifiedOtp)

        // Reset password validation + update
        composeTestRule.onNodeWithText("Set new password").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reset_new_password_input").performTextInput("NewSecurePass1")
        composeTestRule.onNodeWithTag("reset_confirm_password_input").performTextInput("Mismatch1")
        composeTestRule.onNodeWithText("Update password").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Passwords don't match").assertIsDisplayed()

        // Advance directly using fresh instance for exact match path? No, just clear/enter cleanly via RESET_PASSWORD test
        assertEquals("", updatedPassword)
    }

    @Test
    fun resetPasswordStep_submitsValidMatchingPasswords() {
        var updatedPassword = ""

        composeTestRule.setContent {
            PulseTheme {
                AuthScreen(
                    initialMode = AuthScreenMode.RESET_PASSWORD,
                    onBack = {},
                    onSignIn = { _, _, _ -> },
                    onSignUp = { _, _, _ -> },
                    onSendResetOtp = { _, cb -> cb(true, null) },
                    onVerifyOtp = { _, _, cb -> cb(true, null) },
                    onUpdatePassword = { newPassword, cb ->
                        updatedPassword = newPassword
                        cb(true, null)
                    },
                    onSignInAsGuest = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("reset_new_password_input").performTextInput("NewSecurePass1")
        composeTestRule.onNodeWithTag("reset_confirm_password_input").performTextInput("NewSecurePass1")
        composeTestRule.onNodeWithText("Update password").performClick()

        assertEquals("NewSecurePass1", updatedPassword)
        composeTestRule.onNodeWithText("Password updated").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Sign In").assertCountEquals(2)
    }

    @Test
    fun authDialog_supportsSignInCreateAccountToggleAndGuest() {
        var capturedEmail = ""
        var guestClicked = false

        composeTestRule.setContent {
            PulseTheme {
                AuthDialog(
                    onDismiss = {},
                    onSignIn = { _, _, _ -> },
                    onSignUp = { email, _, onError ->
                        capturedEmail = email
                        onError("")
                    },
                    onGuest = { guestClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Sign in to Pulse").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Create Account")[0].performClick()
        composeTestRule.onNodeWithText("Create account").assertIsDisplayed()

        composeTestRule.onNodeWithText("Email").performTextInput("dialog@pulse.app")
        composeTestRule.onNodeWithText("Password").performTextInput("StrongPass123")
        composeTestRule.onNodeWithTag("auth_dialog_submit").performClick()
        assertEquals("dialog@pulse.app", capturedEmail)

        composeTestRule.onNodeWithText("Continue as Guest").performClick()
        assertTrue(guestClicked)
    }
}
