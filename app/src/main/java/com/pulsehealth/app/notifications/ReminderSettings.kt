package com.pulsehealth.app.notifications

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Configuration for local opt-in hydration reminders.
 *
 * @param enabled Whether recurring reminders are scheduled.
 * @param intervalHours Recurrence frequency in hours (e.g. every 1, 2, or 3 hours).
 * @param quietHoursStartHour Start of quiet hours (24-hour format, e.g. 22 for 10 PM).
 * @param quietHoursEndHour End of quiet hours (24-hour format, e.g. 8 for 8 AM).
 */
data class ReminderSettings(
    val enabled: Boolean = false,
    val intervalHours: Int = 2,
    val quietHoursStartHour: Int = 22,
    val quietHoursEndHour: Int = 8
) {
    val hasQuietHours: Boolean
        get() = quietHoursStartHour != quietHoursEndHour

    /**
     * Checks whether the given hour falls inside the configured quiet hours window.
     */
    fun isQuietTime(currentHour: Int): Boolean {
        require(currentHour in 0..23) { "Hour must be between 0 and 23" }
        return if (quietHoursStartHour > quietHoursEndHour) {
            // Over midnight: e.g. 22:00 to 08:00
            currentHour >= quietHoursStartHour || currentHour < quietHoursEndHour
        } else if (quietHoursStartHour < quietHoursEndHour) {
            // Same day window: e.g. 13:00 to 15:00
            currentHour in quietHoursStartHour until quietHoursEndHour
        } else {
            // Start == End means quiet hours disabled
            false
        }
    }

    /**
     * Computes the next epoch millisecond at which a reminder should trigger, advancing past
     * quiet hours to [quietHoursEndHour]:00 when the interval lands inside a quiet window.
     */
    fun nextTriggerEpochMillis(
        nowEpochMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val now = Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId)
        val hours = intervalHours.coerceIn(1, 12).toLong()
        val candidate = now.plusHours(hours)
        if (!hasQuietHours || !isQuietTime(candidate.hour)) {
            return candidate.toInstant().toEpochMilli()
        }

        var nextAllowed = candidate
            .withHour(quietHoursEndHour.coerceIn(0, 23))
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        if (!nextAllowed.isAfter(candidate)) {
            nextAllowed = nextAllowed.plusDays(1)
        }
        return nextAllowed.toInstant().toEpochMilli()
    }
}
