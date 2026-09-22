package com.nityaone.app.domain.model

enum class SleepQuality(val displayName: String) {
    POOR("Poor"),
    OKAY("Okay"),
    GOOD("Good"),
    GREAT("Great")
}

data class HydrationStatus(
    val ownerUid: String,
    val dailyGoalMl: Int = 2500,
    val consumedTodayMl: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderIntervalMinutes: Int = 120,
    val reminderStartTimeMinutes: Int = 8 * 60,
    val reminderEndTimeMinutes: Int = 22 * 60
) {
    val remainingMl: Int get() = (dailyGoalMl - consumedTodayMl).coerceAtLeast(0)
    val progressFraction: Float get() = if (dailyGoalMl > 0) (consumedTodayMl / dailyGoalMl.toFloat()).coerceIn(0f, 1f) else 0f
    val progressPercentage: Int get() = (progressFraction * 100).toInt()
    val isGoalReached: Boolean get() = consumedTodayMl >= dailyGoalMl && dailyGoalMl > 0
    val consumedLiters: Float get() = Math.round(consumedTodayMl / 100f) / 10f
    val goalLiters: Float get() = Math.round(dailyGoalMl / 100f) / 10f
}

data class WaterLogItem(
    val id: String,
    val ownerUid: String,
    val amountMl: Int,
    val timestamp: Long,
    val dateEpochDay: Long
)

data class DayWaterSummary(
    val dateEpochDay: Long,
    val dayLabel: String, // e.g. "Mon", "Tue"
    val totalMl: Int,
    val goalMl: Int
) {
    val progressFraction: Float get() = if (goalMl > 0) (totalMl / goalMl.toFloat()).coerceIn(0f, 1f) else 0f
}

data class SleepStatus(
    val ownerUid: String,
    val targetDurationMinutes: Int = 480,
    val latestSession: SleepSessionItem? = null,
    val activeTrackingStartMs: Long? = null, // if not null, currently tracking sleep
    val weeklyAverageMinutes: Int = 0
) {
    val isTrackingActive: Boolean get() = activeTrackingStartMs != null
    val targetHours: Float get() = Math.round((targetDurationMinutes / 60f) * 10f) / 10f
}

data class SleepSessionItem(
    val id: String,
    val ownerUid: String,
    val sleepStartEpochMs: Long,
    val wakeEpochMs: Long,
    val durationMinutes: Int,
    val wakeDateEpochDay: Long,
    val quality: SleepQuality? = null,
    val notes: String? = null
) {
    val hours: Int get() = durationMinutes / 60
    val minutes: Int get() = durationMinutes % 60
}

data class WeightStatus(
    val ownerUid: String,
    val latestWeightKg: Float? = null,
    val previousWeightKg: Float? = null,
    val heightCm: Float? = null,
    val usePounds: Boolean = false
) {
    val changeFromPreviousKg: Float? get() = if (latestWeightKg != null && previousWeightKg != null) {
        Math.round((latestWeightKg - previousWeightKg) * 10f) / 10f
    } else null

    val bmi: Float? get() = if (latestWeightKg != null && heightCm != null && heightCm > 0f) {
        val heightM = heightCm / 100f
        Math.round((latestWeightKg / (heightM * heightM)) * 10f) / 10f
    } else null

    fun displayWeight(kg: Float): String {
        return if (usePounds) {
            val lbs = Math.round(kg * 2.20462f * 10f) / 10f
            "$lbs lbs"
        } else {
            val roundedKg = Math.round(kg * 10f) / 10f
            "$roundedKg kg"
        }
    }
}

data class WeightItem(
    val id: String,
    val ownerUid: String,
    val weightKg: Float,
    val timestamp: Long,
    val dateEpochDay: Long,
    val notes: String? = null
)

data class WellnessCheckInItem(
    val id: String,
    val ownerUid: String,
    val dateEpochDay: Long,
    val moodScore: Int,   // 1 to 5
    val energyScore: Int, // 1 to 5
    val stressScore: Int, // 1 to 5
    val notes: String? = null
)
