package com.nityaone.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nityaone.app.data.local.database.NityaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            // Restore alarms for active reminders
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = NityaDatabase.getInstance(context)
                    val activeReminders = db.reminderDao().getAllSystemActiveReminders()
                    val nowMs = System.currentTimeMillis()

                    activeReminders.forEach { reminder ->
                        if (reminder.targetEpochMs > nowMs) {
                            NotificationHelper.scheduleLocalNotification(
                                context = context,
                                notificationId = reminder.id.hashCode(),
                                triggerAtMs = reminder.targetEpochMs,
                                title = reminder.title,
                                message = if (reminder.notes.isNotBlank()) reminder.notes else "Reminder from Nitya One",
                                type = reminder.reminderType,
                                itemId = reminder.id
                            )
                        }
                    }
                } catch (_: Exception) {
                    // Fail-safe during reboot
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
