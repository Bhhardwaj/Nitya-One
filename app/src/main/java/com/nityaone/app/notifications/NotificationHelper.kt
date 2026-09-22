package com.nityaone.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object NotificationHelper {

    const val CHANNEL_REMINDERS_ID = "nitya_reminders_channel"
    const val CHANNEL_REMINDERS_NAME = "Nitya Reminders"
    const val CHANNEL_REMINDERS_DESC = "Notifications for your tasks, routines, and daily reminders"

    const val CHANNEL_MEETINGS_ID = "nitya_meetings_channel"
    const val CHANNEL_MEETINGS_NAME = "Nitya Meetings"
    const val CHANNEL_MEETINGS_DESC = "Alerts for upcoming meetings and scheduled events"

    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_TYPE = "extra_type"
    const val EXTRA_ITEM_ID = "extra_item_id"

    const val ACTION_MARK_DONE = "com.nityaone.app.ACTION_MARK_DONE"
    const val ACTION_SNOOZE = "com.nityaone.app.ACTION_SNOOZE"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS_ID,
                CHANNEL_REMINDERS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_REMINDERS_DESC
                enableVibration(true)
            }

            val meetingsChannel = NotificationChannel(
                CHANNEL_MEETINGS_ID,
                CHANNEL_MEETINGS_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_MEETINGS_DESC
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(remindersChannel)
            notificationManager.createNotificationChannel(meetingsChannel)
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

    /**
     * Schedules a local notification using energy-efficient, inexact AlarmManager scheduling.
     * Respects Android energy policies and does not require dangerous exact-alarm permissions.
     */
    fun scheduleLocalNotification(
        context: Context,
        notificationId: Int,
        triggerAtMs: Long,
        title: String,
        message: String,
        type: String = "REMINDER",
        itemId: String = ""
    ) {
        // Only schedule for future times
        if (triggerAtMs <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_ITEM_ID, itemId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Energy-efficient scheduling (setWindow / set)
        // Standard non-exact alarm preserves battery while firing within a reasonable window
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMs,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMs,
                pendingIntent
            )
        }
    }

    fun cancelScheduledNotification(context: Context, notificationId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
