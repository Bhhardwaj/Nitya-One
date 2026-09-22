package com.nityaone.app

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.repository.RoomLifestyleRepository
import com.nityaone.app.domain.model.BundledExerciseCatalog
import com.nityaone.app.domain.model.BundledFoodCatalog
import com.nityaone.app.domain.model.CatalogExerciseItem
import com.nityaone.app.domain.model.MealType
import com.nityaone.app.domain.model.RoutineType
import com.nityaone.app.viewmodel.LifestyleViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase5LifestyleEngineTest {

    private lateinit var db: NityaDatabase
    private lateinit var repository: RoomLifestyleRepository

    private val userAlpha = "user_alpha_777"
    private val userBeta = "user_beta_888"
    private val testEpochDay = 20500L

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NityaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomLifestyleRepository(
            nutritionDao = db.nutritionDao(),
            fitnessDao = db.fitnessDao(),
            personalCareDao = db.personalCareDao()
        )
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testNutritionTrackingAndIsolation() = runBlocking {
        // User Alpha logs 2 rotis (70 kcal each) and 1 dal bowl (150 kcal)
        repository.logMeal(
            ownerUid = userAlpha,
            foodReferenceId = "food_roti",
            customFoodId = null,
            manualName = "Whole Wheat Roti",
            mealType = MealType.LUNCH,
            servings = 2.0f,
            calories = 70,
            protein = 3.0f,
            carbs = 15.0f,
            fat = 0.5f,
            dateEpochDay = testEpochDay
        )

        repository.logMeal(
            ownerUid = userAlpha,
            foodReferenceId = "food_dal",
            customFoodId = null,
            manualName = "Dal Tadka",
            mealType = MealType.LUNCH,
            servings = 1.0f,
            calories = 150,
            protein = 9.0f,
            carbs = 20.0f,
            fat = 4.0f,
            dateEpochDay = testEpochDay
        )

        val alphaStatus = repository.getNutritionStatus(userAlpha, testEpochDay).first()
        assertEquals(290, alphaStatus.consumedCalories) // (70 * 2) + 150
        assertEquals(15.0f, alphaStatus.consumedProtein, 0.01f) // (3 * 2) + 9
        assertEquals(50.0f, alphaStatus.consumedCarbs, 0.01f) // (15 * 2) + 20
        assertEquals(5.0f, alphaStatus.consumedFat, 0.01f) // (0.5 * 2) + 4

        // Check user isolation: User Beta should have 0 meals and 0 consumed calories
        val betaStatus = repository.getNutritionStatus(userBeta, testEpochDay).first()
        assertEquals(0, betaStatus.consumedCalories)
        val betaMeals = repository.getMealsForDate(userBeta, testEpochDay).first()
        assertTrue(betaMeals.isEmpty())

        // Custom Food Creation
        val customFoodId = repository.createCustomFood(
            ownerUid = userAlpha,
            name = "Protein Shake Alpha",
            servingDescription = "1 scoop (30g)",
            calories = 120,
            protein = 24.0f,
            carbs = 3.0f,
            fat = 1.5f,
            fiber = 1.0f
        )
        assertNotNull(customFoodId)

        val customFoods = repository.getCustomFoods(userAlpha).first()
        assertEquals(1, customFoods.size)
        assertEquals("Protein Shake Alpha", customFoods.first().name)

        // Custom nutrition targets update
        repository.updateNutritionGoals(userAlpha, 2200, 140, 240, 70)
        val updatedStatus = repository.getNutritionStatus(userAlpha, testEpochDay).first()
        assertEquals(2200, updatedStatus.dailyCalorieGoal)
        assertEquals(140, updatedStatus.proteinGoalGrams)
    }

    @Test
    fun testFitnessWorkoutSessionFlow() = runBlocking {
        // 1. Create a workout template
        val templateId = repository.createWorkoutTemplate(
            ownerUid = userAlpha,
            name = "Push Hypertrophy",
            description = "Chest, Shoulders & Triceps",
            selectedDays = listOf("MONDAY", "THURSDAY"),
            reminderMinutes = null,
            exercises = listOf(
                BundledExerciseCatalog.items.first { it.id == "ex_bench_press" }
            )
        )
        assertNotNull(templateId)

        val templates = repository.getWorkoutTemplates(userAlpha).first()
        assertEquals(1, templates.size)
        assertEquals("Push Hypertrophy", templates.first().name)

        // 2. Start active workout session
        val sessionId = repository.startWorkout(
            ownerUid = userAlpha,
            name = "Push Day",
            templateId = null,
            dateEpochDay = testEpochDay
        )
        assertNotNull(sessionId)

        var active = repository.getActiveWorkoutSession(userAlpha).first()
        assertNotNull(active)
        assertEquals("Push Day", active?.name)

        // 3. Add exercise and sets
        repository.addExerciseToSession(
            workoutSessionId = sessionId,
            exerciseName = "Barbell Bench Press",
            exerciseReferenceId = "ex_bench_press",
            category = "Chest"
        )

        var activeSession = repository.getActiveWorkoutSession(userAlpha).first()!!
        val exerciseId = activeSession.exercises.first().id
        val set1Id = activeSession.exercises.first().sets.first().id

        repository.addSetToExercise(exerciseId, weightKg = 85f, reps = 8)

        activeSession = repository.getActiveWorkoutSession(userAlpha).first()!!
        val set2Id = activeSession.exercises.first().sets.last().id

        // Mark sets as completed
        repository.updateSet(set1Id, weightKg = 80f, reps = 10, durationSeconds = null, completed = true)
        repository.updateSet(set2Id, weightKg = 85f, reps = 8, durationSeconds = null, completed = true)

        // 4. Finish active workout
        repository.finishWorkoutSession(sessionId, userAlpha)

        // Verify no active session remains
        active = repository.getActiveWorkoutSession(userAlpha).first()
        assertNull(active)

        // Verify completed sessions
        val completed = repository.getCompletedWorkoutSessions(userAlpha).first()
        assertEquals(1, completed.size)
        assertEquals(2, completed.first().totalSets)
        assertEquals((80f * 10) + (85f * 8), completed.first().totalVolumeKg, 0.01f) // 800 + 680 = 1480 kg
    }

    @Test
    fun testPersonalCareRoutinesAndProducts() = runBlocking {
        // 1. Create a Morning Skincare Routine
        val routineId = repository.createRoutine(
            ownerUid = userAlpha,
            name = "Morning Radiance",
            routineType = RoutineType.MORNING,
            selectedDays = listOf("MONDAY", "TUESDAY", "WEDNESDAY"),
            scheduledTimeMinutes = 480,
            reminderEnabled = true,
            steps = listOf("Gentle Cleanser", "Niacinamide Serum", "Moisturizer", "SPF 50 Sunscreen")
        )
        assertNotNull(routineId)

        var routines = repository.getRoutines(userAlpha, testEpochDay).first()
        assertEquals(1, routines.size)
        assertFalse(routines.first().isCompletedToday)

        // 2. Complete routine for today
        repository.toggleRoutineCompletion(userAlpha, routineId, testEpochDay, true)
        routines = repository.getRoutines(userAlpha, testEpochDay).first()
        assertTrue(routines.first().isCompletedToday)

        // 3. Register Product to Shelf
        repository.addProduct(
            ownerUid = userAlpha,
            name = "Mineral UV Fluid SPF 50",
            brand = "La Roche-Posay",
            category = "Sunscreen",
            openedDateEpochDay = testEpochDay,
            expiryDateEpochDay = testEpochDay + 365,
            notes = "Daily facial sunscreen"
        )

        val products = repository.getProducts(userAlpha).first()
        assertEquals(1, products.size)
        assertEquals("Mineral UV Fluid SPF 50", products.first().name)
        val productId = products.first().id

        // 4. Delete product
        repository.deleteProduct(productId, userAlpha)
        val remainingProducts = repository.getProducts(userAlpha).first()
        assertTrue(remainingProducts.isEmpty())
    }

    @Test
    fun testLifestyleViewModelInstantiation() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val vm = LifestyleViewModel(application)
        assertNotNull(vm)
    }
}
