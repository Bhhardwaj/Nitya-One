package com.nityaone.app.domain.model

// ============================================================================================
// NUTRITION MODELS & BUNDLED CATALOG
// ============================================================================================

enum class MealType(val title: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACK("Snack"),
    DINNER("Dinner"),
    OTHER("Other")
}

data class CatalogFoodItem(
    val id: String,
    val name: String,
    val servingDescription: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val fiber: Float? = null
)

object BundledFoodCatalog {
    val items: List<CatalogFoodItem> = listOf(
        CatalogFoodItem("bf_roti", "Roti (Whole Wheat)", "1 roti (35g)", 85, 3.0f, 18.0f, 0.5f, 2.0f),
        CatalogFoodItem("bf_rice_white", "White Rice (Cooked)", "1 bowl / cup (150g)", 195, 4.0f, 44.0f, 0.4f, 0.6f),
        CatalogFoodItem("bf_rice_brown", "Brown Rice (Cooked)", "1 bowl / cup (150g)", 160, 3.5f, 35.0f, 1.2f, 2.8f),
        CatalogFoodItem("bf_dal", "Yellow Dal (Cooked)", "1 cup (200g)", 150, 9.0f, 22.0f, 3.0f, 5.0f),
        CatalogFoodItem("bf_rajma", "Rajma / Kidney Beans", "1 cup (200g)", 220, 14.0f, 38.0f, 2.0f, 9.0f),
        CatalogFoodItem("bf_chole", "Chole / Chickpea Curry", "1 cup (200g)", 240, 12.0f, 40.0f, 4.5f, 8.0f),
        CatalogFoodItem("bf_paneer", "Paneer (Cottage Cheese)", "100g", 265, 18.0f, 3.5f, 21.0f, 0.0f),
        CatalogFoodItem("bf_chicken_breast", "Chicken Breast (Cooked)", "100g", 165, 31.0f, 0.0f, 3.6f, 0.0f),
        CatalogFoodItem("bf_egg_whole", "Whole Egg (Boiled)", "1 large (50g)", 72, 6.3f, 0.4f, 4.8f, 0.0f),
        CatalogFoodItem("bf_egg_white", "Egg White (Boiled)", "1 large (33g)", 17, 3.6f, 0.2f, 0.1f, 0.0f),
        CatalogFoodItem("bf_milk", "Cow Milk", "1 glass (240ml)", 149, 7.8f, 11.7f, 7.9f, 0.0f),
        CatalogFoodItem("bf_curd", "Curd / Plain Dahi", "1 cup (200g)", 130, 7.0f, 9.0f, 6.0f, 0.0f),
        CatalogFoodItem("bf_oats", "Rolled Oats", "1/2 cup dry (40g)", 150, 5.0f, 27.0f, 2.5f, 4.0f),
        CatalogFoodItem("bf_banana", "Banana", "1 medium (118g)", 105, 1.3f, 27.0f, 0.3f, 3.1f),
        CatalogFoodItem("bf_apple", "Apple", "1 medium (180g)", 95, 0.5f, 25.0f, 0.3f, 4.4f),
        CatalogFoodItem("bf_bread", "Whole Wheat Bread", "2 slices (60g)", 140, 6.0f, 26.0f, 2.0f, 3.0f),
        CatalogFoodItem("bf_peanut_butter", "Peanut Butter", "2 tbsp (32g)", 190, 8.0f, 7.0f, 16.0f, 2.0f),
        CatalogFoodItem("bf_poha", "Poha (Cooked)", "1 bowl (150g)", 180, 3.5f, 35.0f, 3.5f, 2.0f),
        CatalogFoodItem("bf_upma", "Upma (Cooked)", "1 bowl (150g)", 190, 4.5f, 34.0f, 4.0f, 2.5f),
        CatalogFoodItem("bf_idli", "Idli (Steamed)", "2 pieces (100g)", 130, 4.0f, 28.0f, 0.5f, 1.5f),
        CatalogFoodItem("bf_dosa", "Plain Dosa", "1 medium (80g)", 165, 3.8f, 29.0f, 3.7f, 1.0f),
        CatalogFoodItem("bf_vegetables", "Mixed Stir-Fry Vegetables", "1 bowl (150g)", 80, 3.0f, 14.0f, 1.5f, 4.5f),
        CatalogFoodItem("bf_tea", "Chai / Milk Tea (1 tsp sugar)", "1 cup (150ml)", 65, 2.0f, 9.0f, 2.5f, 0.0f),
        CatalogFoodItem("bf_coffee", "Black Coffee / Green Tea", "1 cup (200ml)", 2, 0.2f, 0.0f, 0.0f, 0.0f)
    )

    fun findById(id: String): CatalogFoodItem? = items.find { it.id == id }
    fun search(query: String): List<CatalogFoodItem> {
        val q = query.trim().lowercase()
        return if (q.isEmpty()) items else items.filter { it.name.lowercase().contains(q) }
    }
}

data class NutritionStatus(
    val ownerUid: String,
    val dailyCalorieGoal: Int = 2000,
    val proteinGoalGrams: Int? = 120,
    val carbsGoalGrams: Int? = 220,
    val fatGoalGrams: Int? = 65,
    val consumedCalories: Int = 0,
    val consumedProtein: Float = 0f,
    val consumedCarbs: Float = 0f,
    val consumedFat: Float = 0f
) {
    val remainingCalories: Int get() = (dailyCalorieGoal - consumedCalories).coerceAtLeast(0)
    val remainingProtein: Int? get() = proteinGoalGrams?.let { (it - consumedProtein.toInt()).coerceAtLeast(0) }
    val remainingCarbs: Int? get() = carbsGoalGrams?.let { (it - consumedCarbs.toInt()).coerceAtLeast(0) }
    val remainingFat: Int? get() = fatGoalGrams?.let { (it - consumedFat.toInt()).coerceAtLeast(0) }
    val calorieProgress: Float get() = if (dailyCalorieGoal > 0) (consumedCalories / dailyCalorieGoal.toFloat()).coerceIn(0f, 1f) else 0f
}

data class MealEntryItem(
    val id: String,
    val ownerUid: String,
    val foodReferenceId: String? = null,
    val customFoodId: String? = null,
    val manualName: String,
    val mealType: MealType,
    val servings: Float,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val loggedAt: Long,
    val localDateEpochDay: Long
)

data class DayNutritionSummary(
    val dateEpochDay: Long,
    val dayLabel: String,
    val totalCalories: Int,
    val calorieGoal: Int,
    val totalProtein: Float
) {
    val progressFraction: Float get() = if (calorieGoal > 0) (totalCalories / calorieGoal.toFloat()).coerceIn(0f, 1f) else 0f
}

// ============================================================================================
// FITNESS MODELS & BUNDLED EXERCISES
// ============================================================================================

enum class TrackingType(val label: String) {
    WEIGHT_REPS("Weight & Reps"),
    REPS_ONLY("Reps Only"),
    DURATION("Duration"),
    DISTANCE("Distance")
}

data class CatalogExerciseItem(
    val id: String,
    val name: String,
    val category: String,
    val trackingType: TrackingType = TrackingType.WEIGHT_REPS
)

object BundledExerciseCatalog {
    val items: List<CatalogExerciseItem> = listOf(
        CatalogExerciseItem("ex_bench_press", "Bench Press (Barbell)", "Chest", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_push_up", "Push-up", "Chest", TrackingType.REPS_ONLY),
        CatalogExerciseItem("ex_incline_db_press", "Incline Dumbbell Press", "Chest", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_cable_fly", "Cable Chest Fly", "Chest", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_lat_pulldown", "Lat Pulldown", "Back", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_seated_row", "Seated Cable Row", "Back", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_barbell_row", "Bent-over Barbell Row", "Back", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_pull_up", "Pull-up", "Back", TrackingType.REPS_ONLY),
        CatalogExerciseItem("ex_shoulder_press", "Overhead Shoulder Press", "Shoulders", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_lateral_raise", "Dumbbell Lateral Raise", "Shoulders", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_bicep_curl", "Dumbbell Bicep Curl", "Arms", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_tricep_pushdown", "Tricep Pushdown", "Arms", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_squat", "Barbell Squat", "Legs", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_leg_press", "Leg Press", "Legs", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_rdl", "Romanian Deadlift", "Legs", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_lunges", "Walking Lunges", "Legs", TrackingType.WEIGHT_REPS),
        CatalogExerciseItem("ex_plank", "Core Plank", "Core", TrackingType.DURATION),
        CatalogExerciseItem("ex_crunch", "Abdominal Crunch", "Core", TrackingType.REPS_ONLY),
        CatalogExerciseItem("ex_walking", "Outdoor Walking", "Cardio", TrackingType.DISTANCE),
        CatalogExerciseItem("ex_running", "Running / Jogging", "Cardio", TrackingType.DISTANCE),
        CatalogExerciseItem("ex_cycling", "Stationary Cycling", "Cardio", TrackingType.DURATION),
        CatalogExerciseItem("ex_mobility", "Full Body Mobility Flow", "Mobility", TrackingType.DURATION)
    )

    val categories: List<String> = listOf("Chest", "Back", "Shoulders", "Arms", "Legs", "Core", "Cardio", "Mobility", "Bodyweight")

    fun findById(id: String): CatalogExerciseItem? = items.find { it.id == id }
    fun search(query: String): List<CatalogExerciseItem> {
        val q = query.trim().lowercase()
        return if (q.isEmpty()) items else items.filter { it.name.lowercase().contains(q) || it.category.lowercase().contains(q) }
    }
}

data class WorkoutTemplateItem(
    val id: String,
    val ownerUid: String,
    val name: String,
    val description: String? = null,
    val selectedDays: List<String> = emptyList(), // e.g. ["MON", "WED", "FRI"]
    val reminderTimeMinutes: Int? = null,
    val exercises: List<WorkoutTemplateExerciseItem> = emptyList()
)

data class WorkoutTemplateExerciseItem(
    val id: String,
    val templateId: String,
    val exerciseId: String,
    val exerciseName: String,
    val category: String,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: Int = 10,
    val targetDurationSeconds: Int? = null
)

data class WorkoutSessionItem(
    val id: String,
    val ownerUid: String,
    val templateId: String? = null,
    val name: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val status: String, // "IN_PROGRESS", "COMPLETED", "CANCELLED"
    val dateEpochDay: Long,
    val exercises: List<ExerciseSessionItem> = emptyList()
) {
    val isInProgress: Boolean get() = status == "IN_PROGRESS"
    val durationMinutes: Int get() = if (endedAt != null) {
        ((endedAt - startedAt) / 60000L).coerceAtLeast(0L).toInt()
    } else {
        ((System.currentTimeMillis() - startedAt) / 60000L).coerceAtLeast(0L).toInt()
    }
    val totalSets: Int get() = exercises.sumOf { it.sets.count { s -> s.completed } }
    val totalVolumeKg: Float get() = exercises.sumOf { it.sets.filter { s -> s.completed }.sumOf { s -> ((s.weightKg ?: 0f) * (s.reps ?: 0)).toDouble() } }.toFloat()
}

data class ExerciseSessionItem(
    val id: String,
    val workoutSessionId: String,
    val exerciseName: String,
    val exerciseReferenceId: String? = null,
    val category: String,
    val orderIndex: Int,
    val sets: List<WorkoutSetItem> = emptyList()
)

data class WorkoutSetItem(
    val id: String,
    val exerciseSessionId: String,
    val setNumber: Int,
    val weightKg: Float? = null,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Float? = null,
    val completed: Boolean = true
)

// ============================================================================================
// PERSONAL CARE & SKINCARE MODELS
// ============================================================================================

enum class RoutineType(val label: String) {
    MORNING("Morning"),
    NIGHT("Night"),
    WEEKLY("Weekly"),
    CUSTOM("Custom")
}

data class PersonalCareRoutineItem(
    val id: String,
    val ownerUid: String,
    val name: String,
    val routineType: RoutineType,
    val selectedDays: List<String> = emptyList(),
    val scheduledTimeMinutes: Int? = null,
    val reminderEnabled: Boolean = false,
    val steps: List<PersonalCareStepItem> = emptyList(),
    val isCompletedToday: Boolean = false
)

data class PersonalCareStepItem(
    val id: String,
    val routineId: String,
    val name: String,
    val orderIndex: Int,
    val productId: String? = null,
    val notes: String? = null,
    val enabled: Boolean = true
)

data class PersonalCareProductItem(
    val id: String,
    val ownerUid: String,
    val name: String,
    val brand: String? = null,
    val category: String,
    val openedDateEpochDay: Long? = null,
    val expiryDateEpochDay: Long? = null,
    val notes: String? = null
)
