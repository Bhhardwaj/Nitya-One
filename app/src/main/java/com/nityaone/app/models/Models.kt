package com.nityaone.app.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TimelineCategory(val title: String) {
    MORNING("Morning"),
    WORK("Work"),
    HEALTH("Health"),
    EVENING("Evening"),
    NIGHT("Night")
}

enum class ItemType {
    TASK,
    ROUTINE,
    MEETING,
    METRIC,
    REMINDER
}

data class TimelineItem(
    val id: String,
    val title: String,
    val timeOrDetail: String,
    val category: TimelineCategory,
    val type: ItemType,
    val isCompleted: Boolean = false,
    val subtitle: String? = null,
    val progressValue: Float? = null,
    val targetValue: Float? = null,
    val unit: String? = null
)

data class PlanItem(
    val id: String,
    val title: String,
    val time: String,
    val type: ItemType,
    val isCompleted: Boolean = false,
    val categoryLabel: String,
    val locationOrNotes: String? = null,
    val priority: PlanPriority = PlanPriority.MEDIUM
)

enum class PlanPriority {
    LOW,
    MEDIUM,
    HIGH
}

enum class PlanTimeFilter(val label: String) {
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    THIS_WEEK("This Week")
}

data class WaterMetric(
    val currentLiters: Float = 1.6f,
    val targetLiters: Float = 3.0f
)

data class SleepMetric(
    val hours: Int = 6,
    val minutes: Int = 45,
    val targetHours: Int = 8,
    val deepSleepHours: Float = 2.2f,
    val remHours: Float = 1.8f
)

data class NutritionMetric(
    val consumedKcal: Int = 1280,
    val targetKcal: Int = 2100,
    val proteinGrams: Int = 75,
    val carbsGrams: Int = 140,
    val fatGrams: Int = 42
)

data class ActivityMetric(
    val currentSteps: Int = 4850,
    val targetSteps: Int = 8000,
    val activeMinutes: Int = 45,
    val caloriesBurned: Int = 340
)

data class HabitItem(
    val id: String,
    val title: String,
    val isCompleted: Boolean,
    val streakDays: Int,
    val iconName: String
)

data class DayActivity(
    val dayOfWeek: String, // "M", "T", "W", "T", "F", "S", "S"
    val scorePercentage: Float, // 0.0f to 1.0f
    val isToday: Boolean = false
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromNitya: Boolean,
    val timestamp: String,
    val actionSuggestion: String? = null
)

