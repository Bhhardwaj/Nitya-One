package com.nityaone.app.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.nityaone.app.MainActivity
import com.nityaone.app.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action

        if (action == NotificationHelper.ACTION_MARK_DONE) {
            val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 0)
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notificationId)
            return
        }

        if (action == NotificationHelper.ACTION_SNOOZE) {
            val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 0)
            val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Nitya Reminder"
            val message = intent.getStringExtra(NotificationHelper.EXTRA_MESSAGE) ?: ""
            val type = intent.getStringExtra(NotificationHelper.EXTRA_TYPE) ?: "REMINDER"
            val itemId = intent.getStringExtra(NotificationHelper.EXTRA_ITEM_ID) ?: ""

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(notificationId)

            // Snooze for 10 minutes (10 * 60 * 1000 ms)
            val snoozeMs = System.currentTimeMillis() + (10 * 60 * 1000L)
            NotificationHelper.scheduleLocalNotification(
                context = context,
                notificationId = notificationId,
                triggerAtMs = snoozeMs,
                title = title,
                message = message,
                type = type,
                itemId = itemId
            )
            return
        }

        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, 1001)
        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Nitya One"
        val message = intent.getStringExtra(NotificationHelper.EXTRA_MESSAGE) ?: "You have a scheduled activity."
        val type = intent.getStringExtra(NotificationHelper.EXTRA_TYPE) ?: "REMINDER"
        val itemId = intent.getStringExtra(NotificationHelper.EXTRA_ITEM_ID) ?: ""

        val channelId = if (type == "MEETING") {
            NotificationHelper.CHANNEL_MEETINGS_ID
        } else {
            NotificationHelper.CHANNEL_REMINDERS_ID
        }

        // Tap opens MainActivity
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Done Action
        val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = NotificationHelper.ACTION_MARK_DONE
            putExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
        }
        val donePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 100000,
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Snooze Action (10 mins)
        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = NotificationHelper.ACTION_SNOOZE
            putExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationHelper.EXTRA_TITLE, title)
            putExtra(NotificationHelper.EXTRA_MESSAGE, message)
            putExtra(NotificationHelper.EXTRA_TYPE, type)
            putExtra(NotificationHelper.EXTRA_ITEM_ID, itemId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 200000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Done", donePendingIntent)
            .addAction(0, "Snooze 10m", snoozePendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
