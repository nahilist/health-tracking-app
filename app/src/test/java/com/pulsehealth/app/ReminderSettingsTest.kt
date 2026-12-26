package com.pulsehealth.app

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.pulsehealth.app.notifications.HydrationReminderReceiver
import com.pulsehealth.app.notifications.NoOpReminderScheduler
import com.pulsehealth.app.notifications.NotificationHelper
import com.pulsehealth.app.notifications.ReminderBootReceiver
import com.pulsehealth.app.notifications.ReminderSettings
import com.pulsehealth.app.notifications.WorkManagerReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReminderSettingsTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun quietHoursOverMidnightDetectsNightAndDayCorrectly() {
        val settings = ReminderSettings(
            enabled = true,
            intervalHours = 2,
            quietHoursStartHour = 22,
            quietHoursEndHour = 8
        )

        assertTrue(settings.isQuietTime(22))
        assertTrue(settings.isQuietTime(23))
        assertTrue(settings.isQuietTime(0))
        assertTrue(settings.isQuietTime(3))
        assertTrue(settings.isQuietTime(7))

        assertFalse(settings.isQuietTime(8))
        assertFalse(settings.isQuietTime(9))
        assertFalse(settings.isQuietTime(12))
        assertFalse(settings.isQuietTime(18))
        assertFalse(settings.isQuietTime(21))
    }

    @Test
    fun sameDayQuietHoursWindowDetectsCorrectly() {
        val settings = ReminderSettings(
            enabled = true,
            quietHoursStartHour = 13,
            quietHoursEndHour = 16
        )

        assertFalse(settings.isQuietTime(12))
        assertTrue(settings.isQuietTime(13))
        assertTrue(settings.isQuietTime(14))
        assertTrue(settings.isQuietTime(15))
        assertFalse(settings.isQuietTime(16))
        assertFalse(settings.isQuietTime(20))
    }

    @Test
    fun noQuietWindowWhenStartEqualsEnd() {
        val settings = ReminderSettings(
            enabled = true,
            quietHoursStartHour = 0,
            quietHoursEndHour = 0
        )

        assertFalse(settings.hasQuietHours)
        assertFalse(settings.isQuietTime(0))
        assertFalse(settings.isQuietTime(12))
        assertFalse(settings.isQuietTime(23))
    }

    @Test
    fun nextTriggerEpochMillisSkipsQuietHoursAndSchedulesAtWakeupHour() {
        val zone = ZoneId.of("UTC")
        val settings = ReminderSettings(
            enabled = true,
            intervalHours = 2,
            quietHoursStartHour = 22,
            quietHoursEndHour = 8
        )

        // 14:20 -> 16:20 same day
        val afternoon = ZonedDateTime.of(2026, 12, 26, 14, 20, 0, 0, zone)
        val afternoonNext = Instant.ofEpochMilli(
            settings.nextTriggerEpochMillis(afternoon.toInstant().toEpochMilli(), zone)
        ).atZone(zone)
        assertEquals(26, afternoonNext.dayOfMonth)
        assertEquals(16, afternoonNext.hour)
        assertEquals(20, afternoonNext.minute)

        // 22:58 (+2h = 00:58 in quiet) -> advances to 08:00 next morning
        val night = ZonedDateTime.of(2026, 12, 26, 22, 58, 0, 0, zone)
        val nightNext = Instant.ofEpochMilli(
            settings.nextTriggerEpochMillis(night.toInstant().toEpochMilli(), zone)
        ).atZone(zone)
        assertEquals(27, nightNext.dayOfMonth)
        assertEquals(8, nightNext.hour)
        assertEquals(0, nightNext.minute)

        // Quiet hours Off (0..0) -> 22:58 + 2h fires at 00:58 next day
        val noQuietSettings = settings.copy(quietHoursStartHour = 0, quietHoursEndHour = 0)
        val noQuietNext = Instant.ofEpochMilli(
            noQuietSettings.nextTriggerEpochMillis(night.toInstant().toEpochMilli(), zone)
        ).atZone(zone)
        assertEquals(27, noQuietNext.dayOfMonth)
        assertEquals(0, noQuietNext.hour)
        assertEquals(58, noQuietNext.minute)
    }

    @Test
    fun noOpReminderSchedulerTracksState() {
        val scheduler = NoOpReminderScheduler()
        assertFalse(scheduler.isCancelled)
        assertEquals(null, scheduler.scheduledInterval)

        scheduler.scheduleReminders(3)
        assertEquals(3, scheduler.scheduledInterval)
        assertFalse(scheduler.isCancelled)

        scheduler.cancelReminders()
        assertTrue(scheduler.isCancelled)
        assertEquals(null, scheduler.scheduledInterval)
    }

    @Test
    fun workManagerReminderSchedulerArmsAndCancelsAlarmManager() {
        val zone = ZoneId.of("UTC")
        val fixedNow = ZonedDateTime.of(2026, 12, 26, 14, 0, 0, 0, zone).toInstant()
        val scheduler = WorkManagerReminderScheduler(
            context = context,
            clock = Clock.fixed(fixedNow, zone),
            zoneId = zone
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)

        scheduler.scheduleReminders(
            ReminderSettings(
                enabled = true,
                intervalHours = 2,
                quietHoursStartHour = 22,
                quietHoursEndHour = 8
            )
        )
        val scheduled = shadowAlarmManager.nextScheduledAlarm
        assertNotNull(scheduled)
        assertEquals(fixedNow.toEpochMilli() + 2 * 3_600_000L, scheduled!!.triggerAtTime)

        scheduler.cancelReminders()
        assertNull(shadowAlarmManager.nextScheduledAlarm)
    }

    @Test
    fun notificationHelperDeduplicatesWithinThirtyMinutes() {
        val t0 = 1_700_000_000_000L
        assertFalse(NotificationHelper.shouldSuppressDuplicate(context, t0))

        NotificationHelper.markReminderDelivered(context, t0)
        assertTrue(NotificationHelper.shouldSuppressDuplicate(context, t0 + 5 * 60_000L))
        assertFalse(NotificationHelper.shouldSuppressDuplicate(context, t0 + 31 * 60_000L))
    }

    @Test
    fun receiversIgnoreUnrelatedIntentActionsSafely() {
        HydrationReminderReceiver().onReceive(context, Intent("com.pulsehealth.app.UNRELATED"))
        ReminderBootReceiver().onReceive(context, Intent("com.pulsehealth.app.UNRELATED"))
    }
}
