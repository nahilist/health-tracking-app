package com.pulsehealth.app.ui.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.DashboardUiState
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthCardSurface
import com.pulsehealth.app.ui.auth.AuthErrorRed
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthMutedInk
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthPulseAccent
import com.pulsehealth.app.ui.auth.AuthSecondaryInk
import com.pulsehealth.app.ui.auth.AuthSuccessGreen
import com.pulsehealth.app.ui.goals.GoalWizardBottomSheet
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private const val CM_PER_INCH = 2.54
private const val LBS_PER_KG = 2.20462

private val AssignedSexOptions = listOf(
    "Female",
    "Male",
    "Other",
    "Prefer not to say"
)

internal fun formatBirthDateDisplay(iso: String?): String {
    if (iso.isNullOrBlank()) return "Choose date"
    return runCatching {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
    }.getOrDefault(iso)
}

internal fun formatHeightValue(heightCm: Double?, useMetric: Boolean): String {
    if (heightCm == null) return ""
    return if (useMetric) {
        heightCm.roundToInt().toString()
    } else {
        (heightCm / CM_PER_INCH).roundToInt().toString()
    }
}

internal fun formatWeightValue(weightKg: Double?, useMetric: Boolean): String {
    if (weightKg == null) return ""
    return if (useMetric) {
        String.format(Locale.US, "%.1f", weightKg).removeSuffix(".0")
    } else {
        (weightKg * LBS_PER_KG).roundToInt().toString()
    }
}

internal fun parseHeightInputToCm(raw: String, useMetric: Boolean): Result<Double?> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return Result.success(null)
    val numeric = trimmed.toDoubleOrNull()
        ?: return Result.failure(IllegalArgumentException("Enter valid height"))
    val cm = if (useMetric) numeric else numeric * CM_PER_INCH
    return if (cm in 50.0..280.0) {
        Result.success(cm)
    } else {
        Result.failure(
            IllegalArgumentException(
                if (useMetric) "Height must be 50–280 cm" else "Height must be 20–110 in"
            )
        )
    }
}

internal fun parseWeightInputToKg(raw: String, useMetric: Boolean): Result<Double?> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return Result.success(null)
    val numeric = trimmed.toDoubleOrNull()
        ?: return Result.failure(IllegalArgumentException("Enter valid weight"))
    val kg = if (useMetric) numeric else numeric / LBS_PER_KG
    return if (kg in 20.0..500.0) {
        Result.success(kg)
    } else {
        Result.failure(
            IllegalArgumentException(
                if (useMetric) "Weight must be 20–500 kg" else "Weight must be 44–1100 lb"
            )
        )
    }
}

@Composable
fun PersonalProfileSectionScreen(
    state: DashboardUiState,
    onBack: () -> Unit,
    onSaveProfile: (name: String?, birthDateIso: String?, assignedSex: String?, heightCm: Double?, weightKg: Double?) -> Unit,
    onSetUseMetricUnits: (Boolean) -> Unit,
    onSaveGoals: (waterLiters: Double, steps: Long, calories: Long, sleepMinutes: Long) -> Unit = { _, _, _, _ -> }
) {
    var displayName by rememberSaveable(state.effectiveDisplayName) {
        mutableStateOf(state.effectiveDisplayName.orEmpty())
    }
    var birthDateIso by rememberSaveable(state.birthDateIso) {
        mutableStateOf(state.birthDateIso)
    }
    var assignedSex by rememberSaveable(state.assignedSex) {
        mutableStateOf(state.assignedSex)
    }
    var useMetric by rememberSaveable(state.useMetricUnits) {
        mutableStateOf(state.useMetricUnits)
    }
    var heightInput by rememberSaveable(state.heightCm, useMetric) {
        mutableStateOf(formatHeightValue(state.heightCm, useMetric))
    }
    var weightInput by rememberSaveable(state.weightKg, useMetric) {
        mutableStateOf(formatWeightValue(state.weightKg, useMetric))
    }

    var validationError by remember { mutableStateOf<String?>(null) }
    var savedConfirmation by remember { mutableStateOf(false) }
    var showDobPicker by remember { mutableStateOf(false) }
    var showSexPicker by remember { mutableStateOf(false) }
    var showGoalEditor by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileSectionHeader(
            title = "Personal Profile",
            subtitle = null,
            onBack = onBack
        )

        PersonalProfileFieldsCard(
            name = displayName,
            onNameChange = {
                displayName = it
                savedConfirmation = false
            },
            birthDateIso = birthDateIso,
            assignedSex = assignedSex,
            heightInput = heightInput,
            onHeightChange = {
                heightInput = it
                validationError = null
                savedConfirmation = false
            },
            weightInput = weightInput,
            onWeightChange = {
                weightInput = it
                validationError = null
                savedConfirmation = false
            },
            useMetricUnits = useMetric,
            onOpenDobPicker = { showDobPicker = true },
            onOpenSexPicker = { showSexPicker = true },
            onToggleUnits = { nextMetric ->
                if (nextMetric != useMetric) {
                    val currentHeightCm = parseHeightInputToCm(heightInput, useMetric).getOrNull()
                    val currentWeightKg = parseWeightInputToKg(weightInput, useMetric).getOrNull()
                    useMetric = nextMetric
                    onSetUseMetricUnits(nextMetric)
                    if (currentHeightCm != null) heightInput = formatHeightValue(currentHeightCm, nextMetric)
                    if (currentWeightKg != null) weightInput = formatWeightValue(currentWeightKg, nextMetric)
                    savedConfirmation = false
                }
            }
        )

        validationError?.let { msg ->
            ProfileStatusBanner(message = msg, isError = true)
        }
        if (savedConfirmation) {
            ProfileStatusBanner(message = "Profile saved", isError = false)
        }

        Button(
            onClick = {
                val parsedHeight = parseHeightInputToCm(heightInput, useMetric)
                if (parsedHeight.isFailure) {
                    validationError = parsedHeight.exceptionOrNull()?.message
                    return@Button
                }
                val parsedWeight = parseWeightInputToKg(weightInput, useMetric)
                if (parsedWeight.isFailure) {
                    validationError = parsedWeight.exceptionOrNull()?.message
                    return@Button
                }
                validationError = null
                onSaveProfile(
                    displayName.trim().ifBlank { null },
                    birthDateIso,
                    assignedSex,
                    parsedHeight.getOrNull(),
                    parsedWeight.getOrNull()
                )
                savedConfirmation = true
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthPrimaryInk,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("save_personal_profile_button")
        ) {
            Text(
                text = "Save Profile",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                softWrap = false
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "UNITS & TARGETS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UnitsSegmentedSelector(
                        useMetric = useMetric,
                        onSelectMetric = { nextMetric ->
                            if (nextMetric != useMetric) {
                                val currentHeightCm = parseHeightInputToCm(heightInput, useMetric).getOrNull()
                                val currentWeightKg = parseWeightInputToKg(weightInput, useMetric).getOrNull()
                                useMetric = nextMetric
                                onSetUseMetricUnits(nextMetric)
                                if (currentHeightCm != null) heightInput = formatHeightValue(currentHeightCm, nextMetric)
                                if (currentWeightKg != null) weightInput = formatWeightValue(currentWeightKg, nextMetric)
                            }
                        }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AuthCanvasBackground)
                            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
                            .clickable { showGoalEditor = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Targets",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", state.metrics.waterGoalLiters)} L · ${String.format(Locale.getDefault(), "%,d", state.metrics.stepGoal)} steps",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = AuthSecondaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Edit daily targets",
                            tint = AuthMutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showDobPicker) {
        DateOfBirthPickerDialog(
            initialIso = birthDateIso,
            onDismiss = { showDobPicker = false },
            onConfirm = { pickedIso ->
                birthDateIso = pickedIso
                savedConfirmation = false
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
                savedConfirmation = false
                showSexPicker = false
            }
        )
    }

    if (showGoalEditor) {
        GoalWizardBottomSheet(
            initialWaterGoalLiters = state.metrics.waterGoalLiters,
            initialStepGoal = state.metrics.stepGoal,
            initialCalorieGoal = state.metrics.calorieGoal,
            initialSleepGoalMinutes = 480L,
            onSaveGoals = onSaveGoals,
            onDismiss = { showGoalEditor = false }
        )
    }
}

@Composable
fun PersonalProfileFieldsCard(
    name: String,
    onNameChange: (String) -> Unit,
    birthDateIso: String?,
    assignedSex: String?,
    heightInput: String,
    onHeightChange: (String) -> Unit,
    weightInput: String,
    onWeightChange: (String) -> Unit,
    useMetricUnits: Boolean,
    onOpenDobPicker: () -> Unit,
    onOpenSexPicker: () -> Unit,
    onToggleUnits: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AuthCardSurface,
        border = BorderStroke(1.dp, AuthHairlineBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileFieldLabel("NAME")
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = {
                    Text("Full name", color = AuthMutedInk, maxLines = 1, softWrap = false)
                },
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AuthPrimaryInk,
                    unfocusedBorderColor = AuthHairlineBorder,
                    focusedContainerColor = AuthCanvasBackground,
                    unfocusedContainerColor = AuthCanvasBackground,
                    cursorColor = AuthPrimaryInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            ProfileFieldLabel("DATE OF BIRTH")
            PickerSelectorRow(
                value = formatBirthDateDisplay(birthDateIso),
                isPlaceholder = birthDateIso.isNullOrBlank(),
                onClick = onOpenDobPicker,
                modifier = Modifier.testTag("profile_dob_selector")
            )

            ProfileFieldLabel("ASSIGNED SEX")
            PickerSelectorRow(
                value = assignedSex?.takeIf { it.isNotBlank() } ?: "Choose option",
                isPlaceholder = assignedSex.isNullOrBlank(),
                onClick = onOpenSexPicker,
                modifier = Modifier.testTag("profile_sex_selector")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileFieldLabel("HEIGHT")
                    MeasurementField(
                        value = heightInput,
                        onValueChange = onHeightChange,
                        unitLabel = if (useMetricUnits) "cm" else "in",
                        placeholder = if (useMetricUnits) "175" else "69",
                        onUnitClick = { onToggleUnits(!useMetricUnits) },
                        modifier = Modifier.testTag("profile_height_input")
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileFieldLabel("WEIGHT")
                    MeasurementField(
                        value = weightInput,
                        onValueChange = onWeightChange,
                        unitLabel = if (useMetricUnits) "kg" else "lb",
                        placeholder = if (useMetricUnits) "70" else "154",
                        onUnitClick = { onToggleUnits(!useMetricUnits) },
                        modifier = Modifier.testTag("profile_weight_input")
                    )
                }
            }

            Text(
                text = "Used only for personal hydration and activity baselines.",
                style = MaterialTheme.typography.bodySmall,
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp
        ),
        color = AuthMutedInk,
        maxLines = 1,
        softWrap = false
    )
}

@Composable
private fun PickerSelectorRow(
    value: String,
    isPlaceholder: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AuthCanvasBackground)
            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            color = if (isPlaceholder) AuthMutedInk else AuthPrimaryInk,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = AuthMutedInk,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun MeasurementField(
    value: String,
    onValueChange: (String) -> Unit,
    unitLabel: String,
    placeholder: String,
    onUnitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        maxLines = 1,
        placeholder = {
            Text(
                text = placeholder,
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false
            )
        },
        trailingIcon = {
            Surface(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .defaultMinSize(minHeight = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onUnitClick),
                shape = RoundedCornerShape(8.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder)
            ) {
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = AuthPrimaryInk,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        },
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = AuthPrimaryInk,
            fontFeatureSettings = "tnum"
        ),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AuthPrimaryInk,
            unfocusedBorderColor = AuthHairlineBorder,
            focusedContainerColor = AuthCanvasBackground,
            unfocusedContainerColor = AuthCanvasBackground,
            cursorColor = AuthPrimaryInk
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun UnitsSegmentedSelector(
    useMetric: Boolean,
    onSelectMetric: (Boolean) -> Unit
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
        listOf(true to "Metric (cm · kg)", false to "Imperial (in · lb)").forEach { (metricOption, label) ->
            val selected = useMetric == metricOption
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectMetric(metricOption) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) AuthCardSurface else Color.Transparent,
                border = if (selected) BorderStroke(1.dp, AuthHairlineBorder) else null,
                shadowElevation = 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) AuthPrimaryInk else AuthSecondaryInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatusBanner(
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
fun DateOfBirthPickerDialog(
    initialIso: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialDate = remember(initialIso) {
        runCatching { LocalDate.parse(initialIso) }.getOrElse { LocalDate.of(1995, 2, 18) }
    }
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.monthValue) }
    var day by remember { mutableIntStateOf(initialDate.dayOfMonth) }

    val maxDays = YearMonth.of(year, month).lengthOfMonth()
    val clampedDay = day.coerceIn(1, maxDays)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuthCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Date of birth",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AuthPrimaryInk,
                maxLines = 1,
                softWrap = false
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StepperRow(
                    label = "Year",
                    value = year.toString(),
                    onDecrease = { if (year > 1920) year-- },
                    onIncrease = { if (year < LocalDate.now().year - 13) year++ }
                )
                StepperRow(
                    label = "Month",
                    value = LocalDate.of(year, month, 1).format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault())),
                    onDecrease = { month = if (month > 1) month - 1 else 12 },
                    onIncrease = { month = if (month < 12) month + 1 else 1 }
                )
                StepperRow(
                    label = "Day",
                    value = clampedDay.toString(),
                    onDecrease = { day = if (clampedDay > 1) clampedDay - 1 else maxDays },
                    onIncrease = { day = if (clampedDay < maxDays) clampedDay + 1 else 1 }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = LocalDate.of(year, month, clampedDay)
                    onConfirm(chosen.toString())
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthPrimaryInk,
                    contentColor = Color.White
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Done", maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel", color = AuthSecondaryInk, maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AuthCanvasBackground)
            .border(1.dp, AuthHairlineBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = AuthSecondaryInk,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            softWrap = false
        )
        IconButton(
            onClick = onDecrease,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = AuthPrimaryInk)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = AuthPrimaryInk,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.defaultMinSize(minWidth = 52.dp)
        )
        IconButton(
            onClick = onIncrease,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = AuthPrimaryInk)
        }
    }
}

@Composable
fun AssignedSexPickerDialog(
    selected: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var currentSelection by remember(selected) {
        mutableStateOf(selected ?: AssignedSexOptions.first())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuthCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Assigned sex",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AuthPrimaryInk,
                maxLines = 1,
                softWrap = false
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AssignedSexOptions.forEach { option ->
                    val isChosen = currentSelection == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isChosen) AuthCanvasBackground else Color.Transparent)
                            .clickable { currentSelection = option }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadioButton(
                            selected = isChosen,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AuthPrimaryInk,
                                unselectedColor = AuthSecondaryInk
                            )
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = AuthPrimaryInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(currentSelection) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthPrimaryInk,
                    contentColor = Color.White
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Done", maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel", color = AuthSecondaryInk, maxLines = 1, softWrap = false)
            }
        }
    )
}
