package com.pulsehealth.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pulsehealth.app.PulseHealthApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Restores scheduled hydration alarms after device reboot, app update, or clock/timezone change.
 */
class ReminderBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? PulseHealthApplication ?: run {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val container = app.container
                val enabled = container.preferencesRepository.remindersEnabled.first()
                if (!enabled) return@launch

                val settings = ReminderSettings(
                    enabled = true,
                    intervalHours = container.preferencesRepository.reminderIntervalHours.first(),
                    quietHoursStartHour = container.preferencesRepository.quietHoursStartHour.first(),
                    quietHoursEndHour = container.preferencesRepository.quietHoursEndHour.first()
                )
                container.reminderScheduler.scheduleReminders(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
    }
}
