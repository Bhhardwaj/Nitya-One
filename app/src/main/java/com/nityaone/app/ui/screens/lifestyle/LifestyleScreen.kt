package com.nityaone.app.ui.screens.lifestyle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.domain.model.BundledExerciseCatalog
import com.nityaone.app.domain.model.CatalogExerciseItem
import com.nityaone.app.domain.model.CatalogFoodItem
import com.nityaone.app.domain.model.MealEntryItem
import com.nityaone.app.domain.model.MealType
import com.nityaone.app.domain.model.NutritionStatus
import com.nityaone.app.domain.model.PersonalCareProductItem
import com.nityaone.app.domain.model.PersonalCareRoutineItem
import com.nityaone.app.domain.model.RoutineType
import com.nityaone.app.domain.model.TrackingType
import com.nityaone.app.domain.model.WorkoutSessionItem
import com.nityaone.app.domain.model.WorkoutTemplateItem
import com.nityaone.app.ui.theme.ColorFitness
import com.nityaone.app.ui.theme.ColorNutrition
import com.nityaone.app.ui.theme.ColorSkincare
import com.nityaone.app.ui.theme.NityaCyanAccent
import com.nityaone.app.ui.theme.NityaIndigoPrimary
import com.nityaone.app.ui.theme.NityaVioletSecondary
import com.nityaone.app.viewmodel.LifestyleViewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

enum class LifestyleTab(val title: String) {
    NUTRITION("Nutrition"),
    FITNESS("Fitness"),
    CARE("Personal Care")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifestyleScreen(
    viewModel: LifestyleViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(LifestyleTab.NUTRITION) }

    // Nutrition state
    val nutritionStatus by viewModel.nutritionStatus.collectAsState()
    val todayMeals by viewModel.mealsForSelectedDate.collectAsState()
    val sevenDayHistory by viewModel.sevenDayNutritionHistory.collectAsState()
    val foodSearchResults by viewModel.foodSearchResults.collectAsState()
    val foodSearchQuery by viewModel.foodSearchQuery.collectAsState()
    val selectedEpochDay by viewModel.selectedDateEpochDay.collectAsState()

    // Fitness state
    val workoutTemplates by viewModel.workoutTemplates.collectAsState()
    val activeSession by viewModel.activeWorkoutSession.collectAsState()
    val completedWorkouts by viewModel.completedWorkouts.collectAsState()

    // Personal Care state
    val routines by viewModel.routines.collectAsState()
    val products by viewModel.products.collectAsState()

    // Dialog flags
    var showLogMealDialog by remember { mutableStateOf(false) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showNutritionGoalsDialog by remember { mutableStateOf(false) }
    var showCreateTemplateDialog by remember { mutableStateOf(false) }
    var showCreateRoutineDialog by remember { mutableStateOf(false) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showActiveWorkoutSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("screen_lifestyle_hub"),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Lifestyle Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_lifestyle_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                LifestyleTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                text = tab.title,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_lifestyle_${tab.name.lowercase()}")
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                LifestyleTab.NUTRITION -> {
                    NutritionSection(
                        nutritionStatus = nutritionStatus,
                        todayMeals = todayMeals,
                        sevenDayHistory = sevenDayHistory,
                        selectedEpochDay = selectedEpochDay,
                        onSelectDate = { viewModel.selectDate(it) },
                        onOpenLogMeal = { showLogMealDialog = true },
                        onOpenCustomFood = { showCustomFoodDialog = true },
                        onOpenGoals = { showNutritionGoalsDialog = true },
                        onDeleteMeal = { viewModel.deleteMealEntry(it) }
                    )
                }

                LifestyleTab.FITNESS -> {
                    FitnessSection(
                        activeSession = activeSession,
                        templates = workoutTemplates,
                        completedWorkouts = completedWorkouts,
                        onStartEmptyWorkout = { viewModel.startWorkout("Full Body Workout") },
                        onStartTemplateWorkout = { template ->
                            viewModel.startWorkout(template.name, template.id)
                        },
                        onCreateTemplate = { showCreateTemplateDialog = true },
                        onOpenActiveWorkout = { showActiveWorkoutSheet = true },
                        onDeleteTemplate = { viewModel.deleteWorkoutTemplate(it) }
                    )
                }

                LifestyleTab.CARE -> {
                    PersonalCareSection(
                        routines = routines,
                        products = products,
                        onCreateRoutine = { showCreateRoutineDialog = true },
                        onToggleRoutineCompletion = { id, comp -> viewModel.toggleRoutineCompletion(id, comp) },
                        onDeleteRoutine = { viewModel.deleteRoutine(it) },
                        onAddProduct = { showAddProductDialog = true },
                        onDeleteProduct = { viewModel.deleteProduct(it) }
                    )
                }
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // DIALOGS & SHEETS
    // ----------------------------------------------------------------------------------------

    if (showLogMealDialog) {
        LogMealDialog(
            foodSearchQuery = foodSearchQuery,
            foodSearchResults = foodSearchResults,
            onSearchFood = { viewModel.searchFood(it) },
            onLogItem = { food, mealType, servings ->
                viewModel.logFoodItem(food, mealType, servings)
                showLogMealDialog = false
            },
            onLogCustom = { name, mealType, cal, p, c, f, servings ->
                viewModel.logCustomMeal(name, mealType, cal, p, c, f, servings)
                showLogMealDialog = false
            },
            onDismiss = {
                viewModel.searchFood("")
                showLogMealDialog = false
            }
        )
    }

    if (showCustomFoodDialog) {
        CreateCustomFoodDialog(
            onCreateFood = { name, serving, cal, p, c, f, fib ->
                viewModel.createCustomFood(name, serving, cal, p, c, f, fib)
                showCustomFoodDialog = false
            },
            onDismiss = { showCustomFoodDialog = false }
        )
    }

    if (showNutritionGoalsDialog) {
        NutritionGoalsDialog(
            currentStatus = nutritionStatus,
            onSave = { cal, p, c, f ->
                viewModel.updateNutritionGoals(cal, p, c, f)
                showNutritionGoalsDialog = false
            },
            onDismiss = { showNutritionGoalsDialog = false }
        )
    }

    if (showCreateTemplateDialog) {
        CreateWorkoutTemplateDialog(
            onCreate = { name, desc, days, exercises ->
                viewModel.createWorkoutTemplate(name, desc, days, null, exercises)
                showCreateTemplateDialog = false
            },
            onDismiss = { showCreateTemplateDialog = false }
        )
    }

    if (showActiveWorkoutSheet && activeSession != null) {
        ActiveWorkoutDialog(
            session = activeSession!!,
            onAddExercise = { name, category ->
                viewModel.addExerciseToActiveWorkout(name, null, category)
            },
            onRemoveExercise = { viewModel.removeExerciseFromActiveWorkout(it) },
            onAddSet = { exId -> viewModel.addSetToActiveExercise(exId) },
            onUpdateSet = { setId, w, r, d, comp ->
                viewModel.updateSet(setId, w, r, d, comp)
            },
            onRemoveSet = { viewModel.removeSet(it) },
            onFinish = {
                viewModel.finishActiveWorkout()
                showActiveWorkoutSheet = false
            },
            onCancel = {
                viewModel.cancelActiveWorkout()
                showActiveWorkoutSheet = false
            },
            onDismiss = { showActiveWorkoutSheet = false }
        )
    }

    if (showCreateRoutineDialog) {
        CreatePersonalCareRoutineDialog(
            onCreate = { name, type, days, steps ->
                viewModel.createRoutine(name, type, days, null, false, steps)
                showCreateRoutineDialog = false
            },
            onDismiss = { showCreateRoutineDialog = false }
        )
    }

    if (showAddProductDialog) {
        AddProductDialog(
            onAdd = { name, brand, cat, notes ->
                viewModel.addProduct(name, brand, cat, null, null, notes)
                showAddProductDialog = false
            },
            onDismiss = { showAddProductDialog = false }
        )
    }
}

// ============================================================================================
// NUTRITION SECTION UI
// ============================================================================================

@Composable
private fun NutritionSection(
    nutritionStatus: NutritionStatus,
    todayMeals: List<MealEntryItem>,
    sevenDayHistory: List<com.nityaone.app.domain.model.DayNutritionSummary>,
    selectedEpochDay: Long,
    onSelectDate: (Long) -> Unit,
    onOpenLogMeal: () -> Unit,
    onOpenCustomFood: () -> Unit,
    onOpenGoals: () -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val todayEpoch = LocalDate.now().toEpochDay()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Selector Bar
        item(key = "nutrition_date_selector") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedEpochDay == todayEpoch - 1,
                    onClick = { onSelectDate(todayEpoch - 1) },
                    label = { Text("Yesterday") }
                )
                FilterChip(
                    selected = selectedEpochDay == todayEpoch,
                    onClick = { onSelectDate(todayEpoch) },
                    label = { Text("Today") }
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onOpenGoals) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Goals")
                }
            }
        }

        // Daily Calorie Summary Card
        item(key = "calorie_summary_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("card_calorie_summary"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CALORIES",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${nutritionStatus.consumedCalories}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorNutrition
                                )
                                Text(
                                    text = " / ${nutritionStatus.dailyCalorieGoal} kcal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = ColorNutrition.copy(alpha = 0.15f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${(nutritionStatus.calorieProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorNutrition
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { nutritionStatus.calorieProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = ColorNutrition,
                        trackColor = ColorNutrition.copy(alpha = 0.2f)
                    )

                    // Macronutrients breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MacroColumn(
                            label = "Protein",
                            consumed = nutritionStatus.consumedProtein.toInt(),
                            goal = nutritionStatus.proteinGoalGrams,
                            color = NityaIndigoPrimary
                        )
                        MacroColumn(
                            label = "Carbs",
                            consumed = nutritionStatus.consumedCarbs.toInt(),
                            goal = nutritionStatus.carbsGoalGrams,
                            color = NityaCyanAccent
                        )
                        MacroColumn(
                            label = "Fat",
                            consumed = nutritionStatus.consumedFat.toInt(),
                            goal = nutritionStatus.fatGoalGrams,
                            color = NityaVioletSecondary
                        )
                    }
                }
            }
        }

        // Action Buttons Row
        item(key = "nutrition_action_buttons") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenLogMeal,
                    modifier = Modifier.weight(1f).testTag("btn_log_meal"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorNutrition)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Meal")
                }

                OutlinedButton(
                    onClick = onOpenCustomFood,
                    modifier = Modifier.weight(1f).testTag("btn_custom_food"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("+ Custom Food")
                }
            }
        }

        // Logged Meals Today
        item(key = "meals_header") {
            Text(
                text = "Logged Meals",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (todayMeals.isEmpty()) {
            item(key = "no_meals_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No meals logged for this day.\nTap 'Log Meal' to search catalog or enter custom food.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(todayMeals, key = { it.id }) { meal ->
                MealItemCard(meal = meal, onDelete = { onDeleteMeal(meal.id) })
            }
        }

        // 7-Day Nutrition Trend
        item(key = "seven_day_nutrition_trend") {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "7-Day Calorie History",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        sevenDayHistory.forEach { daySummary ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(80.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((80 * daySummary.progressFraction).dp.coerceAtLeast(4.dp))
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ColorNutrition)
                                    )
                                }
                                Text(
                                    text = daySummary.dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroColumn(label: String, consumed: Int, goal: Int?, color: Color) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${consumed}g" + (if (goal != null) " / ${goal}g" else ""),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun MealItemCard(meal: MealEntryItem, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("meal_item_${meal.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ColorNutrition.copy(alpha = 0.15f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = meal.mealType.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorNutrition,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = meal.manualName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${meal.calories} kcal  •  ${meal.protein.toInt()}g P  •  ${meal.carbs.toInt()}g C  •  ${meal.fat.toInt()}g F",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Meal",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ============================================================================================
// FITNESS SECTION UI
// ============================================================================================

@Composable
private fun FitnessSection(
    activeSession: WorkoutSessionItem?,
    templates: List<WorkoutTemplateItem>,
    completedWorkouts: List<WorkoutSessionItem>,
    onStartEmptyWorkout: () -> Unit,
    onStartTemplateWorkout: (WorkoutTemplateItem) -> Unit,
    onCreateTemplate: () -> Unit,
    onOpenActiveWorkout: () -> Unit,
    onDeleteTemplate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Workout Banner (if in progress)
        if (activeSession != null) {
            item(key = "active_workout_banner") {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenActiveWorkout).testTag("banner_active_workout"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorFitness)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "WORKOUT IN PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = activeSession.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${activeSession.exercises.size} exercises • ${activeSession.totalSets} completed sets",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Button(
                            onClick = onOpenActiveWorkout,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Resume", color = ColorFitness, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Actions
        item(key = "fitness_quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartEmptyWorkout,
                    modifier = Modifier.weight(1f).testTag("btn_start_empty_workout"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorFitness)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quick Start")
                }

                OutlinedButton(
                    onClick = onCreateTemplate,
                    modifier = Modifier.weight(1f).testTag("btn_create_template"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Split")
                }
            }
        }

        // Workout Templates Header
        item(key = "templates_header") {
            Text(
                text = "Workout Splits & Templates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (templates.isEmpty()) {
            item(key = "templates_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "No custom workout splits saved yet.\nTap 'New Split' to create your Push, Pull, Legs, or custom routine.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(templates, key = { it.id }) { template ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("workout_template_${template.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = template.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!template.description.isNullOrBlank()) {
                                    Text(
                                        text = template.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row {
                                Button(
                                    onClick = { onStartTemplateWorkout(template) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ColorFitness)
                                ) {
                                    Text("Start", fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onDeleteTemplate(template.id) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                                }
                            }
                        }

                        if (template.exercises.isNotEmpty()) {
                            Text(
                                text = template.exercises.joinToString(" • ") { it.exerciseName },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Recent Completed History
        item(key = "completed_workouts_header") {
            Text(
                text = "Recent Workouts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (completedWorkouts.isEmpty()) {
            item(key = "completed_empty") {
                Text(
                    text = "No completed workouts logged yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(completedWorkouts.take(5), key = { it.id }) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("completed_workout_${session.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = session.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(session.startedAt))
                            Text(
                                text = "$dateStr  •  ${session.durationMinutes} min  •  ${session.totalSets} sets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (session.totalVolumeKg > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ColorFitness.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "${session.totalVolumeKg.toInt()} kg vol",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorFitness,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// PERSONAL CARE SECTION UI
// ============================================================================================

@Composable
private fun PersonalCareSection(
    routines: List<PersonalCareRoutineItem>,
    products: List<PersonalCareProductItem>,
    onCreateRoutine: () -> Unit,
    onToggleRoutineCompletion: (String, Boolean) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onAddProduct: () -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "care_header_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCreateRoutine,
                    modifier = Modifier.weight(1f).testTag("btn_create_routine"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorSkincare)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Routine")
                }

                OutlinedButton(
                    onClick = onAddProduct,
                    modifier = Modifier.weight(1f).testTag("btn_add_product"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("+ Add Product")
                }
            }
        }

        // Routines List
        item(key = "routines_header") {
            Text(
                text = "Daily Skincare & Hygiene Routines",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (routines.isEmpty()) {
            item(key = "routines_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "No routines added yet.\nTap 'New Routine' to create your Morning, Night, or Weekly regimen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(routines, key = { it.id }) { routine ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("routine_card_${routine.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ColorSkincare.copy(alpha = 0.15f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Text(
                                    text = routine.routineType.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ColorSkincare,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = routine.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = routine.isCompletedToday,
                                onCheckedChange = { checked ->
                                    onToggleRoutineCompletion(routine.id, checked)
                                },
                                modifier = Modifier.testTag("chk_routine_done_${routine.id}")
                            )
                            IconButton(onClick = { onDeleteRoutine(routine.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Routine",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Products Shelf
        item(key = "products_shelf_header") {
            Text(
                text = "My Personal Care Products",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (products.isEmpty()) {
            item(key = "products_empty") {
                Text(
                    text = "No products registered on your shelf.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(products, key = { it.id }) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("product_item_${product.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${product.category}" + (if (!product.brand.isNullOrBlank()) " • ${product.brand}" else ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { onDeleteProduct(product.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Product",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// DIALOG IMPLEMENTATIONS
// ============================================================================================

@Composable
private fun LogMealDialog(
    foodSearchQuery: String,
    foodSearchResults: List<CatalogFoodItem>,
    onSearchFood: (String) -> Unit,
    onLogItem: (CatalogFoodItem, MealType, Float) -> Unit,
    onLogCustom: (String, MealType, Int, Float, Float, Float, Float) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var servings by remember { mutableStateOf("1.0") }
    var isManualInput by remember { mutableStateOf(false) }

    // Manual input fields
    var manualName by remember { mutableStateOf("") }
    var manualCalories by remember { mutableStateOf("") }
    var manualProtein by remember { mutableStateOf("") }
    var manualCarbs by remember { mutableStateOf("") }
    var manualFat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Meal") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Meal Type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MealType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedMealType == type,
                            onClick = { selectedMealType = type },
                            label = { Text(type.title, fontSize = 11.sp) }
                        )
                    }
                }

                // Switch between Catalog Search and Quick Manual
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isManualInput) "Quick Manual Entry" else "Search Food Catalog", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { isManualInput = !isManualInput }) {
                        Text(if (isManualInput) "Search Catalog" else "Quick Manual")
                    }
                }

                if (!isManualInput) {
                    OutlinedTextField(
                        value = foodSearchQuery,
                        onValueChange = onSearchFood,
                        label = { Text("Search food (e.g. roti, dal, rice)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_food_search"),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                    )

                    // Results List
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(foodSearchResults.take(15)) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val s = servings.toFloatOrNull() ?: 1.0f
                                        onLogItem(item, selectedMealType, s)
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text(text = item.servingDescription, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(text = "${item.calories} kcal", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ColorNutrition)
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        label = { Text("Meal / Food Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = manualCalories,
                        onValueChange = { manualCalories = it },
                        label = { Text("Calories (kcal)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualProtein,
                            onValueChange = { manualProtein = it },
                            label = { Text("Protein (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = manualCarbs,
                            onValueChange = { manualCarbs = it },
                            label = { Text("Carbs (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = manualFat,
                            onValueChange = { manualFat = it },
                            label = { Text("Fat (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                OutlinedTextField(
                    value = servings,
                    onValueChange = { servings = it },
                    label = { Text("Servings multiplier (e.g. 1.0, 1.5)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            if (isManualInput) {
                Button(
                    onClick = {
                        val cal = manualCalories.toIntOrNull() ?: 0
                        val p = manualProtein.toFloatOrNull() ?: 0f
                        val c = manualCarbs.toFloatOrNull() ?: 0f
                        val f = manualFat.toFloatOrNull() ?: 0f
                        val s = servings.toFloatOrNull() ?: 1.0f
                        if (manualName.isNotBlank()) {
                            onLogCustom(manualName, selectedMealType, cal, p, c, f, s)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorNutrition)
                ) {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CreateCustomFoodDialog(
    onCreateFood: (String, String, Int, Float, Float, Float, Float?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Food") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = { Text("Serving description (e.g. 1 bowl, 100g)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calories (kcal)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreateFood(
                            name,
                            serving.ifBlank { "1 serving" },
                            calories.toIntOrNull() ?: 0,
                            protein.toFloatOrNull() ?: 0f,
                            carbs.toFloatOrNull() ?: 0f,
                            fat.toFloatOrNull() ?: 0f,
                            null
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ColorNutrition)
            ) {
                Text("Create Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NutritionGoalsDialog(
    currentStatus: NutritionStatus,
    onSave: (Int, Int?, Int?, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var calGoal by remember { mutableStateOf("${currentStatus.dailyCalorieGoal}") }
    var proteinGoal by remember { mutableStateOf("${currentStatus.proteinGoalGrams ?: 120}") }
    var carbsGoal by remember { mutableStateOf("${currentStatus.carbsGoalGrams ?: 220}") }
    var fatGoal by remember { mutableStateOf("${currentStatus.fatGoalGrams ?: 65}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Nutrition Targets") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = calGoal,
                    onValueChange = { calGoal = it },
                    label = { Text("Daily Calorie Target (kcal)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = proteinGoal,
                    onValueChange = { proteinGoal = it },
                    label = { Text("Protein Goal (g)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = carbsGoal,
                    onValueChange = { carbsGoal = it },
                    label = { Text("Carbohydrates Goal (g)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fatGoal,
                    onValueChange = { fatGoal = it },
                    label = { Text("Fats Goal (g)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = calGoal.toIntOrNull() ?: 2000
                    val p = proteinGoal.toIntOrNull()
                    val c = carbsGoal.toIntOrNull()
                    val f = fatGoal.toIntOrNull()
                    onSave(cal, p, c, f)
                }
            ) {
                Text("Save Targets")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CreateWorkoutTemplateDialog(
    onCreate: (String, String?, List<String>, List<CatalogExerciseItem>) -> Unit,
    onDismiss: () -> Unit
) {
    var templateName by remember { mutableStateOf("") }
    var templateDesc by remember { mutableStateOf("") }
    val selectedExercises = remember { mutableStateOf(listOf<CatalogExerciseItem>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Workout Split") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = templateName,
                    onValueChange = { templateName = it },
                    label = { Text("Split Name (e.g. Push Day, Pull Day)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = templateDesc,
                    onValueChange = { templateDesc = it },
                    label = { Text("Description / Focus (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Select Exercises:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(BundledExerciseCatalog.items) { ex ->
                        val isSelected = selectedExercises.value.any { it.id == ex.id }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected) {
                                        selectedExercises.value = selectedExercises.value.filter { it.id != ex.id }
                                    } else {
                                        selectedExercises.value = selectedExercises.value + ex
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) ColorFitness.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = ColorFitness, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (templateName.isNotBlank()) {
                        onCreate(templateName, templateDesc, emptyList(), selectedExercises.value)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ColorFitness)
            ) {
                Text("Save Split")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ActiveWorkoutDialog(
    session: WorkoutSessionItem,
    onAddExercise: (String, String) -> Unit,
    onRemoveExercise: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onUpdateSet: (String, Float?, Int?, Int?, Boolean) -> Unit,
    onRemoveSet: (String) -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    var showAddExerciseDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(session.name, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "active_summary_header") {
                    Text(
                        text = "${session.durationMinutes} min elapsed  •  ${session.totalSets} completed sets  •  ${session.totalVolumeKg.toInt()} kg total volume",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(session.exercises, key = { it.id }) { exSession ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(exSession.exerciseName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                IconButton(onClick = { onRemoveExercise(exSession.id) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove exercise", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                }
                            }

                            // Sets
                            exSession.sets.forEach { s ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Set ${s.setNumber}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)

                                    var weightText by remember(s.weightKg) { mutableStateOf(s.weightKg?.toString() ?: "") }
                                    var repsText by remember(s.reps) { mutableStateOf(s.reps?.toString() ?: "") }

                                    OutlinedTextField(
                                        value = weightText,
                                        onValueChange = {
                                            weightText = it
                                            onUpdateSet(s.id, it.toFloatOrNull(), repsText.toIntOrNull(), s.durationSeconds, s.completed)
                                        },
                                        placeholder = { Text("kg", fontSize = 10.sp) },
                                        modifier = Modifier.width(68.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = repsText,
                                        onValueChange = {
                                            repsText = it
                                            onUpdateSet(s.id, weightText.toFloatOrNull(), it.toIntOrNull(), s.durationSeconds, s.completed)
                                        },
                                        placeholder = { Text("reps", fontSize = 10.sp) },
                                        modifier = Modifier.width(68.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )

                                    Checkbox(
                                        checked = s.completed,
                                        onCheckedChange = { comp ->
                                            onUpdateSet(s.id, weightText.toFloatOrNull(), repsText.toIntOrNull(), s.durationSeconds, comp)
                                        }
                                    )

                                    IconButton(onClick = { onRemoveSet(s.id) }, modifier = Modifier.size(20.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove set", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }

                            TextButton(
                                onClick = { onAddSet(exSession.id) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("+ Add Set", fontSize = 12.sp)
                            }
                        }
                    }
                }

                item(key = "add_exercise_button") {
                    OutlinedButton(
                        onClick = { showAddExerciseDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Exercise")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = ColorFitness)
            ) {
                Text("Finish Workout")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Discard", color = MaterialTheme.colorScheme.error)
            }
        }
    )

    if (showAddExerciseDialog) {
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Select Exercise") },
            text = {
                LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(BundledExerciseCatalog.items) { ex ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onAddExercise(ex.name, ex.category)
                                showAddExerciseDialog = false
                            },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${ex.name} (${ex.category})",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CreatePersonalCareRoutineDialog(
    onCreate: (String, RoutineType, List<String>, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(RoutineType.MORNING) }
    var stepsText by remember { mutableStateOf("Cleanser\nMoisturizer\nSunscreen") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Personal Care Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine Name (e.g. Morning Glow)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RoutineType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                if (type == RoutineType.NIGHT && stepsText.contains("Sunscreen")) {
                                    stepsText = "Double Cleanse\nTreatment Serum\nNight Cream"
                                }
                            },
                            label = { Text(type.label, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it },
                    label = { Text("Steps (one per line)") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val steps = stepsText.lines().map { it.trim() }.filter { it.isNotBlank() }
                        onCreate(name, selectedType, emptyList(), steps)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ColorSkincare)
            ) {
                Text("Save Routine")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddProductDialog(
    onAdd: (String, String?, String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Cleanser") }
    val categories = listOf("Cleanser", "Moisturizer", "Serum", "Sunscreen", "Haircare", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Product to Shelf") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Category:", style = MaterialTheme.typography.labelSmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.take(3).forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.drop(3).forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, brand.ifBlank { null }, category, null)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ColorSkincare)
            ) {
                Text("Add Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
