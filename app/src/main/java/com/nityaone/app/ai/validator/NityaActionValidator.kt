package com.nityaone.app.ai.validator

import com.nityaone.app.ai.model.ActionErrorCode
import com.nityaone.app.ai.model.AiActionResult
import com.nityaone.app.ai.schema.CreateHabitArgs
import com.nityaone.app.ai.schema.CreateMeetingArgs
import com.nityaone.app.ai.schema.CreateReminderArgs
import com.nityaone.app.ai.schema.CreateTaskArgs
import com.nityaone.app.ai.schema.LogMealArgs
import com.nityaone.app.ai.schema.LogSleepArgs
import com.nityaone.app.ai.schema.LogWaterArgs
import com.nityaone.app.ai.schema.LogWeightArgs
import com.nityaone.app.ai.schema.LogWorkoutSetArgs
import com.nityaone.app.ai.schema.SubmitWellnessCheckInArgs
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

data class ValidationResult(val isValid: Boolean, val errorMessage: String? = null)

/**
 * Enforces strict validation for all AI-invoked write operations in Nitya One.
 * Rejects unauthenticated requests, malformed date/times, negative values,
 * out-of-range metrics, and cross-user data tampering.
 */
object NityaActionValidator {

    fun validateCreateMeeting(map: Map<String, Any?>, currentUid: String): ValidationResult {
        return try {
            validateAuthentication(currentUid)
            val title = map["title"]?.toString() ?: ""
            val date = map["date"]?.toString() ?: ""
            val startTime = map["startTime"]?.toString() ?: ""
            val endTime = map["endTime"]?.toString()
            validateCreateMeeting(CreateMeetingArgs(title = title, date = date, startTime = startTime, endTime = endTime))
            ValidationResult(isValid = true)
        } catch (e: Exception) {
            ValidationResult(isValid = false, errorMessage = e.message)
        }
    }

    fun validateLogWater(map: Map<String, Any?>, currentUid: String): ValidationResult {
        return try {
            validateAuthentication(currentUid)
            val amount = (map["amountMl"] as? Number)?.toInt() ?: 0
            validateLogWater(LogWaterArgs(amountMl = amount))
            ValidationResult(isValid = true)
        } catch (e: Exception) {
            ValidationResult(isValid = false, errorMessage = e.message)
        }
    }

    fun validateCreateTask(map: Map<String, Any?>, currentUid: String): ValidationResult {
        return try {
            validateAuthentication(currentUid)
            val title = map["title"]?.toString() ?: ""
            val date = map["date"]?.toString() ?: LocalDate.now().toString()
            val time = map["time"]?.toString()
            validateCreateTask(CreateTaskArgs(title = title, date = date, time = time))
            ValidationResult(isValid = true)
        } catch (e: Exception) {
            ValidationResult(isValid = false, errorMessage = e.message)
        }
    }

    fun validateAuthentication(currentUid: String?): String {
        require(!currentUid.isNullOrBlank()) {
            "User is not authenticated. Please sign in to execute actions."
        }
        return currentUid
    }

    fun validateOwnership(entityOwnerUid: String?, currentUid: String): Boolean {
        return entityOwnerUid != null && entityOwnerUid == currentUid
    }

    fun validateDate(dateStr: String): LocalDate {
        return try {
            LocalDate.parse(dateStr.trim())
        } catch (e: DateTimeParseException) {
            throw IllegalArgumentException("Invalid date format '$dateStr'. Expected YYYY-MM-DD.")
        }
    }

    fun validateTime(timeStr: String): LocalTime {
        return try {
            LocalTime.parse(timeStr.trim())
        } catch (e: DateTimeParseException) {
            throw IllegalArgumentException("Invalid time format '$timeStr'. Expected HH:mm.")
        }
    }

    fun validateCreateTask(args: CreateTaskArgs) {
        if (args.title.isBlank()) {
            throw IllegalArgumentException("Task title cannot be empty.")
        }
        validateDate(args.date)
        args.time?.takeIf { it.isNotBlank() }?.let { validateTime(it) }
        val validPriorities = setOf("LOW", "NORMAL", "HIGH")
        if (args.priority.uppercase() !in validPriorities) {
            throw IllegalArgumentException("Invalid priority '${args.priority}'. Expected LOW, NORMAL, or HIGH.")
        }
    }

    fun validateCreateReminder(args: CreateReminderArgs) {
        if (args.title.isBlank()) {
            throw IllegalArgumentException("Reminder message cannot be empty.")
        }
        validateDate(args.date)
        validateTime(args.time)
        val validRepeats = setOf("NONE", "DAILY", "SELECTED_DAYS")
        if (args.repeatType.uppercase() !in validRepeats) {
            throw IllegalArgumentException("Invalid repeat type '${args.repeatType}'.")
        }
    }

    fun validateCreateMeeting(args: CreateMeetingArgs) {
        if (args.title.isBlank()) {
            throw IllegalArgumentException("Meeting title cannot be empty.")
        }
        validateDate(args.date)
        try {
            validateTime(args.startTime)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid startTime '${args.startTime}': ${e.message}")
        }
        args.endTime?.takeIf { it.isNotBlank() }?.let {
            try {
                validateTime(it)
            } catch (e: Exception) {
                throw IllegalArgumentException("Invalid endTime '$it': ${e.message}")
            }
        }
    }

    fun validateCreateHabit(args: CreateHabitArgs) {
        if (args.name.isBlank()) {
            throw IllegalArgumentException("Habit name cannot be empty.")
        }
        args.reminderTime?.takeIf { it.isNotBlank() }?.let { validateTime(it) }
    }

    fun validateLogWater(args: LogWaterArgs) {
        if (args.amountMl <= 0) {
            throw IllegalArgumentException("Water amount must be greater than 0 ml. Provided: ${args.amountMl} ml.")
        }
        if (args.amountMl > 5000) {
            throw IllegalArgumentException("Water amount of ${args.amountMl} ml exceeds single-log safety limit (5000 ml).")
        }
    }

    fun validateLogSleep(args: LogSleepArgs) {
        if (args.sleepStart.isBlank() || args.wakeTime.isBlank()) {
            throw IllegalArgumentException("Sleep start and wake time are both required.")
        }
    }

    fun validateLogWeight(args: LogWeightArgs) {
        if (args.weight <= 0.0) {
            throw IllegalArgumentException("Weight must be greater than 0. Provided: ${args.weight}.")
        }
        val unitUpper = args.unit.uppercase()
        if (unitUpper != "KG" && unitUpper != "LB") {
            throw IllegalArgumentException("Invalid weight unit '${args.unit}'. Expected 'KG' or 'LB'.")
        }
        if (unitUpper == "KG" && (args.weight < 15.0 || args.weight > 400.0)) {
            throw IllegalArgumentException("Weight ${args.weight} kg is outside the plausible range (15 - 400 kg).")
        }
        if (unitUpper == "LB" && (args.weight < 33.0 || args.weight > 880.0)) {
            throw IllegalArgumentException("Weight ${args.weight} lb is outside the plausible range (33 - 880 lb).")
        }
    }

    fun validateWellnessCheckIn(args: SubmitWellnessCheckInArgs) {
        if (args.moodScore !in 1..5) {
            throw IllegalArgumentException("Mood score must be between 1 and 5. Provided: ${args.moodScore}.")
        }
        if (args.energyScore !in 1..5) {
            throw IllegalArgumentException("Energy score must be between 1 and 5. Provided: ${args.energyScore}.")
        }
        if (args.stressScore !in 1..5) {
            throw IllegalArgumentException("Stress score must be between 1 and 5. Provided: ${args.stressScore}.")
        }
    }

    fun validateLogMeal(args: LogMealArgs) {
        val validMealTypes = setOf("BREAKFAST", "LUNCH", "DINNER", "SNACK", "PRE_WORKOUT", "POST_WORKOUT", "OTHER")
        if (args.mealType.uppercase() !in validMealTypes) {
            throw IllegalArgumentException("Invalid meal type '${args.mealType}'.")
        }
        if (args.foods.isEmpty()) {
            throw IllegalArgumentException("Meal must contain at least one food item.")
        }
        for (food in args.foods) {
            if (food.foodName.isBlank()) {
                throw IllegalArgumentException("Food name cannot be empty.")
            }
            if (food.quantity <= 0.0) {
                throw IllegalArgumentException("Quantity for food '${food.foodName}' must be positive. Provided: ${food.quantity}.")
            }
        }
    }

    fun validateLogWorkoutSet(args: LogWorkoutSetArgs) {
        if (args.workoutSessionId.isBlank()) {
            throw IllegalArgumentException("Active workout session ID is required.")
        }
        if (args.exerciseSessionId.isBlank()) {
            throw IllegalArgumentException("Exercise session ID is required.")
        }
        val hasReps = args.reps != null && args.reps > 0
        val hasDuration = args.durationSeconds != null && args.durationSeconds > 0
        val hasDistance = args.distanceMeters != null && args.distanceMeters > 0.0
        if (!hasReps && !hasDuration && !hasDistance) {
            throw IllegalArgumentException("Set must specify at least one positive metric: reps, duration, or distance.")
        }
    }

    fun failureResult(actionName: String, error: Throwable, code: ActionErrorCode = ActionErrorCode.INVALID_ARGUMENTS): AiActionResult {
        return AiActionResult(
            success = false,
            actionName = actionName,
            summary = error.message ?: "Validation failed.",
            errorCode = code
        )
    }
}
