package com.nityaone.app.data.repository

import com.nityaone.app.data.local.dao.FitnessDao
import com.nityaone.app.data.local.dao.NutritionDao
import com.nityaone.app.data.local.dao.PersonalCareDao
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
import com.nityaone.app.domain.model.BundledExerciseCatalog
import com.nityaone.app.domain.model.BundledFoodCatalog
import com.nityaone.app.domain.model.CatalogExerciseItem
import com.nityaone.app.domain.model.CatalogFoodItem
import com.nityaone.app.domain.model.DayNutritionSummary
import com.nityaone.app.domain.model.ExerciseSessionItem
import com.nityaone.app.domain.model.MealEntryItem
import com.nityaone.app.domain.model.MealType
import com.nityaone.app.domain.model.NutritionStatus
import com.nityaone.app.domain.model.PersonalCareProductItem
import com.nityaone.app.domain.model.PersonalCareRoutineItem
import com.nityaone.app.domain.model.PersonalCareStepItem
import com.nityaone.app.domain.model.RoutineType
import com.nityaone.app.domain.model.TrackingType
import com.nityaone.app.domain.model.WorkoutSessionItem
import com.nityaone.app.domain.model.WorkoutSetItem
import com.nityaone.app.domain.model.WorkoutTemplateExerciseItem
import com.nityaone.app.domain.model.WorkoutTemplateItem
import com.nityaone.app.domain.repository.LifestyleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class RoomLifestyleRepository(
    private val nutritionDao: NutritionDao,
    private val fitnessDao: FitnessDao,
    private val personalCareDao: PersonalCareDao
) : LifestyleRepository {

    // ========================================================================================
    // NUTRITION
    // ========================================================================================

    override fun getNutritionStatus(ownerUid: String, dateEpochDay: Long): Flow<NutritionStatus> {
        return combine(
            nutritionDao.getSettingsFlow(ownerUid),
            nutritionDao.getMealsForDate(ownerUid, dateEpochDay)
        ) { settings, meals ->
            val totalCal = meals.sumOf { it.calories }
            val totalProtein = meals.map { it.protein }.sum()
            val totalCarbs = meals.map { it.carbs }.sum()
            val totalFat = meals.map { it.fat }.sum()

            NutritionStatus(
                ownerUid = ownerUid,
                dailyCalorieGoal = settings?.dailyCalorieGoal ?: 2000,
                proteinGoalGrams = settings?.proteinGoalGrams ?: 120,
                carbsGoalGrams = settings?.carbsGoalGrams ?: 220,
                fatGoalGrams = settings?.fatGoalGrams ?: 65,
                consumedCalories = totalCal,
                consumedProtein = totalProtein,
                consumedCarbs = totalCarbs,
                consumedFat = totalFat
            )
        }
    }

    override fun getMealsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<MealEntryItem>> {
        return nutritionDao.getMealsForDate(ownerUid, dateEpochDay).map { list ->
            list.map { mapMealEntityToItem(it) }
        }
    }

    override fun get7DayNutritionHistory(ownerUid: String, todayEpochDay: Long): Flow<List<DayNutritionSummary>> {
        val startEpochDay = todayEpochDay - 6
        return combine(
            nutritionDao.getSettingsFlow(ownerUid),
            nutritionDao.getMealsForDateRange(ownerUid, startEpochDay, todayEpochDay)
        ) { settings, meals ->
            val goalCal = settings?.dailyCalorieGoal ?: 2000
            val sdf = SimpleDateFormat("EEE", Locale.getDefault())

            (startEpochDay..todayEpochDay).map { day ->
                val dayMeals = meals.filter { it.localDateEpochDay == day }
                val totalCal = dayMeals.sumOf { it.calories }
                val totalProtein = dayMeals.map { it.protein }.sum()
                val date = Date(day * 86400000L)
                val label = sdf.format(date)

                DayNutritionSummary(
                    dateEpochDay = day,
                    dayLabel = label,
                    totalCalories = totalCal,
                    calorieGoal = goalCal,
                    totalProtein = totalProtein
                )
            }
        }
    }

    override fun getCustomFoods(ownerUid: String): Flow<List<CustomFoodEntity>> {
        return nutritionDao.getCustomFoods(ownerUid)
    }

    override fun searchFoods(ownerUid: String, query: String): Flow<List<CatalogFoodItem>> {
        val bundledMatches = BundledFoodCatalog.search(query)
        return nutritionDao.searchCustomFoods(ownerUid, query).map { customList ->
            val customCatalogItems = customList.map { custom ->
                CatalogFoodItem(
                    id = "custom_${custom.id}",
                    name = custom.name,
                    servingDescription = custom.servingDescription,
                    calories = custom.calories,
                    protein = custom.protein,
                    carbs = custom.carbs,
                    fat = custom.fat,
                    fiber = custom.fiber
                )
            }
            // Custom foods are prioritized at the top of local search
            customCatalogItems + bundledMatches
        }
    }

    override fun getRecentMeals(ownerUid: String, limit: Int): Flow<List<MealEntryItem>> {
        return nutritionDao.getRecentMeals(ownerUid, limit).map { list ->
            list.map { mapMealEntityToItem(it) }
        }
    }

    override suspend fun updateNutritionGoals(
        ownerUid: String,
        dailyCalorieGoal: Int,
        proteinGoalGrams: Int?,
        carbsGoalGrams: Int?,
        fatGoalGrams: Int?
    ) {
        val existing = nutritionDao.getSettings(ownerUid)
        val entity = NutritionSettingsEntity(
            ownerUid = ownerUid,
            dailyCalorieGoal = dailyCalorieGoal.coerceAtLeast(500),
            proteinGoalGrams = proteinGoalGrams?.coerceAtLeast(0),
            carbsGoalGrams = carbsGoalGrams?.coerceAtLeast(0),
            fatGoalGrams = fatGoalGrams?.coerceAtLeast(0),
            preferredUnitSystem = existing?.preferredUnitSystem ?: "METRIC",
            updatedAt = System.currentTimeMillis()
        )
        nutritionDao.insertOrUpdateSettings(entity)
    }

    override suspend fun logMeal(
        ownerUid: String,
        foodReferenceId: String?,
        customFoodId: String?,
        manualName: String,
        mealType: MealType,
        servings: Float,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        dateEpochDay: Long
    ) {
        val entity = MealEntryEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            foodReferenceId = foodReferenceId,
            customFoodId = customFoodId,
            manualName = manualName.trim(),
            mealType = mealType.name,
            servings = servings.coerceAtLeast(0.1f),
            calories = (calories * servings).toInt().coerceAtLeast(0),
            protein = (protein * servings).coerceAtLeast(0f),
            carbs = (carbs * servings).coerceAtLeast(0f),
            fat = (fat * servings).coerceAtLeast(0f),
            loggedAt = System.currentTimeMillis(),
            localDateEpochDay = dateEpochDay
        )
        nutritionDao.insertMeal(entity)
    }

    override suspend fun createCustomFood(
        ownerUid: String,
        name: String,
        servingDescription: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        fiber: Float?
    ): CustomFoodEntity {
        val food = CustomFoodEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            name = name.trim(),
            servingDescription = servingDescription.trim().ifEmpty { "1 serving" },
            calories = calories.coerceAtLeast(0),
            protein = protein.coerceAtLeast(0f),
            carbs = carbs.coerceAtLeast(0f),
            fat = fat.coerceAtLeast(0f),
            fiber = fiber?.coerceAtLeast(0f),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        nutritionDao.insertCustomFood(food)
        return food
    }

    override suspend fun deleteCustomFood(id: String, ownerUid: String) {
        nutritionDao.deleteCustomFood(id, ownerUid)
    }

    override suspend fun deleteMeal(id: String, ownerUid: String) {
        nutritionDao.deleteMealById(id, ownerUid)
    }

    // ========================================================================================
    // FITNESS
    // ========================================================================================

    override fun getWorkoutTemplates(ownerUid: String): Flow<List<WorkoutTemplateItem>> {
        return fitnessDao.getTemplates(ownerUid).flatMapLatest { templates ->
            if (templates.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(templates.map { template ->
                    fitnessDao.getTemplateExercises(template.id).map { exercises ->
                        WorkoutTemplateItem(
                            id = template.id,
                            ownerUid = template.ownerUid,
                            name = template.name,
                            description = template.description,
                            selectedDays = template.selectedDays?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
                            reminderTimeMinutes = template.reminderTimeMinutes,
                            exercises = exercises.map { ex ->
                                WorkoutTemplateExerciseItem(
                                    id = ex.id,
                                    templateId = ex.templateId,
                                    exerciseId = ex.exerciseId,
                                    exerciseName = ex.exerciseName,
                                    category = ex.category,
                                    orderIndex = ex.orderIndex,
                                    targetSets = ex.targetSets ?: 3,
                                    targetReps = ex.targetReps ?: 10,
                                    targetDurationSeconds = ex.targetDurationSeconds
                                )
                            }
                        )
                    }
                }) { it.toList() }
            }
        }
    }

    override suspend fun createWorkoutTemplate(
        ownerUid: String,
        name: String,
        description: String?,
        selectedDays: List<String>,
        reminderMinutes: Int?,
        exercises: List<CatalogExerciseItem>
    ): String {
        val templateId = UUID.randomUUID().toString()
        val template = WorkoutTemplateEntity(
            id = templateId,
            ownerUid = ownerUid,
            name = name.trim(),
            description = description?.trim(),
            selectedDays = selectedDays.joinToString(","),
            reminderTimeMinutes = reminderMinutes,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        fitnessDao.insertTemplate(template)

        val exerciseEntities = exercises.mapIndexed { index, ex ->
            WorkoutTemplateExerciseEntity(
                id = UUID.randomUUID().toString(),
                templateId = templateId,
                exerciseId = ex.id,
                exerciseName = ex.name,
                category = ex.category,
                orderIndex = index,
                targetSets = 3,
                targetReps = 10,
                targetDurationSeconds = null
            )
        }
        if (exerciseEntities.isNotEmpty()) {
            fitnessDao.insertTemplateExercises(exerciseEntities)
        }
        return templateId
    }

    override suspend fun deleteWorkoutTemplate(id: String, ownerUid: String) {
        fitnessDao.deleteTemplateExercises(id)
        fitnessDao.deleteTemplate(id, ownerUid)
    }

    override fun getActiveWorkoutSession(ownerUid: String): Flow<WorkoutSessionItem?> {
        return fitnessDao.getActiveSession(ownerUid).flatMapLatest { sessionEntity ->
            if (sessionEntity == null) {
                flowOf(null)
            } else {
                fitnessDao.getExerciseSessions(sessionEntity.id).flatMapLatest { exercises ->
                    if (exercises.isEmpty()) {
                        flowOf(mapWorkoutSessionToItem(sessionEntity, emptyList()))
                    } else {
                        combine(exercises.map { exercise ->
                            fitnessDao.getSetsForExerciseSession(exercise.id).map { sets ->
                                ExerciseSessionItem(
                                    id = exercise.id,
                                    workoutSessionId = exercise.workoutSessionId,
                                    exerciseName = exercise.exerciseName,
                                    exerciseReferenceId = exercise.exerciseReferenceId,
                                    category = exercise.category,
                                    orderIndex = exercise.orderIndex,
                                    sets = sets.map { set ->
                                        WorkoutSetItem(
                                            id = set.id,
                                            exerciseSessionId = set.exerciseSessionId,
                                            setNumber = set.setNumber,
                                            weightKg = set.weightKg,
                                            reps = set.reps,
                                            durationSeconds = set.durationSeconds,
                                            distanceMeters = set.distanceMeters,
                                            completed = set.completed
                                        )
                                    }
                                )
                            }
                        }) { exerciseItems ->
                            mapWorkoutSessionToItem(sessionEntity, exerciseItems.toList())
                        }
                    }
                }
            }
        }
    }

    override fun getCompletedWorkoutSessions(ownerUid: String): Flow<List<WorkoutSessionItem>> {
        return fitnessDao.getCompletedSessions(ownerUid).flatMapLatest { sessions ->
            if (sessions.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(sessions.map { session ->
                    fitnessDao.getExerciseSessions(session.id).flatMapLatest { exercises ->
                        if (exercises.isEmpty()) {
                            flowOf(mapWorkoutSessionToItem(session, emptyList()))
                        } else {
                            combine(exercises.map { exercise ->
                                fitnessDao.getSetsForExerciseSession(exercise.id).map { sets ->
                                    ExerciseSessionItem(
                                        id = exercise.id,
                                        workoutSessionId = exercise.workoutSessionId,
                                        exerciseName = exercise.exerciseName,
                                        exerciseReferenceId = exercise.exerciseReferenceId,
                                        category = exercise.category,
                                        orderIndex = exercise.orderIndex,
                                        sets = sets.map { set ->
                                            WorkoutSetItem(
                                                id = set.id,
                                                exerciseSessionId = set.exerciseSessionId,
                                                setNumber = set.setNumber,
                                                weightKg = set.weightKg,
                                                reps = set.reps,
                                                durationSeconds = set.durationSeconds,
                                                distanceMeters = set.distanceMeters,
                                                completed = set.completed
                                            )
                                        }
                                    )
                                }
                            }) { exerciseItems ->
                                mapWorkoutSessionToItem(session, exerciseItems.toList())
                            }
                        }
                    }
                }) { it.toList() }
            }
        }
    }

    override fun getCompletedWorkoutSessionsForRange(
        ownerUid: String,
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<WorkoutSessionItem>> {
        return fitnessDao.getCompletedSessionsForRange(ownerUid, startEpochDay, endEpochDay).map { sessions ->
            sessions.map { session ->
                mapWorkoutSessionToItem(session, emptyList())
            }
        }
    }

    override suspend fun startWorkout(
        ownerUid: String,
        name: String,
        templateId: String?,
        dateEpochDay: Long
    ): String {
        val sessionId = UUID.randomUUID().toString()
        val session = WorkoutSessionEntity(
            id = sessionId,
            ownerUid = ownerUid,
            templateId = templateId,
            name = name.ifBlank { "Workout" },
            startedAt = System.currentTimeMillis(),
            endedAt = null,
            status = "IN_PROGRESS",
            dateEpochDay = dateEpochDay
        )
        fitnessDao.insertSession(session)

        // If started from template, pre-populate template exercises with initial set
        if (templateId != null) {
            val templateExercises = fitnessDao.getTemplateExercisesSync(templateId)
            templateExercises.forEachIndexed { index, ex ->
                val exSessionId = UUID.randomUUID().toString()
                fitnessDao.insertExerciseSession(
                    ExerciseSessionEntity(
                        id = exSessionId,
                        workoutSessionId = sessionId,
                        exerciseName = ex.exerciseName,
                        exerciseReferenceId = ex.exerciseId,
                        category = ex.category,
                        orderIndex = index
                    )
                )
                val targetSets = ex.targetSets ?: 3
                for (s in 1..targetSets) {
                    fitnessDao.insertWorkoutSet(
                        WorkoutSetEntity(
                            id = UUID.randomUUID().toString(),
                            exerciseSessionId = exSessionId,
                            setNumber = s,
                            weightKg = null,
                            reps = ex.targetReps ?: 10,
                            durationSeconds = ex.targetDurationSeconds,
                            distanceMeters = null,
                            completed = false
                        )
                    )
                }
            }
        }
        return sessionId
    }

    override suspend fun addExerciseToSession(
        workoutSessionId: String,
        exerciseName: String,
        exerciseReferenceId: String?,
        category: String
    ) {
        val existing = fitnessDao.getExerciseSessionsSync(workoutSessionId)
        val exSessionId = UUID.randomUUID().toString()
        fitnessDao.insertExerciseSession(
            ExerciseSessionEntity(
                id = exSessionId,
                workoutSessionId = workoutSessionId,
                exerciseName = exerciseName.trim(),
                exerciseReferenceId = exerciseReferenceId,
                category = category,
                orderIndex = existing.size
            )
        )
        // Add 1 default empty set to start
        fitnessDao.insertWorkoutSet(
            WorkoutSetEntity(
                id = UUID.randomUUID().toString(),
                exerciseSessionId = exSessionId,
                setNumber = 1,
                weightKg = null,
                reps = 10,
                durationSeconds = null,
                distanceMeters = null,
                completed = false
            )
        )
    }

    override suspend fun removeExerciseFromSession(exerciseSessionId: String) {
        fitnessDao.deleteExerciseSession(exerciseSessionId)
    }

    override suspend fun addSetToExercise(
        exerciseSessionId: String,
        weightKg: Float?,
        reps: Int?,
        durationSeconds: Int?,
        distanceMeters: Float?
    ) {
        val existingSets = fitnessDao.getSetsForExerciseSessionSync(exerciseSessionId)
        val nextSetNumber = existingSets.size + 1
        val lastSet = existingSets.lastOrNull()

        fitnessDao.insertWorkoutSet(
            WorkoutSetEntity(
                id = UUID.randomUUID().toString(),
                exerciseSessionId = exerciseSessionId,
                setNumber = nextSetNumber,
                weightKg = weightKg ?: lastSet?.weightKg,
                reps = reps ?: lastSet?.reps ?: 10,
                durationSeconds = durationSeconds ?: lastSet?.durationSeconds,
                distanceMeters = distanceMeters ?: lastSet?.distanceMeters,
                completed = false
            )
        )
    }

    override suspend fun updateSet(
        setId: String,
        weightKg: Float?,
        reps: Int?,
        durationSeconds: Int?,
        completed: Boolean
    ) {
        fitnessDao.updateSetFields(
            id = setId,
            weightKg = weightKg,
            reps = reps,
            durationSeconds = durationSeconds,
            completed = completed
        )
    }

    override suspend fun removeSet(setId: String) {
        fitnessDao.deleteWorkoutSet(setId)
    }

    override suspend fun finishWorkoutSession(sessionId: String, ownerUid: String) {
        val session = fitnessDao.getSessionById(sessionId, ownerUid)
        if (session != null) {
            fitnessDao.updateSession(
                session.copy(
                    status = "COMPLETED",
                    endedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun cancelWorkoutSession(sessionId: String, ownerUid: String) {
        val session = fitnessDao.getSessionById(sessionId, ownerUid)
        if (session != null) {
            fitnessDao.updateSession(
                session.copy(
                    status = "CANCELLED",
                    endedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun deleteWorkoutSession(sessionId: String, ownerUid: String) {
        fitnessDao.deleteSession(sessionId, ownerUid)
    }

    override fun getCustomExercises(ownerUid: String): Flow<List<CustomExerciseEntity>> {
        return fitnessDao.getCustomExercises(ownerUid)
    }

    override suspend fun createCustomExercise(
        ownerUid: String,
        name: String,
        category: String,
        trackingType: TrackingType
    ) {
        val entity = CustomExerciseEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            name = name.trim(),
            category = category,
            trackingType = trackingType.name,
            createdAt = System.currentTimeMillis()
        )
        fitnessDao.insertCustomExercise(entity)
    }

    // ========================================================================================
    // PERSONAL CARE
    // ========================================================================================

    override fun getRoutines(ownerUid: String, dateEpochDay: Long): Flow<List<PersonalCareRoutineItem>> {
        return combine(
            personalCareDao.getRoutines(ownerUid),
            personalCareDao.getCompletionsForDate(ownerUid, dateEpochDay)
        ) { routines, completions ->
            val completedRoutineIds = completions.map { it.routineId }.toSet()

            routines.map { routine ->
                val type = try {
                    RoutineType.valueOf(routine.routineType)
                } catch (_: Exception) {
                    RoutineType.MORNING
                }

                PersonalCareRoutineItem(
                    id = routine.id,
                    ownerUid = routine.ownerUid,
                    name = routine.name,
                    routineType = type,
                    selectedDays = routine.selectedDays.split(",").filter { it.isNotBlank() },
                    scheduledTimeMinutes = routine.scheduledTimeMinutes,
                    reminderEnabled = routine.reminderEnabled,
                    steps = emptyList(), // Loaded on demand / or inside detail
                    isCompletedToday = completedRoutineIds.contains(routine.id)
                )
            }
        }
    }

    override suspend fun createRoutine(
        ownerUid: String,
        name: String,
        routineType: RoutineType,
        selectedDays: List<String>,
        scheduledTimeMinutes: Int?,
        reminderEnabled: Boolean,
        steps: List<String>
    ): String {
        val routineId = UUID.randomUUID().toString()
        val routine = PersonalCareRoutineEntity(
            id = routineId,
            ownerUid = ownerUid,
            name = name.trim(),
            routineType = routineType.name,
            selectedDays = selectedDays.joinToString(","),
            scheduledTimeMinutes = scheduledTimeMinutes,
            reminderEnabled = reminderEnabled,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        personalCareDao.insertRoutine(routine)

        val stepEntities = steps.mapIndexed { index, stepName ->
            PersonalCareStepEntity(
                id = UUID.randomUUID().toString(),
                routineId = routineId,
                name = stepName.trim(),
                orderIndex = index,
                productId = null,
                notes = null,
                enabled = true
            )
        }
        if (stepEntities.isNotEmpty()) {
            personalCareDao.insertSteps(stepEntities)
        }
        return routineId
    }

    override suspend fun deleteRoutine(id: String, ownerUid: String) {
        personalCareDao.deleteStepsForRoutine(id)
        personalCareDao.deleteRoutine(id, ownerUid)
    }

    override suspend fun toggleRoutineCompletion(
        ownerUid: String,
        routineId: String,
        dateEpochDay: Long,
        completed: Boolean
    ) {
        if (completed) {
            val completion = PersonalCareCompletionEntity(
                id = UUID.randomUUID().toString(),
                ownerUid = ownerUid,
                routineId = routineId,
                localDateEpochDay = dateEpochDay,
                completedAt = System.currentTimeMillis()
            )
            personalCareDao.insertCompletion(completion)
        } else {
            personalCareDao.deleteCompletion(ownerUid, routineId, dateEpochDay)
        }
    }

    override fun getProducts(ownerUid: String): Flow<List<PersonalCareProductItem>> {
        return personalCareDao.getProducts(ownerUid).map { list ->
            list.map {
                PersonalCareProductItem(
                    id = it.id,
                    ownerUid = it.ownerUid,
                    name = it.name,
                    brand = it.brand,
                    category = it.category,
                    openedDateEpochDay = it.openedDateEpochDay,
                    expiryDateEpochDay = it.expiryDateEpochDay,
                    notes = it.notes
                )
            }
        }
    }

    override suspend fun addProduct(
        ownerUid: String,
        name: String,
        brand: String?,
        category: String,
        openedDateEpochDay: Long?,
        expiryDateEpochDay: Long?,
        notes: String?
    ) {
        val product = PersonalCareProductEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            name = name.trim(),
            brand = brand?.trim(),
            category = category,
            openedDateEpochDay = openedDateEpochDay,
            expiryDateEpochDay = expiryDateEpochDay,
            notes = notes?.trim()
        )
        personalCareDao.insertProduct(product)
    }

    override suspend fun deleteProduct(id: String, ownerUid: String) {
        personalCareDao.deleteProduct(id, ownerUid)
    }

    // ----------------------------------------------------------------------------------------
    // PRIVATE MAPPERS
    // ----------------------------------------------------------------------------------------

    private fun mapMealEntityToItem(entity: MealEntryEntity): MealEntryItem {
        val type = try {
            MealType.valueOf(entity.mealType)
        } catch (_: Exception) {
            MealType.OTHER
        }
        return MealEntryItem(
            id = entity.id,
            ownerUid = entity.ownerUid,
            foodReferenceId = entity.foodReferenceId,
            customFoodId = entity.customFoodId,
            manualName = entity.manualName,
            mealType = type,
            servings = entity.servings,
            calories = entity.calories,
            protein = entity.protein,
            carbs = entity.carbs,
            fat = entity.fat,
            loggedAt = entity.loggedAt,
            localDateEpochDay = entity.localDateEpochDay
        )
    }

    private fun mapWorkoutSessionToItem(
        session: WorkoutSessionEntity,
        exercises: List<ExerciseSessionItem>
    ): WorkoutSessionItem {
        return WorkoutSessionItem(
            id = session.id,
            ownerUid = session.ownerUid,
            templateId = session.templateId,
            name = session.name,
            startedAt = session.startedAt,
            endedAt = session.endedAt,
            status = session.status,
            dateEpochDay = session.dateEpochDay,
            exercises = exercises
        )
    }
}
