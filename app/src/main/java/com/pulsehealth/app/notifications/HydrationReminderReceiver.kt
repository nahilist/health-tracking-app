package com.pulsehealth.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pulsehealth.app.PulseHealthApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Triggered by AlarmManager even when the app has been closed from recents.
 * Displays a hydration check-in when outside quiet hours and chains the next alarm.
 */
class HydrationReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != NotificationHelper.ACTION_SHOW_REMINDER) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? PulseHealthApplication ?: run {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val enabled = container.preferencesRepository.remindersEnabled.first()
                if (!enabled) {
                    container.reminderScheduler.cancelReminders()
                    return@launch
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

                if (!settings.isQuietTime(currentHour) &&
                    !NotificationHelper.shouldSuppressDuplicate(context, nowMillis)
                ) {
                    val todayWater = container.hydrationRepository.todayWaterLiters.first()
                    val goalWater = container.preferencesRepository.waterGoalLiters.first()
                    if (NotificationHelper.showHydrationReminder(context, todayWater, goalWater)) {
                        NotificationHelper.markReminderDelivered(context, nowMillis)
                    }
                }

                container.reminderScheduler.scheduleReminders(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
