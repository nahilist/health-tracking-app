package com.pulsehealth.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pulsehealth.app.MainActivity
import com.pulsehealth.app.R
import java.util.Locale

object NotificationHelper {

    const val CHANNEL_ID = "pulse_hydration_reminders"
    const val NOTIFICATION_ID = 1001
    const val ACTION_QUICK_ADD_WATER = "com.pulsehealth.app.ACTION_QUICK_ADD_WATER"
    const val ACTION_SHOW_REMINDER = "com.pulsehealth.app.ACTION_SHOW_HYDRATION_REMINDER"
    const val EXTRA_AMOUNT_ML = "extra_amount_ml"
    private const val PREFS_NAME = "pulse_reminder_delivery"
    private const val KEY_LAST_SHOWN_EPOCH = "last_shown_epoch_millis"
    private const val DEDUP_WINDOW_MILLIS = 30L * 60L * 1000L

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Hydration Reminders"
            val descriptionText = "Reminders to log and drink water throughout the day"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            notificationManager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun areNotificationsEnabled(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)
        val managerCompat = NotificationManagerCompat.from(context)
        if (!managerCompat.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = manager?.getNotificationChannel(CHANNEL_ID)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
            }
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun shouldSuppressDuplicate(
        context: Context,
        nowEpochMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getLong(KEY_LAST_SHOWN_EPOCH, 0L)
        return lastShown > 0L && (nowEpochMillis - lastShown) in 0 until DEDUP_WINDOW_MILLIS
    }

    fun markReminderDelivered(
        context: Context,
        nowEpochMillis: Long = System.currentTimeMillis()
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_SHOWN_EPOCH, nowEpochMillis)
            .apply()
    }

    fun showHydrationReminder(
        context: Context,
        currentWaterLiters: Double,
        goalWaterLiters: Double
    ): Boolean {
        createNotificationChannel(context)

        if (!areNotificationsEnabled(context)) {
            return false
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val quickAddIntent = Intent(context, HydrationActionReceiver::class.java).apply {
            action = ACTION_QUICK_ADD_WATER
            putExtra(EXTRA_AMOUNT_ML, 250)
        }
        val quickAddPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            quickAddIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val formattedCurrent = String.format(Locale.getDefault(), "%.1f", currentWaterLiters)
        val formattedGoal = String.format(Locale.getDefault(), "%.1f", goalWaterLiters)

        val message = if (currentWaterLiters < goalWaterLiters) {
            "You've logged ${formattedCurrent}L of your ${formattedGoal}L daily goal. Drink a glass of water!"
        } else {
            "Great job! You've reached your daily goal of ${formattedGoal}L. Keep staying refreshed!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_water)
            .setContentTitle("Hydration Check-in")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                R.drawable.ic_notification_water,
                "+250 ml",
                quickAddPendingIntent
            )
            .build()

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                false
            } else {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
                true
            }
        } catch (_: SecurityException) {
            false
        }
    }

    fun cancelReminder(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
