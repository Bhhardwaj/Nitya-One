package com.nityaone.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ============================================================================================
// NUTRITION MODULE ENTITIES
// ============================================================================================

/**
 * NutritionSettingsEntity
 * Stores user-configured daily calorie and macronutrient targets.
 * Nutrition is managed locally without medical prescriptions or external APIs.
 */
@Entity(
    tableName = "nutrition_settings"
)
data class NutritionSettingsEntity(
    @PrimaryKey val ownerUid: String,
    val dailyCalorieGoal: Int = 2000,
    val proteinGoalGrams: Int? = 120,
    val carbsGoalGrams: Int? = 220,
    val fatGoalGrams: Int? = 65,
    val preferredUnitSystem: String = "METRIC",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * CustomFoodEntity
 * User-created custom food items with per-serving nutrition values.
 * Isolated strictly to the creator's ownerUid.
 */
@Entity(
    tableName = "custom_foods",
    indices = [
        Index(value = ["ownerUid", "name"]),
        Index(value = ["ownerUid", "createdAt"])
    ]
)
data class CustomFoodEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val servingDescription: String, // e.g. "1 bowl (150g)", "1 medium cup"
    val calories: Int,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val fiber: Float? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * MealEntryEntity
 * Individual logged meal item associated with a specific date and meal category.
 */
@Entity(
    tableName = "meal_entries",
    indices = [
        Index(value = ["ownerUid", "localDateEpochDay"]),
        Index(value = ["ownerUid", "mealType"]),
        Index(value = ["ownerUid", "loggedAt"])
    ]
)
data class MealEntryEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val foodReferenceId: String? = null, // Bundled catalog food ID if applicable
    val customFoodId: String? = null,    // CustomFood ID if applicable
    val manualName: String,              // Display name for the meal item
    val mealType: String,                // "BREAKFAST", "LUNCH", "SNACK", "DINNER", "OTHER"
    val servings: Float = 1.0f,
    val calories: Int,                   // Total calories for the entry (scaled by servings)
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val loggedAt: Long = System.currentTimeMillis(),
    val localDateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)

// ============================================================================================
// FITNESS MODULE ENTITIES
// ============================================================================================

/**
 * CustomExerciseEntity
 * User-created custom exercise definitions.
 */
@Entity(
    tableName = "custom_exercises",
    indices = [
        Index(value = ["ownerUid", "name"]),
        Index(value = ["ownerUid", "category"])
    ]
)
data class CustomExerciseEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val category: String, // "Chest", "Back", "Shoulders", "Arms", "Legs", "Core", "Cardio", "Mobility", "Bodyweight"
    val trackingType: String = "WEIGHT_REPS", // "WEIGHT_REPS", "REPS_ONLY", "DURATION", "DISTANCE"
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * WorkoutTemplateEntity
 * User-defined workout routines/splits (e.g. Push Day, Pull Day, Morning Mobility).
 */
@Entity(
    tableName = "workout_templates",
    indices = [
        Index(value = ["ownerUid", "name"])
    ]
)
data class WorkoutTemplateEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val description: String? = null,
    val selectedDays: String? = null, // Comma-separated: "MON,WED,FRI"
    val reminderTimeMinutes: Int? = null, // e.g. 19:00 = 1140 minutes
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * WorkoutTemplateExerciseEntity
 * Exercises grouped inside a WorkoutTemplate with order and target rep/set scheme.
 */
@Entity(
    tableName = "workout_template_exercises",
    indices = [
        Index(value = ["templateId", "orderIndex"])
    ]
)
data class WorkoutTemplateExerciseEntity(
    @PrimaryKey val id: String,
    val templateId: String,
    val exerciseId: String, // Reference to bundled or custom exercise
    val exerciseName: String,
    val category: String,
    val orderIndex: Int,
    val targetSets: Int? = 3,
    val targetReps: Int? = 10,
    val targetDurationSeconds: Int? = null
)

/**
 * WorkoutSessionEntity
 * Represents a workout execution. Status can be IN_PROGRESS, COMPLETED, or CANCELLED.
 * Survives app backgrounding and process termination in local Room storage.
 */
@Entity(
    tableName = "workout_sessions",
    indices = [
        Index(value = ["ownerUid", "status"]),
        Index(value = ["ownerUid", "dateEpochDay"]),
        Index(value = ["ownerUid", "startedAt"])
    ]
)
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val templateId: String? = null,
    val name: String,
    val startedAt: Long = System.currentTimeMillis(),
    val endedAt: Long? = null,
    val status: String = "IN_PROGRESS", // "IN_PROGRESS", "COMPLETED", "CANCELLED"
    val dateEpochDay: Long
)

/**
 * ExerciseSessionEntity
 * An exercise performed during a specific workout session.
 */
@Entity(
    tableName = "exercise_sessions",
    indices = [
        Index(value = ["workoutSessionId", "orderIndex"])
    ]
)
data class ExerciseSessionEntity(
    @PrimaryKey val id: String,
    val workoutSessionId: String,
    val exerciseName: String,
    val exerciseReferenceId: String? = null,
    val category: String = "General",
    val orderIndex: Int = 0
)

/**
 * WorkoutSetEntity
 * An individual set recorded under an ExerciseSession.
 */
@Entity(
    tableName = "workout_sets",
    indices = [
        Index(value = ["exerciseSessionId", "setNumber"])
    ]
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val exerciseSessionId: String,
    val setNumber: Int,
    val weightKg: Float? = null,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Float? = null,
    val completed: Boolean = true
)

// ============================================================================================
// PERSONAL CARE / SKINCARE MODULE ENTITIES
// ============================================================================================

/**
 * PersonalCareRoutineEntity
 * Routine definition for skincare and personal hygiene (Morning, Night, Weekly, Custom).
 */
@Entity(
    tableName = "personal_care_routines",
    indices = [
        Index(value = ["ownerUid", "routineType"])
    ]
)
data class PersonalCareRoutineEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val routineType: String = "MORNING", // "MORNING", "NIGHT", "WEEKLY", "CUSTOM"
    val selectedDays: String = "MON,TUE,WED,THU,FRI,SAT,SUN",
    val scheduledTimeMinutes: Int? = null, // e.g. 08:00 = 480
    val reminderEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * PersonalCareStepEntity
 * An ordered step inside a PersonalCareRoutine (e.g. Cleanser, Moisturizer, Sunscreen).
 */
@Entity(
    tableName = "personal_care_steps",
    indices = [
        Index(value = ["routineId", "orderIndex"])
    ]
)
data class PersonalCareStepEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val name: String,
    val orderIndex: Int,
    val productId: String? = null,
    val notes: String? = null,
    val enabled: Boolean = true
)

/**
 * PersonalCareProductEntity
 * Local record of user-owned personal care products (cosmetics, topicals, grooming supplies).
 */
@Entity(
    tableName = "personal_care_products",
    indices = [
        Index(value = ["ownerUid", "name"])
    ]
)
data class PersonalCareProductEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val name: String,
    val brand: String? = null,
    val category: String = "Cleanser", // "Cleanser", "Moisturizer", "Serum", "Sunscreen", "Haircare", "Other"
    val openedDateEpochDay: Long? = null,
    val expiryDateEpochDay: Long? = null,
    val notes: String? = null
)

/**
 * PersonalCareCompletionEntity
 * Tracks daily routine completions (e.g. morning routine completed on 2026-09-21).
 */
@Entity(
    tableName = "personal_care_completions",
    indices = [
        Index(value = ["ownerUid", "routineId", "localDateEpochDay"], unique = true),
        Index(value = ["ownerUid", "localDateEpochDay"])
    ]
)
data class PersonalCareCompletionEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val routineId: String,
    val localDateEpochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)
