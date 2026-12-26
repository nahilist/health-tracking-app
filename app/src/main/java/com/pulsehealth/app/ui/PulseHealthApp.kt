package com.pulsehealth.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pulsehealth.app.data.AuthResult
import com.pulsehealth.app.security.BiometricAuthManager
import com.pulsehealth.app.security.BiometricAuthResult
import com.pulsehealth.app.ui.auth.AuthScreen
import com.pulsehealth.app.ui.auth.AuthScreenMode
import com.pulsehealth.app.ui.browse.BrowseScreen
import com.pulsehealth.app.ui.components.BiometricLockOverlay
import com.pulsehealth.app.ui.components.EmptyStateScreen
import com.pulsehealth.app.ui.detail.DetailScreen
import com.pulsehealth.app.ui.sharing.SharingScreen
import com.pulsehealth.app.ui.navigation.PulseDestination
import com.pulsehealth.app.ui.navigation.TopLevelDestination
import com.pulsehealth.app.ui.onboarding.OnboardingScreen
import com.pulsehealth.app.ui.onboarding.OnboardingStep
import com.pulsehealth.app.ui.profile.ProfileScreen
import com.pulsehealth.app.ui.summary.FavoritesSheet
import com.pulsehealth.app.ui.summary.SummaryScreen
import com.pulsehealth.app.ui.theme.AthleticOrange
import com.pulsehealth.app.ui.theme.AthleticOrangeLight
import com.pulsehealth.app.ui.theme.DeepCharcoal
import com.pulsehealth.app.ui.theme.Muted
import com.pulsehealth.app.ui.theme.PulsePink
import kotlinx.coroutines.launch

@Composable
fun PulseHealthApp(
    navController: NavHostController = rememberNavController(),
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            } else if (event == Lifecycle.Event.ON_START) {
                viewModel.checkAndApplyLockOnResume()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val todayMedications by viewModel.todayMedicationSchedule.collectAsStateWithLifecycle()
    val medicationAdherence by viewModel.medicationAdherence.collectAsStateWithLifecycle()
    val todayNutrition by viewModel.todayNutritionSummary.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    var showAddMedicationSheet by remember { mutableStateOf(false) }
    var showGoalWizardSheet by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = viewModel.healthRepository.permissionContract()
    ) { viewModel.refreshPermissionsAndSync() }

    val writePermissionLauncher = rememberLauncherForActivityResult(
        contract = viewModel.healthRepository.permissionContract()
    ) { viewModel.refreshPermissionsAndSync() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isTopLevelDestination = TopLevelDestination.entries.any { it.route == currentRoute }

    val fragmentActivity = context as? FragmentActivity
    var biometricErrorMessage by remember { mutableStateOf<String?>(null) }

    if (state.biometricLockEnabled && !state.isAppUnlocked) {
        BiometricLockOverlay(
            errorMessage = biometricErrorMessage,
            onTriggerUnlock = {
                if (fragmentActivity != null) {
                    BiometricAuthManager.authenticate(
                        activity = fragmentActivity,
                        title = "Unlock Pulse Health",
                        subtitle = "Verify your identity to access health records"
                    ) { result ->
                        when (result) {
                            is BiometricAuthResult.Success -> {
                                biometricErrorMessage = null
                                viewModel.unlockApp()
                            }
                            is BiometricAuthResult.Error -> {
                                biometricErrorMessage = result.errString.toString()
                            }
                            is BiometricAuthResult.Failed -> {
                                biometricErrorMessage = "Authentication failed. Please try again."
                            }
                            is BiometricAuthResult.UserCanceled -> {
                                // User canceled system prompt
                            }
                        }
                    }
                } else {
                    viewModel.unlockApp()
                }
            }
        )
    } else if (!state.onboardingCompleted) {
        var showOnboardingAuth by remember { mutableStateOf(false) }
        var onboardingStepOverride by remember { mutableStateOf<OnboardingStep?>(null) }

        if (showOnboardingAuth) {
            PulseAuthHostScreen(
                initialMode = AuthScreenMode.EMAIL,
                viewModel = viewModel,
                fragmentActivity = fragmentActivity,
                onFinished = {
                    showOnboardingAuth = false
                    onboardingStepOverride = OnboardingStep.CONSENT
                },
                onBack = {
                    showOnboardingAuth = false
                }
            )
        } else {
            OnboardingScreen(
                onComplete = { viewModel.setOnboardingCompleted(true) },
                onRequestPermissions = {
                    permissionLauncher.launch(viewModel.healthRepository.readPermissions)
                },
                externalStepOverride = onboardingStepOverride,
                prefilledName = state.effectiveDisplayName,
                prefilledMetricUnits = state.useMetricUnits,
                onContinueWithEmail = { showOnboardingAuth = true },
                onContinueAsGuest = { viewModel.signInAsGuest() },
                onRecordConsent = { marketing -> viewModel.recordConsent(marketing) },
                onSaveProfile = { name, dob, sex, heightCm, weightKg ->
                    viewModel.savePersonalProfile(name, dob, sex, heightCm, weightKg)
                },
                onSetUseMetricUnits = viewModel::setUseMetricUnits,
                onEnableBiometricLock = { viewModel.setBiometricLockEnabled(true) }
            )
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevelDestination) {
                    PulseBottomBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = { destination ->
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = PulseDestination.Summary.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                composable(PulseDestination.Summary.route) {
                    SummaryScreen(
                        state = state,
                        contentPadding = padding,
                        insights = insights,
                        medicationSchedule = todayMedications,
                        medicationAdherence = medicationAdherence,
                        nutritionSummary = todayNutrition,
                        onLogMeal = viewModel::logMeal,
                        onDeleteMeal = viewModel::deleteMeal,
                        onRange = viewModel::selectRange,
                        onWater = viewModel::addWater,
                        onTakeMedicationDose = { medId, time ->
                            viewModel.logMedicationDose(medId, time, com.pulsehealth.app.data.medication.DoseStatus.TAKEN)
                        },
                        onSkipMedicationDose = { medId, time ->
                            viewModel.logMedicationDose(medId, time, com.pulsehealth.app.data.medication.DoseStatus.SKIPPED)
                        },
                        onUndoMedicationDose = { medId, time ->
                            viewModel.removeMedicationDoseLog(medId, time)
                        },
                        onAddMedicationClick = { showAddMedicationSheet = true },
                        onOpenGoalWizard = { showGoalWizardSheet = true },
                        onEdit = { editing = true },
                        onProfile = { navController.navigate(PulseDestination.Profile.route) },
                        onDetail = { type ->
                            navController.navigate(PulseDestination.Detail.createRoute(type))
                        },
                        onExitDemo = { viewModel.setDemoMode(false) },
                        onRetry = viewModel::sync,
                        onDismissError = viewModel::clearError
                    )
                }
                composable(PulseDestination.Sharing.route) {
                    SharingScreen(
                        state = state,
                        padding = padding,
                        onAddContact = viewModel::addTrustedContact,
                        onUpdateMetrics = viewModel::updateContactMetrics,
                        onRevokeContact = viewModel::revokeContactSharing,
                        onDeleteContact = viewModel::deleteTrustedContact,
                        onExportPackage = { name, metrics, range ->
                            viewModel.createExportHealthPackage(name, metrics, range)
                        },
                        onFormatShareText = viewModel::formatShareText,
                        onGenerateAndShareReport = { format, range, config, doctorNotes ->
                            val uri = viewModel.generateHealthReport(format, range, config, doctorNotes)
                            val shareIntent = viewModel.createShareIntent(uri, format)
                            context.startActivity(shareIntent)
                        }
                    )
                }
                composable(PulseDestination.Browse.route) {
                    BrowseScreen(
                        padding = padding,
                        metrics = state.metrics,
                        onOpen = { type ->
                            navController.navigate(PulseDestination.Detail.createRoute(type))
                        }
                    )
                }
                composable(
                    route = PulseDestination.Detail.route,
                    arguments = listOf(
                        navArgument(PulseDestination.Detail.ARG_METRIC_TYPE) {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val metricType = backStackEntry.arguments?.getString(PulseDestination.Detail.ARG_METRIC_TYPE).orEmpty()
                    val todayHydration by viewModel.todayHydrationEntries.collectAsStateWithLifecycle()
                    val weeklyWater by viewModel.weeklyWaterLiters.collectAsStateWithLifecycle()
                    val pastSummaries by viewModel.pastDailySummaries.collectAsStateWithLifecycle()
                    val todayWorkouts by viewModel.todayWorkouts.collectAsStateWithLifecycle()
                    val todaySleep by viewModel.todaySleepSession.collectAsStateWithLifecycle()
                    val vitalRecords by viewModel.vitalRecords.collectAsStateWithLifecycle()
                    DetailScreen(
                        type = metricType,
                        metrics = state.metrics,
                        isDemo = state.isDemoMode,
                        selectedRange = state.selectedRange,
                        onSelectRange = viewModel::selectRange,
                        streakInfo = state.streakInfo,
                        weeklyHydrationProgress = state.weeklyHydrationProgress,
                        todayHydrationEntries = todayHydration,
                        weeklyWaterLiters = weeklyWater,
                        dailySummaries = pastSummaries,
                        todayWorkouts = todayWorkouts,
                        todaySleepSession = todaySleep,
                        vitalRecords = vitalRecords,
                        insights = insights,
                        onAddWater = viewModel::addWater,
                        onEditWater = viewModel::editWater,
                        onDeleteWater = viewModel::deleteWater,
                        onSetWaterGoal = viewModel::setWaterGoal,
                        onLogWorkout = viewModel::logWorkout,
                        onDeleteWorkout = viewModel::deleteWorkout,
                        onLogBloodPressure = viewModel::logBloodPressure,
                        onLogHeartRate = viewModel::logHeartRate,
                        onDeleteVital = viewModel::deleteVital,
                        onBack = { navController.navigateUp() }
                    )
                }
                composable(PulseDestination.Profile.route) {
                    val coroutineScope = rememberCoroutineScope()
                    ProfileScreen(
                        state = state,
                        onBack = { navController.navigateUp() },
                        onConnect = { permissionLauncher.launch(viewModel.healthRepository.readPermissions) },
                        onSync = viewModel::sync,
                        onToggleDemo = viewModel::toggleDemoMode,
                        onToggleSyncWater = viewModel::setSyncWaterToHealthConnect,
                        onRequestWritePermissions = { writePermissionLauncher.launch(viewModel.healthRepository.writePermissions) },
                        onExportData = { onResult ->
                            coroutineScope.launch {
                                val json = viewModel.exportDataJson()
                                onResult(json)
                            }
                        },
                        onExportDataCsv = { onResult ->
                            coroutineScope.launch {
                                val csv = viewModel.exportDataCsv()
                                onResult(csv)
                            }
                        },
                        onExportClinicalSummary = { onResult ->
                            coroutineScope.launch {
                                val report = viewModel.exportClinicalSummary()
                                onResult(report)
                            }
                        },
                        onDeleteAllData = {
                            viewModel.deleteAllLocalData()
                        },
                        onDeleteAccount = { alsoDeleteLocalData ->
                            viewModel.deleteAccount(alsoDeleteLocalData)
                        },
                        onSignIn = { email, password, onError ->
                            viewModel.signInWithEmail(email, password) { result ->
                                when (result) {
                                    is AuthResult.Success -> onError("")
                                    is AuthResult.Error -> onError(result.message)
                                }
                            }
                        },
                        onSignUp = { email, password, onError ->
                            viewModel.signUpWithEmail(email, password) { result ->
                                when (result) {
                                    is AuthResult.Success -> onError("")
                                    is AuthResult.Error -> onError(result.message)
                                }
                            }
                        },
                        onSignInAsGuest = {
                            viewModel.signInAsGuest()
                        },
                        onSignOut = {
                            viewModel.signOut()
                        },
                        onSyncCloud = {
                            viewModel.syncCloud()
                        },
                        onToggleReminders = viewModel::setRemindersEnabled,
                        onSetReminderInterval = viewModel::setReminderIntervalHours,
                        onSetQuietHours = viewModel::setQuietHours,
                        onSendTestReminder = { viewModel.sendTestReminder(context) },
                        onSaveGoals = { water, steps, calories, sleep ->
                            viewModel.setWaterGoal(water)
                            viewModel.setStepGoal(steps)
                            viewModel.setCalorieGoal(calories)
                            viewModel.setSleepGoalMinutes(sleep)
                        },
                        onToggleBiometricLock = viewModel::setBiometricLockEnabled,
                        onSetBiometricLockTimeoutSeconds = viewModel::setBiometricLockTimeoutSeconds,
                        onOpenAuth = { navController.navigate(PulseDestination.Auth.route) },
                        onSavePersonalProfile = viewModel::savePersonalProfile,
                        onSetUseMetricUnits = viewModel::setUseMetricUnits
                    )
                }
                composable(PulseDestination.Auth.route) {
                    PulseAuthHostScreen(
                        initialMode = AuthScreenMode.WELCOME,
                        viewModel = viewModel,
                        fragmentActivity = fragmentActivity,
                        onFinished = { navController.navigateUp() },
                        onBack = { navController.navigateUp() }
                    )
                }
            }
        }
    }

    if (editing) {
        FavoritesSheet(state.hiddenCards, viewModel::toggleCard) { editing = false }
    }

    if (showAddMedicationSheet) {
        com.pulsehealth.app.ui.medication.AddMedicationBottomSheet(
            onDismissRequest = { showAddMedicationSheet = false },
            onSaveMedication = { name, dosage, unit, frequency, scheduledTimes, instructions, colorHex, notes ->
                viewModel.addMedication(
                    name = name,
                    dosage = dosage,
                    unit = unit,
                    frequency = frequency,
                    scheduledTimes = scheduledTimes,
                    instructions = instructions,
                    colorHex = colorHex,
                    notes = notes
                )
            }
        )
    }

    if (showGoalWizardSheet) {
        com.pulsehealth.app.ui.goals.GoalWizardBottomSheet(
            initialWaterGoalLiters = state.metrics.waterGoalLiters,
            initialStepGoal = state.metrics.stepGoal,
            initialCalorieGoal = state.metrics.calorieGoal,
            initialSleepGoalMinutes = 480L,
            onSaveGoals = viewModel::setAllGoals,
            onDismiss = { showGoalWizardSheet = false }
        )
    }
}

@Composable
fun PulseBottomBar(
    currentRoute: String?,
    onNavigateToDestination: (TopLevelDestination) -> Unit
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F4)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .defaultMinSize(minHeight = 68.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopLevelDestination.entries.forEach { item ->
                    val active = currentRoute == item.route
                    Column(
                        Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigateToDestination(item) }
                            .semantics {
                                role = Role.Tab
                                selected = active
                                contentDescription = "${item.label} tab"
                            }
                            .background(if (active) AthleticOrangeLight else Color.Transparent)
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = if (active) AthleticOrange else Muted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            item.label,
                            color = if (active) AthleticOrange else Muted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseAuthHostScreen(
    initialMode: AuthScreenMode,
    viewModel: DashboardViewModel,
    fragmentActivity: FragmentActivity?,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    AuthScreen(
        initialMode = initialMode,
        onBack = onBack,
        onSignIn = { email, password, onError ->
            viewModel.signInWithEmail(email, password) { result ->
                when (result) {
                    is AuthResult.Success -> {
                        onError("")
                        onFinished()
                    }
                    is AuthResult.Error -> onError(result.message)
                }
            }
        },
        onSignUp = { email, password, onError ->
            viewModel.signUpWithEmail(email, password) { result ->
                when (result) {
                    is AuthResult.Success -> {
                        onError("")
                        onFinished()
                    }
                    is AuthResult.Error -> onError(result.message)
                }
            }
        },
        onSignUpWithName = { email, password, displayName, onError ->
            viewModel.signUpWithEmail(email, password, displayName) { result ->
                when (result) {
                    is AuthResult.Success -> {
                        onError("")
                        onFinished()
                    }
                    is AuthResult.Error -> onError(result.message)
                }
            }
        },
        onSendResetOtp = { email, onResult ->
            viewModel.sendPasswordResetOtp(email) { result ->
                when (result) {
                    is AuthResult.Success -> onResult(true, null)
                    is AuthResult.Error -> onResult(false, result.message)
                }
            }
        },
        onVerifyOtp = { email, otp, onResult ->
            viewModel.verifyPasswordResetOtp(email, otp) { result ->
                when (result) {
                    is AuthResult.Success -> onResult(true, null)
                    is AuthResult.Error -> onResult(false, result.message)
                }
            }
        },
        onUpdatePassword = { newPassword, onResult ->
            viewModel.updatePassword(newPassword) { result ->
                when (result) {
                    is AuthResult.Success -> onResult(true, null)
                    is AuthResult.Error -> onResult(false, result.message)
                }
            }
        },
        onSignInAsGuest = {
            viewModel.signInAsGuest {
                onFinished()
            }
        },
        onBiometricSignIn = {
            if (fragmentActivity != null) {
                BiometricAuthManager.authenticate(
                    activity = fragmentActivity,
                    title = "Sign In to Pulse Health",
                    subtitle = "Verify your identity using biometrics or screen lock"
                ) { result ->
                    if (result is BiometricAuthResult.Success) {
                        viewModel.signInAsGuest {
                            onFinished()
                        }
                    }
                }
            } else {
                viewModel.signInAsGuest {
                    onFinished()
                }
            }
        }
    )
}
