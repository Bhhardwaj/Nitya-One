package com.nityaone.app.domain.repository

import com.nityaone.app.data.local.entity.CustomExerciseEntity
import com.nityaone.app.data.local.entity.CustomFoodEntity
import com.nityaone.app.domain.model.CatalogExerciseItem
import com.nityaone.app.domain.model.CatalogFoodItem
import com.nityaone.app.domain.model.DayNutritionSummary
import com.nityaone.app.domain.model.MealEntryItem
import com.nityaone.app.domain.model.MealType
import com.nityaone.app.domain.model.NutritionStatus
import com.nityaone.app.domain.model.PersonalCareProductItem
import com.nityaone.app.domain.model.PersonalCareRoutineItem
import com.nityaone.app.domain.model.RoutineType
import com.nityaone.app.domain.model.TrackingType
import com.nityaone.app.domain.model.WorkoutSessionItem
import com.nityaone.app.domain.model.WorkoutTemplateItem
import kotlinx.coroutines.flow.Flow

interface LifestyleRepository {

    // ----------------------------------------------------------------------------------------
    // NUTRITION
    // ----------------------------------------------------------------------------------------
    fun getNutritionStatus(ownerUid: String, dateEpochDay: Long): Flow<NutritionStatus>
    fun getMealsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<MealEntryItem>>
    fun get7DayNutritionHistory(ownerUid: String, todayEpochDay: Long): Flow<List<DayNutritionSummary>>
    fun getCustomFoods(ownerUid: String): Flow<List<CustomFoodEntity>>
    fun searchFoods(ownerUid: String, query: String): Flow<List<CatalogFoodItem>>
    fun getRecentMeals(ownerUid: String, limit: Int = 10): Flow<List<MealEntryItem>>
    suspend fun updateNutritionGoals(
        ownerUid: String,
        dailyCalorieGoal: Int,
        proteinGoalGrams: Int?,
        carbsGoalGrams: Int?,
        fatGoalGrams: Int?
    )
    suspend fun logMeal(
        ownerUid: String,
        foodReferenceId: String? = null,
        customFoodId: String? = null,
        manualName: String,
        mealType: MealType,
        servings: Float,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        dateEpochDay: Long
    )
    suspend fun createCustomFood(
        ownerUid: String,
        name: String,
        servingDescription: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        fiber: Float? = null
    ): CustomFoodEntity
    suspend fun deleteCustomFood(id: String, ownerUid: String)
    suspend fun deleteMeal(id: String, ownerUid: String)

    // ----------------------------------------------------------------------------------------
    // FITNESS
    // ----------------------------------------------------------------------------------------
    fun getWorkoutTemplates(ownerUid: String): Flow<List<WorkoutTemplateItem>>
    suspend fun createWorkoutTemplate(
        ownerUid: String,
        name: String,
        description: String? = null,
        selectedDays: List<String> = emptyList(),
        reminderMinutes: Int? = null,
        exercises: List<CatalogExerciseItem> = emptyList()
    ): String
    suspend fun deleteWorkoutTemplate(id: String, ownerUid: String)

    fun getActiveWorkoutSession(ownerUid: String): Flow<WorkoutSessionItem?>
    fun getCompletedWorkoutSessions(ownerUid: String): Flow<List<WorkoutSessionItem>>
    fun getCompletedWorkoutSessionsForRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutSessionItem>>

    suspend fun startWorkout(ownerUid: String, name: String, templateId: String? = null, dateEpochDay: Long): String
    suspend fun addExerciseToSession(
        workoutSessionId: String,
        exerciseName: String,
        exerciseReferenceId: String? = null,
        category: String = "General"
    )
    suspend fun removeExerciseFromSession(exerciseSessionId: String)
    suspend fun addSetToExercise(
        exerciseSessionId: String,
        weightKg: Float? = null,
        reps: Int? = null,
        durationSeconds: Int? = null,
        distanceMeters: Float? = null
    )
    suspend fun updateSet(
        setId: String,
        weightKg: Float?,
        reps: Int?,
        durationSeconds: Int?,
        completed: Boolean
    )
    suspend fun removeSet(setId: String)
    suspend fun finishWorkoutSession(sessionId: String, ownerUid: String)
    suspend fun cancelWorkoutSession(sessionId: String, ownerUid: String)
    suspend fun deleteWorkoutSession(sessionId: String, ownerUid: String)

    fun getCustomExercises(ownerUid: String): Flow<List<CustomExerciseEntity>>
    suspend fun createCustomExercise(
        ownerUid: String,
        name: String,
        category: String,
        trackingType: TrackingType = TrackingType.WEIGHT_REPS
    )

    // ----------------------------------------------------------------------------------------
    // PERSONAL CARE / SKINCARE
    // ----------------------------------------------------------------------------------------
    fun getRoutines(ownerUid: String, dateEpochDay: Long): Flow<List<PersonalCareRoutineItem>>
    suspend fun createRoutine(
        ownerUid: String,
        name: String,
        routineType: RoutineType,
        selectedDays: List<String>,
        scheduledTimeMinutes: Int?,
        reminderEnabled: Boolean,
        steps: List<String>
    ): String
    suspend fun deleteRoutine(id: String, ownerUid: String)
    suspend fun toggleRoutineCompletion(
        ownerUid: String,
        routineId: String,
        dateEpochDay: Long,
        completed: Boolean
    )

    fun getProducts(ownerUid: String): Flow<List<PersonalCareProductItem>>
    suspend fun addProduct(
        ownerUid: String,
        name: String,
        brand: String? = null,
        category: String,
        openedDateEpochDay: Long? = null,
        expiryDateEpochDay: Long? = null,
        notes: String? = null
    )
    suspend fun deleteProduct(id: String, ownerUid: String)
}
