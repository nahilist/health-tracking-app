package com.pulsehealth.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface PreferencesRepository {
    val hiddenCards: Flow<Set<String>>
    val waterGoalLiters: Flow<Double>
    val stepGoal: Flow<Long>
    val calorieGoal: Flow<Long>
    val sleepGoalMinutes: Flow<Long>
    val syncWaterToHealthConnect: Flow<Boolean>
    val onboardingCompleted: Flow<Boolean>
    val remindersEnabled: Flow<Boolean>
    val reminderIntervalHours: Flow<Int>
    val quietHoursStartHour: Flow<Int>
    val quietHoursEndHour: Flow<Int>
    val biometricLockEnabled: Flow<Boolean>
    val biometricLockTimeoutSeconds: Flow<Long>

    val profileDisplayName: Flow<String?> get() = flowOf(null)
    val birthDateIso: Flow<String?> get() = flowOf(null)
    val assignedSex: Flow<String?> get() = flowOf(null)
    val heightCm: Flow<Double?> get() = flowOf(null)
    val weightKg: Flow<Double?> get() = flowOf(null)
    val useMetricUnits: Flow<Boolean> get() = flowOf(true)
    val consentAcceptedAtMillis: Flow<Long?> get() = flowOf(null)
    val marketingOptIn: Flow<Boolean> get() = flowOf(false)

    suspend fun toggleCard(id: String)
    suspend fun setWaterGoalLiters(goalLiters: Double)
    suspend fun setStepGoal(steps: Long)
    suspend fun setCalorieGoal(calories: Long)
    suspend fun setSleepGoalMinutes(minutes: Long)
    suspend fun setSyncWaterToHealthConnect(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setRemindersEnabled(enabled: Boolean)
    suspend fun setReminderIntervalHours(hours: Int)
    suspend fun setQuietHours(startHour: Int, endHour: Int)
    suspend fun setBiometricLockEnabled(enabled: Boolean)
    suspend fun setBiometricLockTimeoutSeconds(seconds: Long)
    suspend fun savePersonalProfile(
        displayName: String?,
        birthDateIso: String?,
        assignedSex: String?,
        heightCm: Double?,
        weightKg: Double?
    ) {}
    suspend fun setUseMetricUnits(useMetric: Boolean) {}
    suspend fun recordConsent(acceptedAtMillis: Long, marketingOptIn: Boolean) {}
    suspend fun clearAllPreferences()
}
