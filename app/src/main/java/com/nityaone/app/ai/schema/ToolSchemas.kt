package com.nityaone.app.ai.schema

/**
 * Layer 3: Safe, isolated Gemini Tool input schemas.
 *
 * CRITICAL SECURITY INVARIANTS:
 * - NO ownerUid in ANY schema.
 * - NO database internals (createdAt, updatedAt, raw SQL, foreign keys).
 * - IDs are only exposed when updating/deleting an existing record.
 * - Nutritional macros are NEVER invented or accepted here for logged meals.
 * - BMI is NEVER accepted here; the application calculates it internally.
 * - Daily water totals are NEVER accepted here; the application aggregates internally.
 */

// ==========================================
// GROUP 1: TASKS
// ==========================================
data class CreateTaskArgs(
    val title: String,
    val date: String, // ISO YYYY-MM-DD
    val time: String? = null, // HH:mm
    val notes: String? = null,
    val priority: String = "NORMAL", // LOW | NORMAL | HIGH
    val reminderEnabled: Boolean = false
)

data class UpdateTaskArgs(
    val taskId: String,
    val title: String? = null,
    val date: String? = null,
    val time: String? = null,
    val notes: String? = null,
    val priority: String? = null
)

data class CompleteTaskArgs(
    val taskId: String
)

data class DeleteTaskArgs(
    val taskId: String
)

data class GetTasksArgs(
    val date: String? = null,
    val includeCompleted: Boolean = false
)

// ==========================================
// GROUP 2: REMINDERS
// ==========================================
data class CreateReminderArgs(
    val title: String,
    val date: String, // ISO YYYY-MM-DD
    val time: String, // HH:mm
    val repeatType: String = "NONE", // NONE | DAILY | SELECTED_DAYS
    val selectedDays: String? = null,
    val notes: String? = null
)

data class UpdateReminderArgs(
    val reminderId: String,
    val title: String? = null,
    val date: String? = null,
    val time: String? = null,
    val notes: String? = null
)

data class DisableReminderArgs(
    val reminderId: String
)

// ==========================================
// GROUP 3: MEETINGS / SCHEDULE
// ==========================================
data class CreateMeetingArgs(
    val title: String,
    val date: String, // ISO YYYY-MM-DD
    val startTime: String, // HH:mm
    val endTime: String? = null,
    val location: String? = null,
    val notes: String? = null,
    val reminderMinutesBefore: Int? = 15
)

data class UpdateMeetingArgs(
    val meetingId: String,
    val title: String? = null,
    val date: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val location: String? = null,
    val notes: String? = null
)

data class CancelMeetingArgs(
    val meetingId: String
)

data class GetScheduleArgs(
    val date: String? = null
)

// ==========================================
// GROUP 4: HABITS
// ==========================================
data class CreateHabitArgs(
    val name: String,
    val selectedDays: String = "DAILY",
    val reminderTime: String? = null
)

data class CompleteHabitArgs(
    val habitId: String,
    val date: String? = null
)

data class GetHabitsArgs(
    val date: String? = null
)

// ==========================================
// GROUP 5: ROUTINES
// ==========================================
data class RoutineActivityInput(
    val title: String,
    val order: Int = 1
)

data class CreateRoutineArgs(
    val name: String,
    val selectedDays: String = "DAILY",
    val startTime: String? = null,
    val activities: List<RoutineActivityInput> = emptyList()
)

// ==========================================
// GROUP 6: HYDRATION
// ==========================================
data class LogWaterArgs(
    val amountMl: Int,
    val timestamp: Long? = null
)

data class GetWaterStatusArgs(
    val date: String? = null
)

// ==========================================
// GROUP 7: SLEEP
// ==========================================
data class LogSleepArgs(
    val sleepStart: String, // ISO YYYY-MM-DD HH:mm or timestamp
    val wakeTime: String,   // ISO YYYY-MM-DD HH:mm or timestamp
    val quality: String? = null, // "POOR", "FAIR", "GOOD", "EXCELLENT"
    val note: String? = null
)

data class GetSleepSummaryArgs(
    val date: String? = null
)

// ==========================================
// GROUP 8: WEIGHT
// ==========================================
data class LogWeightArgs(
    val weight: Double,
    val unit: String = "KG", // "KG" or "LB"
    val note: String? = null
)

data class GetWeightSummaryArgs(
    val date: String? = null
)

// ==========================================
// GROUP 9: WELLNESS CHECK-IN
// ==========================================
data class SubmitWellnessCheckInArgs(
    val moodScore: Int,    // 1..5
    val energyScore: Int,  // 1..5
    val stressScore: Int,  // 1..5
    val note: String? = null,
    val date: String? = null
)

// ==========================================
// GROUP 10: NUTRITION
// ==========================================
data class ParsedFoodInput(
    val foodName: String,
    val quantity: Double = 1.0,
    val servingUnit: String? = null
)

data class LogMealArgs(
    val mealType: String, // BREAKFAST | LUNCH | DINNER | SNACK | PRE_WORKOUT | POST_WORKOUT | OTHER
    val foods: List<ParsedFoodInput>,
    val dateTime: String? = null
)

data class CreateCustomFoodArgs(
    val name: String,
    val servingDescription: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double? = null
)

data class SearchFoodArgs(
    val query: String
)

data class GetNutritionSummaryArgs(
    val date: String? = null
)

// ==========================================
// GROUP 11: FITNESS
// ==========================================
data class StartWorkoutArgs(
    val templateId: String? = null,
    val templateName: String? = null
)

data class LogWorkoutSetArgs(
    val workoutSessionId: String,
    val exerciseSessionId: String,
    val weight: Double? = null,
    val weightUnit: String = "KG",
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Double? = null
)

data class FinishWorkoutArgs(
    val workoutSessionId: String
)

data class GetWorkoutStatusArgs(
    val date: String? = null
)

// ==========================================
// GROUP 12: PERSONAL CARE / SKINCARE
// ==========================================
data class CompletePersonalCareRoutineArgs(
    val routineId: String? = null,
    val routineType: String? = null, // MORNING | NIGHT | WEEKLY | CUSTOM
    val date: String? = null
)

data class GetPersonalCareStatusArgs(
    val date: String? = null
)

// ==========================================
// OVERVIEW TOOLS
// ==========================================
data class GetTodayOverviewArgs(
    val date: String? = null
)

data class GetNextItemArgs(
    val time: String? = null
)
