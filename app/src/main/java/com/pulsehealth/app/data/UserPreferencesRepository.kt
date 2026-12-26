package com.pulsehealth.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.userDataStore by preferencesDataStore(name = "pulse_user_preferences")

class UserPreferencesRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PreferencesRepository {

    private object Keys {
        val hiddenCards = stringSetPreferencesKey("hidden_cards")
        val waterGoalLiters = doublePreferencesKey("water_goal_liters")
        val stepGoal = longPreferencesKey("step_goal")
        val calorieGoal = longPreferencesKey("calorie_goal")
        val sleepGoalMinutes = longPreferencesKey("sleep_goal_minutes")
        val syncWaterToHealthConnect = booleanPreferencesKey("sync_water_to_health_connect")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val remindersEnabled = booleanPreferencesKey("reminders_enabled")
        val reminderIntervalHours = intPreferencesKey("reminder_interval_hours")
        val quietHoursStartHour = intPreferencesKey("quiet_hours_start_hour")
        val quietHoursEndHour = intPreferencesKey("quiet_hours_end_hour")
        val biometricLockEnabled = booleanPreferencesKey("biometric_lock_enabled")
        val biometricLockTimeoutSeconds = longPreferencesKey("biometric_lock_timeout_seconds")
        val profileDisplayName = stringPreferencesKey("profile_display_name")
        val birthDateIso = stringPreferencesKey("birth_date_iso")
        val assignedSex = stringPreferencesKey("assigned_sex")
        val heightCm = doublePreferencesKey("height_cm")
        val weightKg = doublePreferencesKey("weight_kg")
        val useMetricUnits = booleanPreferencesKey("use_metric_units")
        val consentAcceptedAtMillis = longPreferencesKey("consent_accepted_at_millis")
        val marketingOptIn = booleanPreferencesKey("marketing_opt_in")
    }

    override val hiddenCards: Flow<Set<String>> =
        context.userDataStore.data.map { preferences ->
            val raw = preferences[Keys.hiddenCards] ?: emptySet()
            raw.map { FavoriteCardId.normalize(it) }.toSet()
        }

    override val waterGoalLiters: Flow<Double> =
        context.userDataStore.data.map { it[Keys.waterGoalLiters] ?: 2.0 }

    override val stepGoal: Flow<Long> =
        context.userDataStore.data.map { it[Keys.stepGoal] ?: 10_000L }

    override val calorieGoal: Flow<Long> =
        context.userDataStore.data.map { it[Keys.calorieGoal] ?: 500L }

    override val sleepGoalMinutes: Flow<Long> =
        context.userDataStore.data.map { it[Keys.sleepGoalMinutes] ?: 480L }

    override val syncWaterToHealthConnect: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.syncWaterToHealthConnect] ?: false }

    override val onboardingCompleted: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.onboardingCompleted] ?: false }

    override val remindersEnabled: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.remindersEnabled] ?: false }

    override val reminderIntervalHours: Flow<Int> =
        context.userDataStore.data.map { it[Keys.reminderIntervalHours] ?: 2 }

    override val quietHoursStartHour: Flow<Int> =
        context.userDataStore.data.map { it[Keys.quietHoursStartHour] ?: 22 }

    override val quietHoursEndHour: Flow<Int> =
        context.userDataStore.data.map { it[Keys.quietHoursEndHour] ?: 8 }

    override val biometricLockEnabled: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.biometricLockEnabled] ?: false }

    override val biometricLockTimeoutSeconds: Flow<Long> =
        context.userDataStore.data.map { it[Keys.biometricLockTimeoutSeconds] ?: 0L }

    override val profileDisplayName: Flow<String?> =
        context.userDataStore.data.map { it[Keys.profileDisplayName] }

    override val birthDateIso: Flow<String?> =
        context.userDataStore.data.map { it[Keys.birthDateIso] }

    override val assignedSex: Flow<String?> =
        context.userDataStore.data.map { it[Keys.assignedSex] }

    override val heightCm: Flow<Double?> =
        context.userDataStore.data.map { it[Keys.heightCm] }

    override val weightKg: Flow<Double?> =
        context.userDataStore.data.map { it[Keys.weightKg] }

    override val useMetricUnits: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.useMetricUnits] ?: true }

    override val consentAcceptedAtMillis: Flow<Long?> =
        context.userDataStore.data.map { it[Keys.consentAcceptedAtMillis] }

    override val marketingOptIn: Flow<Boolean> =
        context.userDataStore.data.map { it[Keys.marketingOptIn] ?: false }

    override suspend fun toggleCard(id: String): Unit = withContext(ioDispatcher) {
        val canonical = FavoriteCardId.normalize(id)
        context.userDataStore.edit { preferences ->
            val cards = (preferences[Keys.hiddenCards] ?: emptySet())
                .map { FavoriteCardId.normalize(it) }
                .toMutableSet()
            if (!cards.add(canonical)) cards.remove(canonical)
            preferences[Keys.hiddenCards] = cards
        }
    }

    override suspend fun setWaterGoalLiters(goalLiters: Double): Unit = withContext(ioDispatcher) {
        require(goalLiters in 0.5..10.0) { "Water goal must be between 0.5 and 10.0 liters" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.waterGoalLiters] = goalLiters
        }
    }

    override suspend fun setStepGoal(steps: Long): Unit = withContext(ioDispatcher) {
        require(steps in 1_000L..100_000L) { "Step goal must be between 1,000 and 100,000 steps" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.stepGoal] = steps
        }
    }

    override suspend fun setCalorieGoal(calories: Long): Unit = withContext(ioDispatcher) {
        require(calories in 50L..10_000L) { "Calorie goal must be between 50 and 10,000 kcal" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.calorieGoal] = calories
        }
    }

    override suspend fun setSleepGoalMinutes(minutes: Long): Unit = withContext(ioDispatcher) {
        require(minutes in 60L..1_440L) { "Sleep goal must be between 60 and 1,440 minutes" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.sleepGoalMinutes] = minutes
        }
    }

    override suspend fun setSyncWaterToHealthConnect(enabled: Boolean): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.syncWaterToHealthConnect] = enabled
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.onboardingCompleted] = completed
        }
    }

    override suspend fun setRemindersEnabled(enabled: Boolean): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.remindersEnabled] = enabled
        }
    }

    override suspend fun setReminderIntervalHours(hours: Int): Unit = withContext(ioDispatcher) {
        require(hours in 1..12) { "Reminder interval must be between 1 and 12 hours" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.reminderIntervalHours] = hours
        }
    }

    override suspend fun setQuietHours(startHour: Int, endHour: Int): Unit = withContext(ioDispatcher) {
        require(startHour in 0..23 && endHour in 0..23) { "Hours must be between 0 and 23" }
        context.userDataStore.edit { preferences ->
            preferences[Keys.quietHoursStartHour] = startHour
            preferences[Keys.quietHoursEndHour] = endHour
        }
    }

    override suspend fun setBiometricLockEnabled(enabled: Boolean): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.biometricLockEnabled] = enabled
        }
    }

    override suspend fun setBiometricLockTimeoutSeconds(seconds: Long): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.biometricLockTimeoutSeconds] = seconds.coerceAtLeast(0L)
        }
    }

    override suspend fun savePersonalProfile(
        displayName: String?,
        birthDateIso: String?,
        assignedSex: String?,
        heightCm: Double?,
        weightKg: Double?
    ): Unit = withContext(ioDispatcher) {
        if (heightCm != null) {
            require(heightCm in 50.0..280.0) { "Height must be between 50 and 280 cm" }
        }
        if (weightKg != null) {
            require(weightKg in 20.0..500.0) { "Weight must be between 20 and 500 kg" }
        }
        context.userDataStore.edit { preferences ->
            val trimmedName = displayName?.trim()?.takeIf { it.isNotEmpty() }
            if (trimmedName != null) preferences[Keys.profileDisplayName] = trimmedName
            else preferences.remove(Keys.profileDisplayName)

            val trimmedDob = birthDateIso?.trim()?.takeIf { it.isNotEmpty() }
            if (trimmedDob != null) preferences[Keys.birthDateIso] = trimmedDob
            else preferences.remove(Keys.birthDateIso)

            val trimmedSex = assignedSex?.trim()?.takeIf { it.isNotEmpty() }
            if (trimmedSex != null) preferences[Keys.assignedSex] = trimmedSex
            else preferences.remove(Keys.assignedSex)

            if (heightCm != null) preferences[Keys.heightCm] = heightCm
            else preferences.remove(Keys.heightCm)

            if (weightKg != null) preferences[Keys.weightKg] = weightKg
            else preferences.remove(Keys.weightKg)
        }
    }

    override suspend fun setUseMetricUnits(useMetric: Boolean): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences[Keys.useMetricUnits] = useMetric
        }
    }

    override suspend fun recordConsent(acceptedAtMillis: Long, marketingOptIn: Boolean): Unit =
        withContext(ioDispatcher) {
            context.userDataStore.edit { preferences ->
                preferences[Keys.consentAcceptedAtMillis] = acceptedAtMillis
                preferences[Keys.marketingOptIn] = marketingOptIn
            }
        }

    override suspend fun clearAllPreferences(): Unit = withContext(ioDispatcher) {
        context.userDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

typealias DataStorePreferencesRepository = UserPreferencesRepository
