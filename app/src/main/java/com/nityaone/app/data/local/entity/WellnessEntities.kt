package com.nityaone.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * HydrationSettingsEntity
 * Stores user-customized hydration target and local reminder preferences.
 */
@Entity(
    tableName = "hydration_settings"
)
data class HydrationSettingsEntity(
    @PrimaryKey val ownerUid: String,
    val dailyGoalMl: Int = 2500,
    val reminderEnabled: Boolean = false,
    val reminderIntervalMinutes: Int = 120, // e.g. 60, 90, 120, 180
    val reminderStartTimeMinutes: Int = 8 * 60,  // 8:00 AM
    val reminderEndTimeMinutes: Int = 22 * 60,   // 10:00 PM
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * WaterLogEntity
 * Individual water consumption entry.
 */
@Entity(
    tableName = "water_logs",
    indices = [
        Index(value = ["ownerUid", "dateEpochDay"]),
        Index(value = ["ownerUid", "timestamp"])
    ]
)
data class WaterLogEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val amountMl: Int,
    val timestamp: Long,
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * SleepSettingsEntity
 * Target duration in minutes and optional preferred sleep schedule.
 */
@Entity(
    tableName = "sleep_settings"
)
data class SleepSettingsEntity(
    @PrimaryKey val ownerUid: String,
    val targetDurationMinutes: Int = 480, // 8 hours default
    val preferredBedtimeMinutes: Int? = 23 * 60, // 11:00 PM
    val preferredWakeTimeMinutes: Int? = 7 * 60,  // 7:00 AM
    val activeSleepTrackingStartMs: Long? = null, // Persists Start Sleep epoch timestamp across app restarts
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * SleepSessionEntity
 * Manual or tracked sleep session. Supports sessions crossing midnight.
 */
@Entity(
    tableName = "sleep_sessions",
    indices = [
        Index(value = ["ownerUid", "wakeDateEpochDay"]),
        Index(value = ["ownerUid", "sleepStartEpochMs"])
    ]
)
data class SleepSessionEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val sleepStartEpochMs: Long,
    val wakeEpochMs: Long,
    val durationMinutes: Int,
    val wakeDateEpochDay: Long, // Grouped by the day user woke up
    val quality: String? = null, // POOR, OKAY, GOOD, GREAT
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * WeightEntryEntity
 * Stores weight in standard metric kg. Converted in UI if lb selected.
 */
@Entity(
    tableName = "weight_entries",
    indices = [
        Index(value = ["ownerUid", "timestamp"]),
        Index(value = ["ownerUid", "dateEpochDay"])
    ]
)
data class WeightEntryEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val weightKg: Float,
    val timestamp: Long,
    val dateEpochDay: Long,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * UserHeightEntity
 * Optional height setting for local BMI calculation. Height in cm.
 */
@Entity(
    tableName = "user_height"
)
data class UserHeightEntity(
    @PrimaryKey val ownerUid: String,
    val heightCm: Float,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * WellnessCheckInEntity
 * Exactly one daily check-in per user per dateEpochDay.
 */
@Entity(
    tableName = "wellness_check_ins",
    indices = [
        Index(value = ["ownerUid", "dateEpochDay"], unique = true)
    ]
)
data class WellnessCheckInEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val dateEpochDay: Long,
    val moodScore: Int,   // 1 to 5
    val energyScore: Int, // 1 to 5
    val stressScore: Int, // 1 to 5
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
