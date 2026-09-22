package com.nityaone.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nityaone.app.data.local.entity.CustomExerciseEntity
import com.nityaone.app.data.local.entity.CustomFoodEntity
import com.nityaone.app.data.local.entity.ExerciseSessionEntity
import com.nityaone.app.data.local.entity.MealEntryEntity
import com.nityaone.app.data.local.entity.NutritionSettingsEntity
import com.nityaone.app.data.local.entity.PersonalCareCompletionEntity
import com.nityaone.app.data.local.entity.PersonalCareProductEntity
import com.nityaone.app.data.local.entity.PersonalCareRoutineEntity
import com.nityaone.app.data.local.entity.PersonalCareStepEntity
import com.nityaone.app.data.local.entity.WorkoutSessionEntity
import com.nityaone.app.data.local.entity.WorkoutSetEntity
import com.nityaone.app.data.local.entity.WorkoutTemplateEntity
import com.nityaone.app.data.local.entity.WorkoutTemplateExerciseEntity
import kotlinx.coroutines.flow.Flow

// ============================================================================================
// NUTRITION DAO
// ============================================================================================

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_settings WHERE ownerUid = :ownerUid LIMIT 1")
    fun getSettingsFlow(ownerUid: String): Flow<NutritionSettingsEntity?>

    @Query("SELECT * FROM nutrition_settings WHERE ownerUid = :ownerUid LIMIT 1")
    suspend fun getSettings(ownerUid: String): NutritionSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: NutritionSettingsEntity)

    // Custom Foods
    @Query("SELECT * FROM custom_foods WHERE ownerUid = :ownerUid ORDER BY name ASC")
    fun getCustomFoods(ownerUid: String): Flow<List<CustomFoodEntity>>

    @Query("SELECT * FROM custom_foods WHERE ownerUid = :ownerUid AND name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchCustomFoods(ownerUid: String, query: String): Flow<List<CustomFoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFood(food: CustomFoodEntity)

    @Query("DELETE FROM custom_foods WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteCustomFood(id: String, ownerUid: String)

    // Meal Entries
    @Query("SELECT * FROM meal_entries WHERE ownerUid = :ownerUid AND localDateEpochDay = :dateEpochDay ORDER BY loggedAt ASC")
    fun getMealsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE ownerUid = :ownerUid AND localDateEpochDay >= :startEpochDay AND localDateEpochDay <= :endEpochDay ORDER BY localDateEpochDay ASC, loggedAt ASC")
    fun getMealsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE ownerUid = :ownerUid ORDER BY loggedAt DESC LIMIT :limit")
    fun getRecentMeals(ownerUid: String, limit: Int = 10): Flow<List<MealEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntryEntity)

    @Update
    suspend fun updateMeal(meal: MealEntryEntity)

    @Query("DELETE FROM meal_entries WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteMealById(id: String, ownerUid: String)

    @Query("DELETE FROM meal_entries WHERE ownerUid = :ownerUid")
    suspend fun deleteAllMeals(ownerUid: String)
}

// ============================================================================================
// FITNESS DAO
// ============================================================================================

@Dao
interface FitnessDao {
    // Custom Exercises
    @Query("SELECT * FROM custom_exercises WHERE ownerUid = :ownerUid ORDER BY name ASC")
    fun getCustomExercises(ownerUid: String): Flow<List<CustomExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomExercise(exercise: CustomExerciseEntity)

    @Query("DELETE FROM custom_exercises WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteCustomExercise(id: String, ownerUid: String)

    // Templates
    @Query("SELECT * FROM workout_templates WHERE ownerUid = :ownerUid ORDER BY createdAt DESC")
    fun getTemplates(ownerUid: String): Flow<List<WorkoutTemplateEntity>>

    @Query("SELECT * FROM workout_templates WHERE id = :templateId AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getTemplateById(templateId: String, ownerUid: String): WorkoutTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: WorkoutTemplateEntity)

    @Query("DELETE FROM workout_templates WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteTemplate(id: String, ownerUid: String)

    @Query("SELECT * FROM workout_template_exercises WHERE templateId = :templateId ORDER BY orderIndex ASC")
    fun getTemplateExercises(templateId: String): Flow<List<WorkoutTemplateExerciseEntity>>

    @Query("SELECT * FROM workout_template_exercises WHERE templateId = :templateId ORDER BY orderIndex ASC")
    suspend fun getTemplateExercisesSync(templateId: String): List<WorkoutTemplateExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplateExercises(exercises: List<WorkoutTemplateExerciseEntity>)

    @Query("DELETE FROM workout_template_exercises WHERE templateId = :templateId")
    suspend fun deleteTemplateExercises(templateId: String)

    // Workout Sessions
    @Query("SELECT * FROM workout_sessions WHERE ownerUid = :ownerUid AND status = 'IN_PROGRESS' ORDER BY startedAt DESC LIMIT 1")
    fun getActiveSession(ownerUid: String): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE ownerUid = :ownerUid AND status = 'COMPLETED' ORDER BY startedAt DESC")
    fun getCompletedSessions(ownerUid: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE ownerUid = :ownerUid AND status = 'COMPLETED' AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY startedAt DESC")
    fun getCompletedSessionsForRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getSessionById(id: String, ownerUid: String): WorkoutSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteSession(id: String, ownerUid: String)

    // Exercise Sessions inside a workout
    @Query("SELECT * FROM exercise_sessions WHERE workoutSessionId = :workoutSessionId ORDER BY orderIndex ASC")
    fun getExerciseSessions(workoutSessionId: String): Flow<List<ExerciseSessionEntity>>

    @Query("SELECT * FROM exercise_sessions WHERE workoutSessionId = :workoutSessionId ORDER BY orderIndex ASC")
    suspend fun getExerciseSessionsSync(workoutSessionId: String): List<ExerciseSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseSession(exerciseSession: ExerciseSessionEntity)

    @Query("DELETE FROM exercise_sessions WHERE id = :id")
    suspend fun deleteExerciseSession(id: String)

    // Sets
    @Query("SELECT * FROM workout_sets WHERE exerciseSessionId = :exerciseSessionId ORDER BY setNumber ASC")
    fun getSetsForExerciseSession(exerciseSessionId: String): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE exerciseSessionId = :exerciseSessionId ORDER BY setNumber ASC")
    suspend fun getSetsForExerciseSessionSync(exerciseSessionId: String): List<WorkoutSetEntity>

    @Query("SELECT ws.* FROM workout_sets ws INNER JOIN exercise_sessions es ON ws.exerciseSessionId = es.id WHERE es.workoutSessionId = :workoutSessionId ORDER BY ws.setNumber ASC")
    fun getAllSetsForWorkout(workoutSessionId: String): Flow<List<WorkoutSetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSet(workoutSet: WorkoutSetEntity)

    @Update
    suspend fun updateWorkoutSet(workoutSet: WorkoutSetEntity)

    @Query("UPDATE workout_sets SET weightKg = :weightKg, reps = :reps, durationSeconds = :durationSeconds, completed = :completed WHERE id = :id")
    suspend fun updateSetFields(id: String, weightKg: Float?, reps: Int?, durationSeconds: Int?, completed: Boolean)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteWorkoutSet(id: String)
}

// ============================================================================================
// PERSONAL CARE DAO
// ============================================================================================

@Dao
interface PersonalCareDao {
    @Query("SELECT * FROM personal_care_routines WHERE ownerUid = :ownerUid ORDER BY createdAt ASC")
    fun getRoutines(ownerUid: String): Flow<List<PersonalCareRoutineEntity>>

    @Query("SELECT * FROM personal_care_routines WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getRoutineById(id: String, ownerUid: String): PersonalCareRoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: PersonalCareRoutineEntity)

    @Update
    suspend fun updateRoutine(routine: PersonalCareRoutineEntity)

    @Query("DELETE FROM personal_care_routines WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteRoutine(id: String, ownerUid: String)

    // Steps
    @Query("SELECT * FROM personal_care_steps WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun getStepsForRoutine(routineId: String): Flow<List<PersonalCareStepEntity>>

    @Query("SELECT * FROM personal_care_steps WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getStepsForRoutineSync(routineId: String): List<PersonalCareStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<PersonalCareStepEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: PersonalCareStepEntity)

    @Update
    suspend fun updateStep(step: PersonalCareStepEntity)

    @Query("DELETE FROM personal_care_steps WHERE id = :id")
    suspend fun deleteStep(id: String)

    @Query("DELETE FROM personal_care_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: String)

    // Products
    @Query("SELECT * FROM personal_care_products WHERE ownerUid = :ownerUid ORDER BY name ASC")
    fun getProducts(ownerUid: String): Flow<List<PersonalCareProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: PersonalCareProductEntity)

    @Query("DELETE FROM personal_care_products WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteProduct(id: String, ownerUid: String)

    // Completions
    @Query("SELECT * FROM personal_care_completions WHERE ownerUid = :ownerUid AND localDateEpochDay = :dateEpochDay")
    fun getCompletionsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<PersonalCareCompletionEntity>>

    @Query("SELECT * FROM personal_care_completions WHERE ownerUid = :ownerUid AND localDateEpochDay >= :startEpochDay AND localDateEpochDay <= :endEpochDay")
    fun getCompletionsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<PersonalCareCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: PersonalCareCompletionEntity)

    @Query("DELETE FROM personal_care_completions WHERE ownerUid = :ownerUid AND routineId = :routineId AND localDateEpochDay = :dateEpochDay")
    suspend fun deleteCompletion(ownerUid: String, routineId: String, dateEpochDay: Long)
}
