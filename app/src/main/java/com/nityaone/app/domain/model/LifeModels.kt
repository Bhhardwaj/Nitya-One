package com.nityaone.app.domain.model

enum class ItemPriority {
    LOW,
    NORMAL,
    HIGH
}

enum class ItemStatus {
    PENDING,
    COMPLETED,
    SKIPPED,
    CANCELLED
}

enum class ScheduleType {
    ONE_TIME,
    DAILY,
    WEEKLY,
    CUSTOM
}

enum class ReminderType {
    TASK,
    MEETING,
    ROUTINE,
    HABIT,
    GENERAL
}

data class Task(
    val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String = "",
    val dateEpochDay: Long, // LocalDate.toEpochDay()
    val timeMinutes: Int? = null, // Minutes from midnight (e.g. 14*60 + 30 = 14:30), null = untimed
    val priority: ItemPriority = ItemPriority.NORMAL,
    val status: ItemStatus = ItemStatus.PENDING,
    val category: String = "General",
    val reminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

data class GeneralReminder(
    val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String = "",
    val targetEpochMs: Long, // Specific target timestamp
    val repeatRule: ScheduleType = ScheduleType.ONE_TIME,
    val repeatDaysMask: Int = 0, // Bitmask for days of week (1=Mon, 2=Tue, 4=Wed, etc.)
    val enabled: Boolean = true,
    val reminderType: ReminderType = ReminderType.GENERAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ScheduledEvent(
    val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String = "",
    val dateEpochDay: Long,
    val startTimeMinutes: Int, // Minutes from midnight
    val endTimeMinutes: Int? = null,
    val locationText: String = "",
    val reminderMinutesBefore: Int = 10, // 0, 5, 10, 15, 30, 60
    val status: ItemStatus = ItemStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Routine(
    val id: String,
    val ownerUid: String,
    val name: String,
    val description: String = "",
    val selectedDaysMask: Int = 127, // All 7 days bitmask default (Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64)
    val startTimeMinutes: Int? = null,
    val enabled: Boolean = true,
    val activities: List<RoutineActivity> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class RoutineActivity(
    val id: String,
    val routineId: String,
    val title: String,
    val orderIndex: Int,
    val timeOffsetMinutes: Int = 0,
    val enabled: Boolean = true
)

data class Habit(
    val id: String,
    val ownerUid: String,
    val title: String,
    val iconIdentifier: String = "habit",
    val selectedDaysMask: Int = 127,
    val reminderTimeMinutes: Int? = null,
    val enabled: Boolean = true,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isCompletedToday: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CompletionRecord(
    val id: String,
    val ownerUid: String,
    val itemType: String, // "HABIT", "TASK", "ROUTINE_ACTIVITY"
    val itemId: String,
    val dateEpochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)
