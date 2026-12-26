package com.pulsehealth.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthCardSurface
import com.pulsehealth.app.ui.auth.AuthErrorRed
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthMutedInk
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthPulseAccent
import com.pulsehealth.app.ui.auth.AuthSecondaryInk
import com.pulsehealth.app.ui.auth.AuthSuccessGreen
import com.pulsehealth.app.ui.auth.PulseBrandHeaderArt
import com.pulsehealth.app.ui.components.ConsentChecklistSection
import com.pulsehealth.app.ui.profile.AssignedSexPickerDialog
import com.pulsehealth.app.ui.profile.DateOfBirthPickerDialog
import com.pulsehealth.app.ui.profile.PersonalProfileFieldsCard
import com.pulsehealth.app.ui.profile.formatHeightValue
import com.pulsehealth.app.ui.profile.formatWeightValue
import com.pulsehealth.app.ui.profile.parseHeightInputToCm
import com.pulsehealth.app.ui.profile.parseWeightInputToKg

enum class OnboardingStep {
    WELCOME_CAROUSEL,
    ACCOUNT_CHOICE,
    CONSENT,
    PROFILE_SETUP,
    BIOMETRIC_SECURITY,
    HEALTH_CONNECT_PRIME
}

private data class CarouselSlide(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accent: Color
)

private val CarouselSlides = listOf(
    CarouselSlide(
        icon = Icons.Rounded.Lock,
        title = "Your private health vault",
        subtitle = "Encrypted on-device by default, with optional cloud backup.",
        accent = AuthPulseAccent
    ),
    CarouselSlide(
        icon = Icons.Rounded.WaterDrop,
        title = "One-tap daily tracking",
        subtitle = "Steps, sleep, hydration, vitals, nutrition, and medications.",
        accent = Color(0xFF2196F3)
    ),
    CarouselSlide(
        icon = Icons.Rounded.Share,
        title = "Share on your terms",
        subtitle = "Create clean reports and manage Health Connect permissions anytime.",
        accent = AuthSuccessGreen
    )
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    onRequestPermissions: () -> Unit,
    initialStep: OnboardingStep = OnboardingStep.WELCOME_CAROUSEL,
    externalStepOverride: OnboardingStep? = null,
    prefilledName: String? = null,
    prefilledMetricUnits: Boolean = true,
    onContinueWithEmail: (() -> Unit)? = null,
    onContinueWithGoogle: ((onResult: (Boolean, String?) -> Unit) -> Unit)? = null,
    onContinueAsGuest: () -> Unit = {},
    onRecordConsent: (marketingOptIn: Boolean) -> Unit = {},
    onSaveProfile: (name: String?, birthDateIso: String?, assignedSex: String?, heightCm: Double?, weightKg: Double?) -> Unit = { _, _, _, _, _ -> },
    onSetUseMetricUnits: (Boolean) -> Unit = {},
    onEnableBiometricLock: () -> Unit = {}
) {
    var step by rememberSaveable(initialStep) { mutableStateOf(initialStep) }
    LaunchedEffect(externalStepOverride) {
        if (externalStepOverride != null) {
            step = externalStepOverride
        }
    }

    var slideIndex by rememberSaveable { mutableIntStateOf(0) }
    var authStatusNotice by remember { mutableStateOf<String?>(null) }

    // Consent state
    var privacyAccepted by rememberSaveable { mutableStateOf(false) }
    var termsAccepted by rememberSaveable { mutableStateOf(false) }
    var marketingOptIn by rememberSaveable { mutableStateOf(false) }

    // Profile state
    var nameInput by rememberSaveable(prefilledName) { mutableStateOf(prefilledName.orEmpty()) }
    var birthDateIso by rememberSaveable { mutableStateOf<String?>(null) }
    var assignedSex by rememberSaveable { mutableStateOf<String?>(null) }
    var useMetric by rememberSaveable(prefilledMetricUnits) { mutableStateOf(prefilledMetricUnits) }
    var heightInput by rememberSaveable { mutableStateOf("") }
    var weightInput by rememberSaveable { mutableStateOf("") }
    var profileError by remember { mutableStateOf<String?>(null) }
    var showDobPicker by remember { mutableStateOf(false) }
    var showSexPicker by remember { mutableStateOf(false) }

    val navigateBack: () -> Unit = {
        authStatusNotice = null
        profileError = null
        when (step) {
            OnboardingStep.WELCOME_CAROUSEL -> if (slideIndex > 0) slideIndex--
            OnboardingStep.ACCOUNT_CHOICE -> step = OnboardingStep.WELCOME_CAROUSEL
            OnboardingStep.CONSENT -> step = OnboardingStep.ACCOUNT_CHOICE
            OnboardingStep.PROFILE_SETUP -> step = OnboardingStep.CONSENT
            OnboardingStep.BIOMETRIC_SECURITY -> step = OnboardingStep.PROFILE_SETUP
            OnboardingStep.HEALTH_CONNECT_PRIME -> step = OnboardingStep.BIOMETRIC_SECURITY
        }
    }

    BackHandler(enabled = step != OnboardingStep.WELCOME_CAROUSEL || slideIndex > 0, onBack = navigateBack)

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
            // Top bar: Back / Brand / Step progress / Skip
            Row(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step != OnboardingStep.WELCOME_CAROUSEL || slideIndex > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AuthCardSurface,
                        border = BorderStroke(1.dp, AuthHairlineBorder),
                        shadowElevation = 0.dp
                    ) {
                        IconButton(
                            onClick = navigateBack,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = AuthPrimaryInk
                            )
                        }
                    }
                } else {
                    PulseBrandHeaderArt(compact = true, modifier = Modifier.weight(1f))
                }

                if (step != OnboardingStep.WELCOME_CAROUSEL) {
                    val stepIdx = OnboardingStep.entries.indexOf(step).coerceAtLeast(1)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 1 until OnboardingStep.entries.size) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (i <= stepIdx) AuthPrimaryInk else AuthHairlineBorder)
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text(
                        text = "Skip",
                        color = AuthSecondaryInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "onboarding_step",
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            ) { currentStep ->
                when (currentStep) {
                    OnboardingStep.WELCOME_CAROUSEL -> {
                        val slide = CarouselSlides[slideIndex]
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = AuthCardSurface,
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(slide.accent.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = slide.icon,
                                        contentDescription = null,
                                        tint = slide.accent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = slide.title,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = (-0.4).sp
                                        ),
                                        color = AuthPrimaryInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = slide.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AuthSecondaryInk
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CarouselSlides.indices.forEach { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(
                                                    width = if (idx == slideIndex) 20.dp else 7.dp,
                                                    height = 7.dp
                                                )
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    if (idx == slideIndex) AuthPrimaryInk else AuthHairlineBorder
                                                )
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (slideIndex < CarouselSlides.lastIndex) {
                                        OutlinedButton(
                                            onClick = { step = OnboardingStep.ACCOUNT_CHOICE },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, AuthHairlineBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text(
                                                text = "Get started",
                                                color = AuthPrimaryInk,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Button(
                                            onClick = { slideIndex++ },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AuthPrimaryInk,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Next", maxLines = 1, softWrap = false)
                                        }
                                    } else {
                                        Button(
                                            onClick = { step = OnboardingStep.ACCOUNT_CHOICE },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AuthPrimaryInk,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Get started", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OnboardingStep.ACCOUNT_CHOICE -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = AuthCardSurface,
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PulseBrandHeaderArt(compact = false)
                                Text(
                                    text = "Choose how to start",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = AuthPrimaryInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Sync across devices or keep everything on-device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuthSecondaryInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )

                                OutlinedButton(
                                    onClick = {
                                        authStatusNotice = null
                                        if (onContinueWithGoogle != null) {
                                            onContinueWithGoogle { success, msg ->
                                                if (success) {
                                                    step = OnboardingStep.CONSENT
                                                } else {
                                                    authStatusNotice = msg ?: "Google sign-in unavailable"
                                                }
                                            }
                                        } else {
                                            authStatusNotice = "Google sign-in unavailable"
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AuthHairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(
                                        text = "Continue with Google",
                                        color = AuthPrimaryInk,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Button(
                                    onClick = {
                                        authStatusNotice = null
                                        if (onContinueWithEmail != null) {
                                            onContinueWithEmail()
                                        } else {
                                            step = OnboardingStep.CONSENT
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AuthPrimaryInk,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Email, null, Modifier.size(18.dp))
                                        Text("Continue with Email", maxLines = 1, softWrap = false)
                                    }
                                }

                                authStatusNotice?.let { notice ->
                                    Text(
                                        text = notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AuthSecondaryInk,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = AuthHairlineBorder)
                                    Text("or", style = MaterialTheme.typography.labelMedium, color = AuthMutedInk)
                                    HorizontalDivider(modifier = Modifier.weight(1f), color = AuthHairlineBorder)
                                }

                                TextButton(
                                    onClick = {
                                        authStatusNotice = null
                                        onContinueAsGuest()
                                        step = OnboardingStep.CONSENT
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(
                                        text = "Continue as Guest",
                                        color = AuthSecondaryInk,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    OnboardingStep.CONSENT -> {
                        val canProceed = privacyAccepted && termsAccepted
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Your health data & terms",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.4).sp
                                ),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Review how Pulse handles sensitive health records.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuthSecondaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )

                            ConsentChecklistSection(
                                privacyAccepted = privacyAccepted,
                                termsAccepted = termsAccepted,
                                marketingOptIn = marketingOptIn,
                                onPrivacyChange = { privacyAccepted = it },
                                onTermsChange = { termsAccepted = it },
                                onMarketingChange = { marketingOptIn = it }
                            )

                            Button(
                                onClick = {
                                    onRecordConsent(marketingOptIn)
                                    step = OnboardingStep.PROFILE_SETUP
                                },
                                enabled = canProceed,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuthPrimaryInk,
                                    contentColor = Color.White,
                                    disabledContainerColor = AuthPrimaryInk.copy(alpha = 0.25f),
                                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("onboarding_consent_continue")
                            ) {
                                Text("Continue", maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    OnboardingStep.PROFILE_SETUP -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Set up your profile",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.4).sp
                                ),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Optional details for activity and hydration targets.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AuthSecondaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )

                            PersonalProfileFieldsCard(
                                name = nameInput,
                                onNameChange = { nameInput = it },
                                birthDateIso = birthDateIso,
                                assignedSex = assignedSex,
                                heightInput = heightInput,
                                onHeightChange = {
                                    heightInput = it
                                    profileError = null
                                },
                                weightInput = weightInput,
                                onWeightChange = {
                                    weightInput = it
                                    profileError = null
                                },
                                useMetricUnits = useMetric,
                                onOpenDobPicker = { showDobPicker = true },
                                onOpenSexPicker = { showSexPicker = true },
                                onToggleUnits = { nextMetric ->
                                    if (nextMetric != useMetric) {
                                        val hCm = parseHeightInputToCm(heightInput, useMetric).getOrNull()
                                        val wKg = parseWeightInputToKg(weightInput, useMetric).getOrNull()
                                        useMetric = nextMetric
                                        onSetUseMetricUnits(nextMetric)
                                        if (hCm != null) heightInput = formatHeightValue(hCm, nextMetric)
                                        if (wKg != null) weightInput = formatWeightValue(wKg, nextMetric)
                                    }
                                }
                            )

                            profileError?.let { msg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AuthErrorRed.copy(alpha = 0.08f))
                                        .border(1.dp, AuthErrorRed.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, null, tint = AuthErrorRed, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AuthErrorRed,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val parsedHeight = parseHeightInputToCm(heightInput, useMetric)
                                    if (parsedHeight.isFailure) {
                                        profileError = parsedHeight.exceptionOrNull()?.message
                                        return@Button
                                    }
                                    val parsedWeight = parseWeightInputToKg(weightInput, useMetric)
                                    if (parsedWeight.isFailure) {
                                        profileError = parsedWeight.exceptionOrNull()?.message
                                        return@Button
                                    }
                                    profileError = null
                                    onSaveProfile(
                                        nameInput.trim().ifBlank { null },
                                        birthDateIso,
                                        assignedSex,
                                        parsedHeight.getOrNull(),
                                        parsedWeight.getOrNull()
                                    )
                                    step = OnboardingStep.BIOMETRIC_SECURITY
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AuthPrimaryInk,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Continue", maxLines = 1, softWrap = false)
                            }

                            TextButton(
                                onClick = { step = OnboardingStep.BIOMETRIC_SECURITY },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Skip for now", color = AuthSecondaryInk, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    OnboardingStep.BIOMETRIC_SECURITY -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = AuthCardSurface,
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AuthCanvasBackground)
                                        .border(1.dp, AuthHairlineBorder, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = null,
                                        tint = AuthPrimaryInk,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Text(
                                    text = "Protect with Biometric Lock",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = AuthPrimaryInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "Require Fingerprint, Face Unlock, or device PIN before opening your health records.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AuthSecondaryInk
                                )

                                Button(
                                    onClick = {
                                        onEnableBiometricLock()
                                        step = OnboardingStep.HEALTH_CONNECT_PRIME
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AuthPrimaryInk,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Enable Biometric Lock", maxLines = 1, softWrap = false)
                                }

                                OutlinedButton(
                                    onClick = { step = OnboardingStep.HEALTH_CONNECT_PRIME },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AuthHairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Not now", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    OnboardingStep.HEALTH_CONNECT_PRIME -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = AuthCardSurface,
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AuthPulseAccent.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MonitorHeart,
                                        contentDescription = null,
                                        tint = AuthPulseAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                Text(
                                    text = "Sync Health Connect",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = AuthPrimaryInk,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "Tap Allow on the next system sheet to sync these categories:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AuthSecondaryInk
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AuthCanvasBackground)
                                        .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Steps & Active Calories",
                                        "Heart Rate & Sleep Sessions",
                                        "Hydration Sync"
                                    ).forEach { category ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = AuthSuccessGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = category,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = AuthPrimaryInk,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        onRequestPermissions()
                                        onComplete()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AuthPrimaryInk,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Connect Health Connect", maxLines = 1, softWrap = false)
                                }

                                OutlinedButton(
                                    onClick = onComplete,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AuthHairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Maybe later", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDobPicker) {
        DateOfBirthPickerDialog(
            initialIso = birthDateIso,
            onDismiss = { showDobPicker = false },
            onConfirm = { pickedIso ->
                birthDateIso = pickedIso
                showDobPicker = false
            }
        )
    }

    if (showSexPicker) {
        AssignedSexPickerDialog(
            selected = assignedSex,
            onDismiss = { showSexPicker = false },
            onConfirm = { chosen ->
                assignedSex = chosen
                showSexPicker = false
            }
        )
    }
}
