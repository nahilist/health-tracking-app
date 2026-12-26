package com.pulsehealth.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.AlarmManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Clock
import java.time.ZoneId
import java.util.concurrent.TimeUnit

interface ReminderScheduler {
    fun scheduleReminders(intervalHours: Int)

    fun scheduleReminders(settings: ReminderSettings) {
        scheduleReminders(settings.intervalHours)
    }

    fun cancelReminders()
}

/**
 * Schedules hydration reminders using both AlarmManager (survives swiping/closing the app from
 * recents and Doze idle windows via `setAndAllowWhileIdle`) and WorkManager periodic backup
 * with an initial delay.
 */
class WorkManagerReminderScheduler(
    private val context: Context,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ReminderScheduler {

    override fun scheduleReminders(intervalHours: Int) {
        scheduleReminders(ReminderSettings(enabled = true, intervalHours = intervalHours))
    }

    override fun scheduleReminders(settings: ReminderSettings) {
        val hours = settings.intervalHours.coerceIn(1, 12)
        val nowMillis = clock.millis()
        val triggerAtMillis = settings.nextTriggerEpochMillis(
            nowEpochMillis = nowMillis,
            zoneId = zoneId
        )
        val initialDelayMinutes = ((triggerAtMillis - nowMillis).coerceAtLeast(60_000L)) / 60_000L

        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            if (alarmManager != null) {
                AlarmManagerCompat.setAndAllowWhileIdle(
                    alarmManager,
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    buildAlarmPendingIntent()
                )
            }
        }

        runCatching {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(
                hours.toLong(),
                TimeUnit.HOURS
            )
                .setInitialDelay(initialDelayMinutes.coerceAtLeast(1L), TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME_REMINDERS,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }

    override fun cancelReminders() {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.cancel(buildAlarmPendingIntent())
        }
        runCatching {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME_REMINDERS)
        }
    }

    private fun buildAlarmPendingIntent(): PendingIntent {
        val intent = Intent(context, HydrationReminderReceiver::class.java).apply {
            action = NotificationHelper.ACTION_SHOW_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val WORK_NAME_REMINDERS = "pulse_hydration_reminders_work"
        const val ALARM_REQUEST_CODE = 1002
    }
}

class NoOpReminderScheduler : ReminderScheduler {
    var scheduledInterval: Int? = null
    var lastSettings: ReminderSettings? = null
    var isCancelled: Boolean = false

    override fun scheduleReminders(intervalHours: Int) {
        scheduledInterval = intervalHours
        lastSettings = ReminderSettings(enabled = true, intervalHours = intervalHours)
        isCancelled = false
    }

    override fun scheduleReminders(settings: ReminderSettings) {
        scheduledInterval = settings.intervalHours
        lastSettings = settings
        isCancelled = false
    }

    override fun cancelReminders() {
        isCancelled = true
        scheduledInterval = null
        lastSettings = null
    }
}
