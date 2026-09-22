package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.CustomExerciseEntity
import com.nityaone.app.data.local.entity.CustomFoodEntity
import com.nityaone.app.data.repository.RoomLifestyleRepository
import com.nityaone.app.domain.model.BundledExerciseCatalog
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
import com.nityaone.app.domain.repository.LifestyleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class LifestyleViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: LifestyleRepository = RoomLifestyleRepository(
        nutritionDao = NityaDatabase.getInstance(application).nutritionDao(),
        fitnessDao = NityaDatabase.getInstance(application).fitnessDao(),
        personalCareDao = NityaDatabase.getInstance(application).personalCareDao()
    )
) : AndroidViewModel(application) {

    private val currentUid: String
        get() = try {
            val context = getApplication<Application>().applicationContext
            if (com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAuth.getInstance().currentUser?.uid ?: "offline_local_user"
            } else {
                "offline_local_user"
            }
        } catch (_: Exception) {
            "offline_local_user"
        }

    private val todayEpochDay: Long
        get() = LocalDate.now().toEpochDay()

    // Active selected date for Nutrition view
    private val _selectedDateEpochDay = MutableStateFlow(todayEpochDay)
    val selectedDateEpochDay: StateFlow<Long> = _selectedDateEpochDay.asStateFlow()

    // ----------------------------------------------------------------------------------------
    // NUTRITION FLOWS
    // ----------------------------------------------------------------------------------------

    val nutritionStatus: StateFlow<NutritionStatus> = _selectedDateEpochDay
        .flatMapLatest { date -> repository.getNutritionStatus(currentUid, date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NutritionStatus(ownerUid = currentUid)
        )

    val mealsForSelectedDate: StateFlow<List<MealEntryItem>> = _selectedDateEpochDay
        .flatMapLatest { date -> repository.getMealsForDate(currentUid, date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val sevenDayNutritionHistory: StateFlow<List<DayNutritionSummary>> =
        repository.get7DayNutritionHistory(currentUid, todayEpochDay)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val customFoods: StateFlow<List<CustomFoodEntity>> =
        repository.getCustomFoods(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _foodSearchQuery = MutableStateFlow("")
    val foodSearchQuery: StateFlow<String> = _foodSearchQuery.asStateFlow()

    val foodSearchResults: StateFlow<List<CatalogFoodItem>> = _foodSearchQuery
        .flatMapLatest { query -> repository.searchFoods(currentUid, query) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // ----------------------------------------------------------------------------------------
    // FITNESS FLOWS
    // ----------------------------------------------------------------------------------------

    val workoutTemplates: StateFlow<List<WorkoutTemplateItem>> =
        repository.getWorkoutTemplates(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val activeWorkoutSession: StateFlow<WorkoutSessionItem?> =
        repository.getActiveWorkoutSession(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val completedWorkouts: StateFlow<List<WorkoutSessionItem>> =
        repository.getCompletedWorkoutSessions(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val customExercises: StateFlow<List<CustomExerciseEntity>> =
        repository.getCustomExercises(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // ----------------------------------------------------------------------------------------
    // PERSONAL CARE FLOWS
    // ----------------------------------------------------------------------------------------

    val routines: StateFlow<List<PersonalCareRoutineItem>> =
        repository.getRoutines(currentUid, todayEpochDay)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val products: StateFlow<List<PersonalCareProductItem>> =
        repository.getProducts(currentUid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // ----------------------------------------------------------------------------------------
    // NUTRITION ACTIONS
    // ----------------------------------------------------------------------------------------

    fun selectDate(epochDay: Long) {
        _selectedDateEpochDay.value = epochDay
    }

    fun searchFood(query: String) {
        _foodSearchQuery.value = query
    }

    fun updateNutritionGoals(
        calorieGoal: Int,
        proteinGoal: Int?,
        carbsGoal: Int?,
        fatGoal: Int?
    ) {
        viewModelScope.launch {
            repository.updateNutritionGoals(
                ownerUid = currentUid,
                dailyCalorieGoal = calorieGoal,
                proteinGoalGrams = proteinGoal,
                carbsGoalGrams = carbsGoal,
                fatGoalGrams = fatGoal
            )
        }
    }

    fun logFoodItem(
        food: CatalogFoodItem,
        mealType: MealType,
        servings: Float = 1.0f,
        dateEpochDay: Long = _selectedDateEpochDay.value
    ) {
        viewModelScope.launch {
            repository.logMeal(
                ownerUid = currentUid,
                foodReferenceId = if (!food.id.startsWith("custom_")) food.id else null,
                customFoodId = if (food.id.startsWith("custom_")) food.id.removePrefix("custom_") else null,
                manualName = food.name,
                mealType = mealType,
                servings = servings,
                calories = food.calories,
                protein = food.protein,
                carbs = food.carbs,
                fat = food.fat,
                dateEpochDay = dateEpochDay
            )
        }
    }

    fun logCustomMeal(
        name: String,
        mealType: MealType,
        calories: Int,
        protein: Float = 0f,
        carbs: Float = 0f,
        fat: Float = 0f,
        servings: Float = 1.0f,
        dateEpochDay: Long = _selectedDateEpochDay.value
    ) {
        viewModelScope.launch {
            repository.logMeal(
                ownerUid = currentUid,
                foodReferenceId = null,
                customFoodId = null,
                manualName = name,
                mealType = mealType,
                servings = servings,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                dateEpochDay = dateEpochDay
            )
        }
    }

    fun createCustomFood(
        name: String,
        servingDescription: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        fiber: Float?
    ) {
        viewModelScope.launch {
            repository.createCustomFood(
                ownerUid = currentUid,
                name = name,
                servingDescription = servingDescription,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                fiber = fiber
            )
        }
    }

    fun deleteCustomFood(id: String) {
        viewModelScope.launch {
            repository.deleteCustomFood(id, currentUid)
        }
    }

    fun deleteMealEntry(id: String) {
        viewModelScope.launch {
            repository.deleteMeal(id, currentUid)
        }
    }

    // ----------------------------------------------------------------------------------------
    // FITNESS ACTIONS
    // ----------------------------------------------------------------------------------------

    fun startWorkout(name: String, templateId: String? = null) {
        viewModelScope.launch {
            repository.startWorkout(
                ownerUid = currentUid,
                name = name,
                templateId = templateId,
                dateEpochDay = todayEpochDay
            )
        }
    }

    fun createWorkoutTemplate(
        name: String,
        description: String?,
        selectedDays: List<String>,
        reminderMinutes: Int?,
        exercises: List<CatalogExerciseItem>
    ) {
        viewModelScope.launch {
            repository.createWorkoutTemplate(
                ownerUid = currentUid,
                name = name,
                description = description,
                selectedDays = selectedDays,
                reminderMinutes = reminderMinutes,
                exercises = exercises
            )
        }
    }

    fun deleteWorkoutTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteWorkoutTemplate(id, currentUid)
        }
    }

    fun addExerciseToActiveWorkout(exerciseName: String, exerciseRefId: String? = null, category: String = "General") {
        val active = activeWorkoutSession.value ?: return
        viewModelScope.launch {
            repository.addExerciseToSession(
                workoutSessionId = active.id,
                exerciseName = exerciseName,
                exerciseReferenceId = exerciseRefId,
                category = category
            )
        }
    }

    fun removeExerciseFromActiveWorkout(exerciseSessionId: String) {
        viewModelScope.launch {
            repository.removeExerciseFromSession(exerciseSessionId)
        }
    }

    fun addSetToActiveExercise(exerciseSessionId: String, weightKg: Float? = null, reps: Int? = null) {
        viewModelScope.launch {
            repository.addSetToExercise(
                exerciseSessionId = exerciseSessionId,
                weightKg = weightKg,
                reps = reps
            )
        }
    }

    fun updateSet(setId: String, weightKg: Float?, reps: Int?, durationSeconds: Int?, completed: Boolean) {
        viewModelScope.launch {
            repository.updateSet(
                setId = setId,
                weightKg = weightKg,
                reps = reps,
                durationSeconds = durationSeconds,
                completed = completed
            )
        }
    }

    fun removeSet(setId: String) {
        viewModelScope.launch {
            repository.removeSet(setId)
        }
    }

    fun finishActiveWorkout() {
        val active = activeWorkoutSession.value ?: return
        viewModelScope.launch {
            repository.finishWorkoutSession(active.id, currentUid)
        }
    }

    fun cancelActiveWorkout() {
        val active = activeWorkoutSession.value ?: return
        viewModelScope.launch {
            repository.cancelWorkoutSession(active.id, currentUid)
        }
    }

    fun deleteWorkoutHistory(sessionId: String) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(sessionId, currentUid)
        }
    }

    fun createCustomExercise(name: String, category: String, trackingType: TrackingType) {
        viewModelScope.launch {
            repository.createCustomExercise(
                ownerUid = currentUid,
                name = name,
                category = category,
                trackingType = trackingType
            )
        }
    }

    // ----------------------------------------------------------------------------------------
    // PERSONAL CARE ACTIONS
    // ----------------------------------------------------------------------------------------

    fun createRoutine(
        name: String,
        routineType: RoutineType,
        selectedDays: List<String>,
        scheduledTimeMinutes: Int?,
        reminderEnabled: Boolean,
        steps: List<String>
    ) {
        viewModelScope.launch {
            repository.createRoutine(
                ownerUid = currentUid,
                name = name,
                routineType = routineType,
                selectedDays = selectedDays,
                scheduledTimeMinutes = scheduledTimeMinutes,
                reminderEnabled = reminderEnabled,
                steps = steps
            )
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            repository.deleteRoutine(id, currentUid)
        }
    }

    fun toggleRoutineCompletion(routineId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleRoutineCompletion(
                ownerUid = currentUid,
                routineId = routineId,
                dateEpochDay = todayEpochDay,
                completed = completed
            )
        }
    }

    fun addProduct(
        name: String,
        brand: String?,
        category: String,
        openedDateEpochDay: Long? = null,
        expiryDateEpochDay: Long? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            repository.addProduct(
                ownerUid = currentUid,
                name = name,
                brand = brand,
                category = category,
                openedDateEpochDay = openedDateEpochDay,
                expiryDateEpochDay = expiryDateEpochDay,
                notes = notes
            )
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id, currentUid)
        }
    }
}
