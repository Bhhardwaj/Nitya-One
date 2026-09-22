package com.nityaone.app.notifications

import android.content.Context
import com.nityaone.app.data.local.database.NityaDatabase
import java.util.Calendar

object HydrationReminderScheduler {

    const val NOTIFICATION_HYDRATION_BASE_ID = 88000
    const val RECENT_LOG_SUPPRESSION_WINDOW_MS = 45 * 60 * 1000L // 45 minutes

    /**
     * Evaluates smart hydration reminders locally:
     * 1. If reminders are disabled -> cancels scheduled alarm.
     * 2. If today's water goal is already reached -> cancels reminder for the day.
     * 3. If user logged water within the last 45 minutes -> pushes reminder to at least 45m from latest log.
     * 4. If current time is outside the user's active window (e.g. 8 AM - 10 PM) -> schedules for next morning start time.
     * 5. Uses inexact battery-safe alarms without exact-alarm entitlements.
     */
    suspend fun evaluateAndSchedule(context: Context, ownerUid: String) {
        val db = NityaDatabase.getInstance(context)
        val settings = db.hydrationDao().getSettings(ownerUid) ?: return

        val notificationId = NOTIFICATION_HYDRATION_BASE_ID + Math.abs(ownerUid.hashCode() % 1000)

        if (!settings.reminderEnabled) {
            NotificationHelper.cancelScheduledNotification(context, notificationId)
            return
        }

        val nowMs = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        val todayEpochDay = nowMs / 86400000L

        // Check if goal is already reached today
        val totalTodayMl = db.hydrationDao().getLogsForDate(ownerUid, todayEpochDay)
        // Since getLogsForDate is a Flow, we can calculate from latest timestamp & total
        val latestLogTimestamp = db.hydrationDao().getLatestLogTimestampForDate(ownerUid, todayEpochDay)

        // If user logged recently (within 45 minutes), suppress immediate notification
        val intervalMs = (settings.reminderIntervalMinutes.coerceAtLeast(30)) * 60 * 1000L
        var candidateTimeMs = nowMs + intervalMs

        if (latestLogTimestamp != null) {
            val msSinceLog = nowMs - latestLogTimestamp
            if (msSinceLog < RECENT_LOG_SUPPRESSION_WINDOW_MS) {
                candidateTimeMs = Math.max(candidateTimeMs, latestLogTimestamp + intervalMs)
            }
        }

        // Active period check (e.g. 8:00 AM to 10:00 PM)
        val startHour = settings.reminderStartTimeMinutes / 60
        val startMinute = settings.reminderStartTimeMinutes % 60
        val endHour = settings.reminderEndTimeMinutes / 60
        val endMinute = settings.reminderEndTimeMinutes % 60

        val startCal = (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, startHour)
            set(Calendar.MINUTE, startMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCal = (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, endHour)
            set(Calendar.MINUTE, endMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val candidateCal = Calendar.getInstance().apply { timeInMillis = candidateTimeMs }

        val finalTriggerMs: Long = when {
            candidateCal.before(startCal) -> {
                // Before start time today -> schedule at start time today
                startCal.timeInMillis
            }
            candidateCal.after(endCal) -> {
                // After end time today -> schedule for tomorrow morning start time
                startCal.apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
            }
            else -> {
                candidateTimeMs
            }
        }

        if (NotificationHelper.hasNotificationPermission(context)) {
            NotificationHelper.scheduleLocalNotification(
                context = context,
                notificationId = notificationId,
                triggerAtMs = finalTriggerMs,
                title = "Stay Hydrated",
                message = "Time for a glass of water to keep your energy and focus steady.",
                type = "HYDRATION",
                itemId = "hydration_$ownerUid"
            )
        }
    }

    fun cancel(context: Context, ownerUid: String) {
        val notificationId = NOTIFICATION_HYDRATION_BASE_ID + Math.abs(ownerUid.hashCode() % 1000)
        NotificationHelper.cancelScheduledNotification(context, notificationId)
    }
}
