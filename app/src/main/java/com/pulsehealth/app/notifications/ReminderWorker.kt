package com.pulsehealth.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pulsehealth.app.PulseHealthApplication
import kotlinx.coroutines.flow.first
import java.time.Instant

class ReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? PulseHealthApplication ?: return Result.success()
        val container = app.container

        val enabled = container.preferencesRepository.remindersEnabled.first()
        if (!enabled) {
            container.reminderScheduler.cancelReminders()
            return Result.success()
        }

        val interval = container.preferencesRepository.reminderIntervalHours.first()
        val quietStart = container.preferencesRepository.quietHoursStartHour.first()
        val quietEnd = container.preferencesRepository.quietHoursEndHour.first()
        val settings = ReminderSettings(
            enabled = true,
            intervalHours = interval,
            quietHoursStartHour = quietStart,
            quietHoursEndHour = quietEnd
        )

        val nowMillis = container.clock.millis()
        val currentHour = Instant.ofEpochMilli(nowMillis)
            .atZone(container.zoneId)
            .hour

        if (settings.isQuietTime(currentHour)) {
            container.reminderScheduler.scheduleReminders(settings)
            return Result.success()
        }

        if (!NotificationHelper.shouldSuppressDuplicate(applicationContext, nowMillis)) {
            val todayWater = container.hydrationRepository.todayWaterLiters.first()
            val goalWater = container.preferencesRepository.waterGoalLiters.first()
            if (NotificationHelper.showHydrationReminder(applicationContext, todayWater, goalWater)) {
                NotificationHelper.markReminderDelivered(applicationContext, nowMillis)
            }
        }

        container.reminderScheduler.scheduleReminders(settings)
        return Result.success()
    }
}
