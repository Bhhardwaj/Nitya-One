package com.nityaone.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["ownerUid", "dateEpochDay"]),
        Index(value = ["ownerUid", "status"])
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String,
    val dateEpochDay: Long,
    val timeMinutes: Int?,
    val priority: String, // LOW, NORMAL, HIGH
    val status: String,   // PENDING, COMPLETED, SKIPPED, CANCELLED
    val category: String,
    val reminderEnabled: Boolean,
    val reminderMinutesBefore: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val completedAt: Long?
)

@Entity(
    tableName = "reminders",
    indices = [
        Index(value = ["ownerUid", "enabled"]),
        Index(value = ["ownerUid", "targetEpochMs"])
    ]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String,
    val targetEpochMs: Long,
    val repeatRule: String, // ONE_TIME, DAILY, WEEKLY, CUSTOM
    val repeatDaysMask: Int,
    val enabled: Boolean,
    val reminderType: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "scheduled_events",
    indices = [
        Index(value = ["ownerUid", "dateEpochDay"])
    ]
)
data class ScheduledEventEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val title: String,
    val notes: String,
    val dateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int?,
    val locationText: String,
    val reminderMinutesBefore: Int,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "routines",
    indices = [
        Index(value = ["ownerUid", "enabled"])
    ]
)
data class RoutineEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val description: String,
    val selectedDaysMask: Int,
    val startTimeMinutes: Int?,
    val enabled: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "routine_activities",
    indices = [
        Index(value = ["routineId", "orderIndex"])
    ]
)
data class RoutineActivityEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val title: String,
    val orderIndex: Int,
    val timeOffsetMinutes: Int,
    val enabled: Boolean
)

@Entity(
    tableName = "habits",
    indices = [
        Index(value = ["ownerUid", "enabled"])
    ]
)
data class HabitEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val title: String,
    val iconIdentifier: String,
    val selectedDaysMask: Int,
    val reminderTimeMinutes: Int?,
    val enabled: Boolean,
    val createdAt: Long
)

@Entity(
    tableName = "completion_records",
    indices = [
        Index(value = ["ownerUid", "itemId", "dateEpochDay"], unique = true),
        Index(value = ["ownerUid", "dateEpochDay"]),
        Index(value = ["itemId"])
    ]
)
data class CompletionRecordEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val itemType: String, // HABIT, TASK, ROUTINE_ACTIVITY
    val itemId: String,
    val dateEpochDay: Long,
    val completedAt: Long
)
