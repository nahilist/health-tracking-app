package com.pulsehealth.app.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.ui.components.PolicyDocumentType
import com.pulsehealth.app.ui.components.PolicyPreviewDialog
import kotlinx.coroutines.delay

enum class AuthScreenMode {
    WELCOME,
    EMAIL,
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD,
    VERIFY_OTP,
    RESET_PASSWORD
}

private val EmailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun isValidAuthEmail(email: String): Boolean =
    EmailPattern.matches(email.trim())

internal fun sanitizeAuthErrorForUi(raw: String?): String? {
    val cleaned = raw
        ?.replace(Regex("https?://\\S+"), "")
        ?.replace(Regex("(?i)(bearer|apikey|authorization)\\s*[:=]?\\s*\\S+"), "")
        ?.replace(Regex("\\s+"), " ")
        ?.trim()
    return cleaned?.takeIf { it.isNotEmpty() }
}

private fun calculatePasswordStrength(password: String): Int {
    if (password.isEmpty()) return 0
    var score = 0
    if (password.length >= 8) score++
    if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
    if (password.any { it.isDigit() } || password.any { !it.isLetterOrDigit() }) score++
    return score.coerceIn(1, 3)
}

/**
 * Progressive single-focus authentication screen for Pulse Health.
 */
@Composable
fun AuthScreen(
    initialMode: AuthScreenMode = AuthScreenMode.WELCOME,
    onBack: () -> Unit,
    onSignIn: (email: String, password: String, onError: (String) -> Unit) -> Unit,
    onSignUp: (email: String, password: String, onError: (String) -> Unit) -> Unit,
    onSendResetOtp: (email: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onVerifyOtp: (email: String, otp: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onUpdatePassword: (newPassword: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSignInAsGuest: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onBiometricSignIn: () -> Unit = {},
    onSignUpWithName: ((email: String, password: String, displayName: String?, onError: (String) -> Unit) -> Unit)? = null,
    onGoogleSignIn: ((onResult: (Boolean, String?) -> Unit) -> Unit)? = null
) {
    var mode by rememberSaveable(initialMode) { mutableStateOf(initialMode) }
    var email by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var otpCode by rememberSaveable { mutableStateOf("") }
    var cameFromEmailStep by rememberSaveable { mutableStateOf(false) }

    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var resetSent by remember { mutableStateOf(false) }
    var resendSecondsLeft by remember { mutableIntStateOf(0) }
    var resendEpoch by remember { mutableIntStateOf(0) }
    var openPolicy by remember { mutableStateOf<PolicyDocumentType?>(null) }

    LaunchedEffect(mode, resendEpoch) {
        if (mode == AuthScreenMode.VERIFY_OTP && resendSecondsLeft > 0) {
            while (resendSecondsLeft > 0) {
                delay(1000L)
                resendSecondsLeft--
            }
        }
    }

    val navigateBack: () -> Unit = {
        errorMessage = null
        statusMessage = null
        when (mode) {
            AuthScreenMode.WELCOME -> onBack()
            AuthScreenMode.EMAIL -> {
                if (initialMode == AuthScreenMode.WELCOME) {
                    mode = AuthScreenMode.WELCOME
                } else {
                    onBack()
                }
            }
            AuthScreenMode.SIGN_IN -> {
                if (cameFromEmailStep) {
                    mode = AuthScreenMode.EMAIL
                } else if (initialMode == AuthScreenMode.WELCOME) {
                    mode = AuthScreenMode.WELCOME
                } else {
                    onBack()
                }
            }
            AuthScreenMode.SIGN_UP -> {
                if (initialMode == AuthScreenMode.SIGN_UP) {
                    onBack()
                } else {
                    mode = AuthScreenMode.SIGN_IN
                }
            }
            AuthScreenMode.FORGOT_PASSWORD -> {
                resetSent = false
                mode = AuthScreenMode.SIGN_IN
            }
            AuthScreenMode.VERIFY_OTP -> {
                otpCode = ""
                mode = AuthScreenMode.FORGOT_PASSWORD
            }
            AuthScreenMode.RESET_PASSWORD -> {
                confirmPassword = ""
                mode = AuthScreenMode.VERIFY_OTP
            }
        }
    }

    BackHandler(onBack = navigateBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AuthCardSurface,
                    border = BorderStroke(1.dp, AuthHairlineBorder),
                    shadowElevation = 0.dp
                ) {
                    IconButton(
                        onClick = navigateBack,
                        enabled = !isLoading,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = AuthPrimaryInk
                        )
                    }
                }

                if (mode != AuthScreenMode.WELCOME) {
                    PulseBrandHeaderArt(
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder),
                shadowElevation = 0.dp
            ) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "auth_step_transition"
                ) { currentMode ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (currentMode) {
                            AuthScreenMode.WELCOME -> {
                                PulseBrandHeaderArt(compact = false)

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(text = "Sign in to Pulse")
                                    AuthStepSubtitle(text = "Sync your health vault")
                                }

                                GoogleContinueButton(
                                    enabled = !isLoading,
                                    onClick = {
                                        if (isLoading) return@GoogleContinueButton
                                        errorMessage = null
                                        statusMessage = null
                                        if (onGoogleSignIn != null) {
                                            isLoading = true
                                            onGoogleSignIn { success, msg ->
                                                isLoading = false
                                                if (!success) {
                                                    errorMessage = sanitizeAuthErrorForUi(msg)
                                                        ?: "Google sign-in unavailable"
                                                }
                                            }
                                        } else {
                                            statusMessage = "Google sign-in unavailable"
                                        }
                                    }
                                )

                                AuthPrimaryButton(
                                    text = "Continue with Email",
                                    isLoading = false,
                                    enabled = !isLoading,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Email,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = Color.White
                                        )
                                    },
                                    onClick = {
                                        errorMessage = null
                                        statusMessage = null
                                        mode = AuthScreenMode.EMAIL
                                    }
                                )

                                statusMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = false)
                                }
                                errorMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = true)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = AuthHairlineBorder
                                    )
                                    Text(
                                        text = "or",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AuthMutedInk,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = AuthHairlineBorder
                                    )
                                }

                                AuthGuestButton(
                                    enabled = !isLoading,
                                    onClick = {
                                        errorMessage = null
                                        statusMessage = null
                                        onSignInAsGuest()
                                    }
                                )
                            }

                            AuthScreenMode.EMAIL -> {
                                val focusManager = LocalFocusManager.current
                                val continueWithEmail: () -> Unit = {
                                    focusManager.clearFocus()
                                    val trimmed = email.trim()
                                    if (trimmed.isEmpty()) {
                                        errorMessage = "Enter your email"
                                    } else if (!isValidAuthEmail(trimmed)) {
                                        errorMessage = "Enter a valid email"
                                    } else {
                                        email = trimmed
                                        errorMessage = null
                                        statusMessage = null
                                        cameFromEmailStep = true
                                        mode = AuthScreenMode.SIGN_IN
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(text = "Enter your email")
                                    AuthStepSubtitle(text = "Continue to your Pulse account")
                                }

                                AuthEmailField(
                                    value = email,
                                    onValueChange = {
                                        email = it
                                        errorMessage = null
                                    },
                                    isError = errorMessage != null,
                                    imeAction = ImeAction.Next,
                                    onImeAction = continueWithEmail
                                )

                                errorMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = true)
                                }

                                AuthPrimaryButton(
                                    text = "Continue",
                                    isLoading = false,
                                    enabled = !isLoading,
                                    onClick = continueWithEmail
                                )
                            }

                            AuthScreenMode.SIGN_IN, AuthScreenMode.SIGN_UP -> {
                                val isSignUp = currentMode == AuthScreenMode.SIGN_UP
                                val focusManager = LocalFocusManager.current

                                AuthModeSegmentedToggle(
                                    isSignUp = isSignUp,
                                    enabled = !isLoading,
                                    onSelectSignIn = {
                                        errorMessage = null
                                        statusMessage = null
                                        mode = AuthScreenMode.SIGN_IN
                                    },
                                    onSelectSignUp = {
                                        errorMessage = null
                                        statusMessage = null
                                        mode = AuthScreenMode.SIGN_UP
                                    }
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(
                                        text = if (isSignUp) "Create your account" else "Welcome back"
                                    )
                                    AuthStepSubtitle(
                                        text = if (isSignUp) {
                                            "Back up local data safely"
                                        } else {
                                            "Enter your password to continue"
                                        }
                                    )
                                }

                                if (cameFromEmailStep && email.isNotBlank()) {
                                    EmailSummaryPill(
                                        email = email.trim(),
                                        enabled = !isLoading,
                                        onChangeClick = {
                                            errorMessage = null
                                            statusMessage = null
                                            mode = AuthScreenMode.EMAIL
                                        }
                                    )
                                } else {
                                    AuthEmailField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            errorMessage = null
                                        },
                                        isError = errorMessage != null && !isValidAuthEmail(email),
                                        imeAction = ImeAction.Next,
                                        onImeAction = {}
                                    )
                                }

                                if (isSignUp) {
                                    AuthTextInputField(
                                        value = fullName,
                                        onValueChange = { fullName = it },
                                        placeholder = "Name (optional)",
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.testTag("auth_name_input")
                                    )
                                }

                                val submitCredentials: () -> Unit = {
                                    if (!isLoading) {
                                        focusManager.clearFocus()
                                        val trimmedEmail = email.trim()
                                        when {
                                            trimmedEmail.isEmpty() -> {
                                                errorMessage = "Enter your email"
                                            }
                                            !isValidAuthEmail(trimmedEmail) -> {
                                                errorMessage = "Enter a valid email"
                                            }
                                            password.isEmpty() -> {
                                                errorMessage = "Enter your password"
                                            }
                                            isSignUp && password.length < 8 -> {
                                                errorMessage = "Use at least 8 characters"
                                            }
                                            else -> {
                                                errorMessage = null
                                                statusMessage = null
                                                isLoading = true
                                                val handleResult: (String) -> Unit = { err ->
                                                    isLoading = false
                                                    errorMessage = sanitizeAuthErrorForUi(err)
                                                }
                                                if (isSignUp) {
                                                    val optionalName = fullName.trim().ifBlank { null }
                                                    if (onSignUpWithName != null) {
                                                        onSignUpWithName(
                                                            trimmedEmail,
                                                            password,
                                                            optionalName,
                                                            handleResult
                                                        )
                                                    } else {
                                                        onSignUp(trimmedEmail, password, handleResult)
                                                    }
                                                } else {
                                                    onSignIn(trimmedEmail, password, handleResult)
                                                }
                                            }
                                        }
                                    }
                                }

                                AuthPasswordField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        errorMessage = null
                                    },
                                    placeholder = "Password",
                                    visible = showPassword,
                                    onToggleVisibility = { showPassword = !showPassword },
                                    isError = errorMessage != null && password.isEmpty(),
                                    imeAction = ImeAction.Done,
                                    onImeAction = submitCredentials,
                                    modifier = Modifier.testTag("auth_password_input")
                                )

                                if (isSignUp && password.isNotEmpty()) {
                                    PasswordStrengthStrip(password = password)
                                }

                                if (!isSignUp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                errorMessage = null
                                                statusMessage = null
                                                resetSent = false
                                                mode = AuthScreenMode.FORGOT_PASSWORD
                                            },
                                            enabled = !isLoading,
                                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                        ) {
                                            Text(
                                                text = "Forgot password?",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = AuthPulseAccent,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                statusMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = false)
                                }
                                errorMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = true)
                                }

                                AuthPrimaryButton(
                                    text = if (isSignUp) "Create Account" else "Sign In",
                                    loadingText = if (isSignUp) "Creating..." else "Signing in...",
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    modifier = Modifier.testTag("auth_submit_button"),
                                    onClick = submitCredentials
                                )

                                if (isSignUp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { openPolicy = PolicyDocumentType.PRIVACY },
                                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                        ) {
                                            Text(
                                                text = "Privacy Policy",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AuthSecondaryInk,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Text(
                                            text = "·",
                                            color = AuthMutedInk,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        TextButton(
                                            onClick = { openPolicy = PolicyDocumentType.TERMS },
                                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                        ) {
                                            Text(
                                                text = "Terms of Use",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = AuthSecondaryInk,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            AuthScreenMode.FORGOT_PASSWORD -> {
                                val focusManager = LocalFocusManager.current
                                val sendReset: () -> Unit = {
                                    if (!isLoading) {
                                        focusManager.clearFocus()
                                        val trimmed = email.trim()
                                        if (!isValidAuthEmail(trimmed)) {
                                            errorMessage = "Enter a valid email"
                                        } else {
                                            email = trimmed
                                            errorMessage = null
                                            isLoading = true
                                            onSendResetOtp(trimmed) { success, err ->
                                                isLoading = false
                                                if (success) {
                                                    resetSent = true
                                                    errorMessage = null
                                                } else {
                                                    errorMessage = sanitizeAuthErrorForUi(err)
                                                        ?: "Unable to send reset link"
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(text = "Reset password")
                                    AuthStepSubtitle(text = "Receive a 6-digit recovery code")
                                }

                                if (!resetSent) {
                                    AuthEmailField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            errorMessage = null
                                        },
                                        isError = errorMessage != null,
                                        imeAction = ImeAction.Done,
                                        onImeAction = sendReset
                                    )

                                    errorMessage?.let { msg ->
                                        AuthFeedbackBanner(message = msg, isError = true)
                                    }

                                    AuthPrimaryButton(
                                        text = "Send reset link",
                                        loadingText = "Sending...",
                                        isLoading = isLoading,
                                        enabled = !isLoading,
                                        onClick = sendReset
                                    )
                                } else {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = AuthSuccessGreen.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            1.dp,
                                            AuthSuccessGreen.copy(alpha = 0.25f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = AuthSuccessGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Reset link sent",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = AuthSuccessGreen,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = email.trim(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AuthSecondaryInk,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    AuthPrimaryButton(
                                        text = "Enter verification code",
                                        isLoading = false,
                                        enabled = !isLoading,
                                        onClick = {
                                            otpCode = ""
                                            errorMessage = null
                                            resendSecondsLeft = 30
                                            resendEpoch++
                                            mode = AuthScreenMode.VERIFY_OTP
                                        }
                                    )

                                    OutlinedButton(
                                        onClick = {
                                            resetSent = false
                                            errorMessage = null
                                            mode = AuthScreenMode.SIGN_IN
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, AuthHairlineBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(
                                            text = "Back to Sign In",
                                            color = AuthPrimaryInk,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            AuthScreenMode.VERIFY_OTP -> {
                                val verifyOtp: () -> Unit = {
                                    if (!isLoading) {
                                        val cleanOtp = otpCode.filter(Char::isDigit)
                                        if (cleanOtp.length != 6) {
                                            errorMessage = "Enter 6-digit code"
                                        } else {
                                            errorMessage = null
                                            isLoading = true
                                            onVerifyOtp(email.trim(), cleanOtp) { success, err ->
                                                isLoading = false
                                                if (success) {
                                                    password = ""
                                                    confirmPassword = ""
                                                    mode = AuthScreenMode.RESET_PASSWORD
                                                } else {
                                                    errorMessage = sanitizeAuthErrorForUi(err)
                                                        ?: "Invalid code"
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(text = "Verification code")
                                    AuthStepSubtitle(
                                        text = if (email.isNotBlank()) email.trim() else "Enter 6-digit code"
                                    )
                                }

                                OtpDigitRow(
                                    otp = otpCode,
                                    onOtpChange = { raw ->
                                        otpCode = raw.filter(Char::isDigit).take(6)
                                        errorMessage = null
                                    },
                                    onDone = verifyOtp
                                )

                                errorMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = true)
                                }

                                AuthPrimaryButton(
                                    text = "Verify",
                                    loadingText = "Verifying...",
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    onClick = verifyOtp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (resendSecondsLeft > 0) {
                                        Text(
                                            text = "Resend in ${resendSecondsLeft}s",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = AuthMutedInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    } else {
                                        TextButton(
                                            onClick = {
                                                if (!isLoading) {
                                                    isLoading = true
                                                    errorMessage = null
                                                    onSendResetOtp(email.trim()) { success, err ->
                                                        isLoading = false
                                                        if (success) {
                                                            resendSecondsLeft = 30
                                                            resendEpoch++
                                                        } else {
                                                            errorMessage = sanitizeAuthErrorForUi(err)
                                                                ?: "Resend failed"
                                                        }
                                                    }
                                                }
                                            },
                                            enabled = !isLoading,
                                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                        ) {
                                            Text(
                                                text = "Resend code",
                                                color = AuthPulseAccent,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            AuthScreenMode.RESET_PASSWORD -> {
                                val focusManager = LocalFocusManager.current
                                val submitReset: () -> Unit = {
                                    if (!isLoading) {
                                        focusManager.clearFocus()
                                        when {
                                            password.length < 8 -> {
                                                errorMessage = "Use at least 8 characters"
                                            }
                                            password != confirmPassword -> {
                                                errorMessage = "Passwords don't match"
                                            }
                                            else -> {
                                                errorMessage = null
                                                isLoading = true
                                                onUpdatePassword(password) { success, err ->
                                                    isLoading = false
                                                    if (success) {
                                                        password = ""
                                                        confirmPassword = ""
                                                        statusMessage = "Password updated"
                                                        mode = AuthScreenMode.SIGN_IN
                                                    } else {
                                                        errorMessage = sanitizeAuthErrorForUi(err)
                                                            ?: "Password update failed"
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AuthStepTitle(text = "Set new password")
                                    AuthStepSubtitle(text = "Choose a strong password")
                                }

                                AuthPasswordField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        errorMessage = null
                                    },
                                    placeholder = "New password",
                                    visible = showPassword,
                                    onToggleVisibility = { showPassword = !showPassword },
                                    isError = errorMessage != null && password.length < 8,
                                    imeAction = ImeAction.Next,
                                    onImeAction = {},
                                    modifier = Modifier.testTag("reset_new_password_input")
                                )

                                if (password.isNotEmpty()) {
                                    PasswordStrengthStrip(password = password)
                                }

                                AuthPasswordField(
                                    value = confirmPassword,
                                    onValueChange = {
                                        confirmPassword = it
                                        errorMessage = null
                                    },
                                    placeholder = "Confirm password",
                                    visible = showConfirmPassword,
                                    onToggleVisibility = {
                                        showConfirmPassword = !showConfirmPassword
                                    },
                                    isError = errorMessage != null && password != confirmPassword,
                                    imeAction = ImeAction.Done,
                                    onImeAction = submitReset,
                                    modifier = Modifier.testTag("reset_confirm_password_input")
                                )

                                errorMessage?.let { msg ->
                                    AuthFeedbackBanner(message = msg, isError = true)
                                }

                                AuthPrimaryButton(
                                    text = "Update password",
                                    loadingText = "Updating...",
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    onClick = submitReset
                                )
                            }
                        }
                    }
                }
            }

            if (mode == AuthScreenMode.EMAIL ||
                mode == AuthScreenMode.SIGN_IN ||
                mode == AuthScreenMode.SIGN_UP
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                    AuthGuestButton(
                        enabled = !isLoading,
                        onClick = {
                            errorMessage = null
                            statusMessage = null
                            onSignInAsGuest()
                        }
                    )
                }
            }
        }
    }

    openPolicy?.let { doc ->
        PolicyPreviewDialog(
            document = doc,
            onDismiss = { openPolicy = null }
        )
    }
}

@Composable
private fun AuthStepTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 23.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.4).sp
        ),
        color = AuthPrimaryInk,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun AuthStepSubtitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = AuthSecondaryInk,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun AuthModeSegmentedToggle(
    isSignUp: Boolean,
    enabled: Boolean,
    onSelectSignIn: () -> Unit,
    onSelectSignUp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AuthCanvasBackground)
            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SegmentedAuthOption(
            label = "Sign In",
            selected = !isSignUp,
            enabled = enabled,
            onClick = onSelectSignIn,
            modifier = Modifier
                .weight(1f)
                .testTag("auth_tab_sign_in")
        )
        SegmentedAuthOption(
            label = "Create Account",
            selected = isSignUp,
            enabled = enabled,
            onClick = onSelectSignUp,
            modifier = Modifier
                .weight(1f)
                .testTag("auth_tab_create_account")
        )
    }
}

@Composable
private fun SegmentedAuthOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AuthCardSurface else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, AuthHairlineBorder) else null,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (selected) AuthPrimaryInk else AuthSecondaryInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmailSummaryPill(
    email: String,
    enabled: Boolean,
    onChangeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AuthCanvasBackground)
            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = AuthPrimaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onChangeClick,
            enabled = enabled,
            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Edit",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = AuthPulseAccent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun AuthEmailField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    imeAction: ImeAction,
    onImeAction: () -> Unit
) {
    AuthTextInputField(
        value = value,
        onValueChange = onValueChange,
        placeholder = "Email",
        isError = isError,
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear email",
                        tint = AuthSecondaryInk
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() }
        ),
        modifier = Modifier.testTag("auth_email_input")
    )
}

@Composable
private fun AuthTextInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        maxLines = 1,
        isError = isError,
        trailingIcon = trailingIcon,
        placeholder = {
            Text(
                text = placeholder,
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AuthPrimaryInk),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthPrimaryInk,
            unfocusedBorderColor = AuthHairlineBorder,
            errorBorderColor = AuthErrorRed,
            focusedContainerColor = AuthCanvasBackground,
            unfocusedContainerColor = AuthCanvasBackground,
            errorContainerColor = AuthCanvasBackground,
            cursorColor = AuthPrimaryInk
        )
    )
}

@Composable
private fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    isError: Boolean,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        maxLines = 1,
        isError = isError,
        placeholder = {
            Text(
                text = placeholder,
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(
                onClick = onToggleVisibility,
                modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            ) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Rounded.VisibilityOff
                    } else {
                        Icons.Rounded.Visibility
                    },
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = AuthSecondaryInk
                )
            }
        },
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AuthPrimaryInk),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthPrimaryInk,
            unfocusedBorderColor = AuthHairlineBorder,
            errorBorderColor = AuthErrorRed,
            focusedContainerColor = AuthCanvasBackground,
            unfocusedContainerColor = AuthCanvasBackground,
            errorContainerColor = AuthCanvasBackground,
            cursorColor = AuthPrimaryInk
        )
    )
}

@Composable
private fun PasswordStrengthStrip(password: String) {
    val strength = calculatePasswordStrength(password)
    val label = when (strength) {
        1 -> "Weak"
        2 -> "Fair"
        else -> "Strong"
    }
    val activeColor = when (strength) {
        1 -> AuthErrorRed
        2 -> AuthPulseAccent
        else -> AuthSuccessGreen
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (step in 1..3) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (step <= strength) activeColor else AuthHairlineBorder)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = activeColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun OtpDigitRow(
    otp: String,
    onOtpChange: (String) -> Unit,
    onDone: () -> Unit
) {
    BasicTextField(
        value = otp,
        onValueChange = onOtpChange,
        singleLine = true,
        textStyle = TextStyle(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("otp_code_input")
            .semantics { contentDescription = "Verification code" },
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (index in 0 until 6) {
                    val digit = otp.getOrNull(index)?.toString().orEmpty()
                    val isFocused = otp.length == index || (otp.length == 6 && index == 5)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AuthCanvasBackground)
                            .border(
                                width = if (isFocused) 1.5.dp else 1.dp,
                                color = if (isFocused) AuthPrimaryInk else AuthHairlineBorder,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = digit.ifEmpty { "·" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (digit.isNotEmpty()) AuthPrimaryInk else AuthMutedInk,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun AuthFeedbackBanner(
    message: String,
    isError: Boolean
) {
    val tint = if (isError) AuthErrorRed else AuthSuccessGreen
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GoogleContinueButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AuthCardSurface,
            contentColor = AuthPrimaryInk
        ),
        border = BorderStroke(1.dp, AuthHairlineBorder),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GoogleMarkIcon(modifier = Modifier.size(18.dp))
            Text(
                text = "Continue with Google",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = AuthPrimaryInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GoogleMarkIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.18f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 155f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -15f,
            sweepAngle = 65f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width - inset * 0.4f, size.height * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    loadingText: String = text,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthPrimaryInk,
            contentColor = Color.White,
            disabledContainerColor = AuthPrimaryInk.copy(alpha = 0.55f),
            disabledContentColor = Color.White.copy(alpha = 0.9f)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Text(
                    text = loadingText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leadingIcon?.invoke()
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AuthGuestButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        Text(
            text = "Continue as Guest",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = AuthSecondaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
