package com.nityaone.app.ai.registry

import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool

/**
 * Registry of safe, strongly typed Gemini function declarations for Nitya One.
 * Encapsulates function specifications and supports dynamic domain grouping
 * to minimize token consumption and latency.
 */
object NityaToolRegistry {

    // =========================================================================
    // TASK TOOLS
    // =========================================================================
    val CREATE_TASK = FunctionDeclaration(
        name = "create_task",
        description = "Create a new task for the user.",
        parameters = mapOf(
            "title" to Schema.string("The title of the task"),
            "date" to Schema.string("The scheduled date in ISO format YYYY-MM-DD"),
            "time" to Schema.string("Optional time in HH:mm 24-hour format", true),
            "notes" to Schema.string("Optional notes for the task", true),
            "priority" to Schema.string("Priority level: LOW, NORMAL, or HIGH", true),
            "reminderEnabled" to Schema.boolean("Whether to schedule a reminder notification", true)
        ),
        optionalParameters = listOf("time", "notes", "priority", "reminderEnabled")
    )

    val UPDATE_TASK = FunctionDeclaration(
        name = "update_task",
        description = "Update an existing task's title, date, time, notes, or priority.",
        parameters = mapOf(
            "taskId" to Schema.string("The ID of the existing task to update"),
            "title" to Schema.string("New title", true),
            "date" to Schema.string("New date in YYYY-MM-DD", true),
            "time" to Schema.string("New time in HH:mm", true),
            "notes" to Schema.string("New notes", true),
            "priority" to Schema.string("New priority: LOW, NORMAL, HIGH", true)
        ),
        optionalParameters = listOf("title", "date", "time", "notes", "priority")
    )

    val COMPLETE_TASK = FunctionDeclaration(
        name = "complete_task",
        description = "Mark a task as completed.",
        parameters = mapOf(
            "taskId" to Schema.string("The ID of the task to mark completed")
        ),
        optionalParameters = emptyList()
    )

    val DELETE_TASK = FunctionDeclaration(
        name = "delete_task",
        description = "Delete a specific task. For bulk deletion, confirmation will be requested.",
        parameters = mapOf(
            "taskId" to Schema.string("The ID of the task to delete")
        ),
        optionalParameters = emptyList()
    )

    val GET_TASKS = FunctionDeclaration(
        name = "get_tasks",
        description = "Retrieve user tasks for a given date or all active tasks.",
        parameters = mapOf(
            "date" to Schema.string("Optional date in YYYY-MM-DD. Defaults to today.", true),
            "includeCompleted" to Schema.boolean("Whether to include already completed tasks", true)
        ),
        optionalParameters = listOf("date", "includeCompleted")
    )

    // =========================================================================
    // REMINDER TOOLS
    // =========================================================================
    val CREATE_REMINDER = FunctionDeclaration(
        name = "create_reminder",
        description = "Create a time-based reminder notification.",
        parameters = mapOf(
            "title" to Schema.string("The reminder content or message"),
            "date" to Schema.string("The date in YYYY-MM-DD"),
            "time" to Schema.string("The reminder time in HH:mm (24-hour)"),
            "repeatType" to Schema.string("Repeat rule: NONE, DAILY, or SELECTED_DAYS", true),
            "selectedDays" to Schema.string("Comma separated days e.g. MON,TUE if repeatType is SELECTED_DAYS", true),
            "notes" to Schema.string("Optional notes", true)
        ),
        optionalParameters = listOf("repeatType", "selectedDays", "notes")
    )

    val UPDATE_REMINDER = FunctionDeclaration(
        name = "update_reminder",
        description = "Update an existing reminder.",
        parameters = mapOf(
            "reminderId" to Schema.string("ID of the reminder to update"),
            "title" to Schema.string("New title", true),
            "date" to Schema.string("New date in YYYY-MM-DD", true),
            "time" to Schema.string("New time in HH:mm", true),
            "notes" to Schema.string("New notes", true)
        ),
        optionalParameters = listOf("title", "date", "time", "notes")
    )

    val DISABLE_REMINDER = FunctionDeclaration(
        name = "disable_reminder",
        description = "Turn off or delete an active reminder.",
        parameters = mapOf(
            "reminderId" to Schema.string("ID of the reminder to disable")
        ),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // SCHEDULE / MEETING TOOLS
    // =========================================================================
    val CREATE_MEETING = FunctionDeclaration(
        name = "create_meeting",
        description = "Schedule a meeting, appointment, or calendar event.",
        parameters = mapOf(
            "title" to Schema.string("Title or description of the meeting"),
            "date" to Schema.string("Date of the meeting in YYYY-MM-DD"),
            "startTime" to Schema.string("Start time in HH:mm 24-hour format"),
            "endTime" to Schema.string("Optional end time in HH:mm format", true),
            "location" to Schema.string("Optional location or video link", true),
            "notes" to Schema.string("Optional meeting notes", true),
            "reminderMinutesBefore" to Schema.integer("Notification minutes before start", true)
        ),
        optionalParameters = listOf("endTime", "location", "notes", "reminderMinutesBefore")
    )

    val UPDATE_MEETING = FunctionDeclaration(
        name = "update_meeting",
        description = "Update an existing meeting's time, title, or details.",
        parameters = mapOf(
            "meetingId" to Schema.string("ID of the meeting to update"),
            "title" to Schema.string("Updated title", true),
            "date" to Schema.string("Updated date in YYYY-MM-DD", true),
            "startTime" to Schema.string("Updated start time in HH:mm", true),
            "endTime" to Schema.string("Updated end time in HH:mm", true),
            "location" to Schema.string("Updated location", true),
            "notes" to Schema.string("Updated notes", true)
        ),
        optionalParameters = listOf("title", "date", "startTime", "endTime", "location", "notes")
    )

    val CANCEL_MEETING = FunctionDeclaration(
        name = "cancel_meeting",
        description = "Cancel or remove a scheduled meeting.",
        parameters = mapOf(
            "meetingId" to Schema.string("ID of the meeting to cancel")
        ),
        optionalParameters = emptyList()
    )

    val GET_SCHEDULE = FunctionDeclaration(
        name = "get_schedule",
        description = "Get scheduled events and meetings for a specific date.",
        parameters = mapOf(
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("date")
    )

    // =========================================================================
    // HABIT TOOLS
    // =========================================================================
    val CREATE_HABIT = FunctionDeclaration(
        name = "create_habit",
        description = "Create a recurring habit to track.",
        parameters = mapOf(
            "name" to Schema.string("Name of the habit"),
            "selectedDays" to Schema.string("Days to track e.g. DAILY or MON,WED,FRI", true),
            "reminderTime" to Schema.string("Optional reminder time in HH:mm", true)
        ),
        optionalParameters = listOf("selectedDays", "reminderTime")
    )

    val COMPLETE_HABIT = FunctionDeclaration(
        name = "complete_habit",
        description = "Mark a habit as completed for today or a specific date.",
        parameters = mapOf(
            "habitId" to Schema.string("ID of the habit to mark completed"),
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("date")
    )

    val GET_HABITS = FunctionDeclaration(
        name = "get_habits",
        description = "Get active habits and today's completion status.",
        parameters = mapOf(
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("date")
    )

    // =========================================================================
    // HYDRATION TOOLS
    // =========================================================================
    val LOG_WATER = FunctionDeclaration(
        name = "log_water",
        description = "Log water intake in milliliters (ml).",
        parameters = mapOf(
            "amountMl" to Schema.integer("Amount of water consumed in ml (e.g. 250, 500)")
        ),
        optionalParameters = emptyList()
    )

    val GET_WATER_STATUS = FunctionDeclaration(
        name = "get_water_status",
        description = "Get current daily water intake and goal progress.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // SLEEP TOOLS
    // =========================================================================
    val LOG_SLEEP = FunctionDeclaration(
        name = "log_sleep",
        description = "Log a sleep session. Duration is calculated automatically by the app.",
        parameters = mapOf(
            "sleepStart" to Schema.string("Sleep bedtime timestamp or ISO string e.g. '2026-09-20 23:30'"),
            "wakeTime" to Schema.string("Wake-up time timestamp or ISO string e.g. '2026-09-21 07:15'"),
            "quality" to Schema.string("Optional sleep quality: POOR, FAIR, GOOD, or EXCELLENT", true),
            "note" to Schema.string("Optional sleep notes", true)
        ),
        optionalParameters = listOf("quality", "note")
    )

    val GET_SLEEP_SUMMARY = FunctionDeclaration(
        name = "get_sleep_summary",
        description = "Get recent sleep metrics and target comparison.",
        parameters = mapOf(
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("date")
    )

    // =========================================================================
    // WEIGHT TOOLS
    // =========================================================================
    val LOG_WEIGHT = FunctionDeclaration(
        name = "log_weight",
        description = "Log body weight. Converted to kilograms and BMI calculated internally.",
        parameters = mapOf(
            "weight" to Schema.double("Body weight value"),
            "unit" to Schema.string("Weight unit: 'KG' or 'LB'. Defaults to 'KG'", true),
            "note" to Schema.string("Optional note", true)
        ),
        optionalParameters = listOf("unit", "note")
    )

    val GET_WEIGHT_SUMMARY = FunctionDeclaration(
        name = "get_weight_summary",
        description = "Get latest recorded weight and BMI status.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // WELLNESS CHECK-IN TOOLS
    // =========================================================================
    val SUBMIT_WELLNESS_CHECKIN = FunctionDeclaration(
        name = "submit_wellness_checkin",
        description = "Submit daily wellness scores (1 to 5 scale).",
        parameters = mapOf(
            "moodScore" to Schema.integer("Mood score (1=Very low to 5=Great)"),
            "energyScore" to Schema.integer("Energy score (1=Exhausted to 5=High energy)"),
            "stressScore" to Schema.integer("Stress score (1=Very calm to 5=High stress)"),
            "note" to Schema.string("Optional personal reflection note", true)
        ),
        optionalParameters = listOf("note")
    )

    // =========================================================================
    // NUTRITION TOOLS
    // =========================================================================
    val LOG_MEAL = FunctionDeclaration(
        name = "log_meal",
        description = "Log a meal with food items. Nutritional macros are resolved locally from the offline food database.",
        parameters = mapOf(
            "mealType" to Schema.string("Meal type: BREAKFAST, LUNCH, DINNER, SNACK, PRE_WORKOUT, POST_WORKOUT, or OTHER"),
            "foods" to Schema.array(
                description = "List of parsed foods consumed",
                items = Schema.obj(
                    properties = mapOf(
                        "foodName" to Schema.string("Name of the food e.g. 'Roti', 'Egg', 'Dal', 'Banana'"),
                        "quantity" to Schema.double("Quantity or serving count e.g. 2.0"),
                        "servingUnit" to Schema.string("Optional unit e.g. 'piece', 'cup', 'bowl'", true)
                    ),
                    optionalProperties = listOf("servingUnit")
                )
            )
        ),
        optionalParameters = emptyList()
    )

    val CREATE_CUSTOM_FOOD = FunctionDeclaration(
        name = "create_custom_food",
        description = "Add a custom food item with user-provided nutrition facts to the local database.",
        parameters = mapOf(
            "name" to Schema.string("Name of the food"),
            "servingDescription" to Schema.string("Serving description e.g. '1 bowl (150g)'"),
            "calories" to Schema.integer("Total calories (kcal)"),
            "protein" to Schema.double("Protein in grams"),
            "carbs" to Schema.double("Carbohydrates in grams"),
            "fat" to Schema.double("Fat in grams"),
            "fiber" to Schema.double("Optional fiber in grams", true)
        ),
        optionalParameters = listOf("fiber")
    )

    val SEARCH_FOOD = FunctionDeclaration(
        name = "search_food",
        description = "Search the local food catalog for calorie and macro information.",
        parameters = mapOf(
            "query" to Schema.string("Food name query")
        ),
        optionalParameters = emptyList()
    )

    val GET_NUTRITION_SUMMARY = FunctionDeclaration(
        name = "get_nutrition_summary",
        description = "Get today's total calories, macros consumed, and remaining targets.",
        parameters = mapOf(
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("date")
    )

    // =========================================================================
    // FITNESS TOOLS
    // =========================================================================
    val START_WORKOUT = FunctionDeclaration(
        name = "start_workout",
        description = "Start a live workout session, optionally based on a saved template.",
        parameters = mapOf(
            "templateName" to Schema.string("Name of workout template e.g. 'Push Day', 'Pull Day'", true),
            "templateId" to Schema.string("Optional ID of the template", true)
        ),
        optionalParameters = listOf("templateName", "templateId")
    )

    val LOG_WORKOUT_SET = FunctionDeclaration(
        name = "log_workout_set",
        description = "Log an exercise set for the active workout session.",
        parameters = mapOf(
            "workoutSessionId" to Schema.string("ID of the active workout session"),
            "exerciseSessionId" to Schema.string("ID of the exercise in this session"),
            "weight" to Schema.double("Weight lifted", true),
            "weightUnit" to Schema.string("Weight unit: 'KG' or 'LB'. Defaults to 'KG'", true),
            "reps" to Schema.integer("Number of completed repetitions", true),
            "durationSeconds" to Schema.integer("Duration in seconds for timed sets", true),
            "distanceMeters" to Schema.double("Distance in meters for cardio", true)
        ),
        optionalParameters = listOf("weight", "weightUnit", "reps", "durationSeconds", "distanceMeters")
    )

    val FINISH_WORKOUT = FunctionDeclaration(
        name = "finish_workout",
        description = "Finish and finalize the active workout session.",
        parameters = mapOf(
            "workoutSessionId" to Schema.string("ID of the active workout session to complete")
        ),
        optionalParameters = emptyList()
    )

    val GET_WORKOUT_STATUS = FunctionDeclaration(
        name = "get_workout_status",
        description = "Get current active workout status and recent workout history.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // PERSONAL CARE / SKINCARE TOOLS
    // =========================================================================
    val COMPLETE_PERSONAL_CARE_ROUTINE = FunctionDeclaration(
        name = "complete_personal_care_routine",
        description = "Mark a personal care or skincare routine as completed for today.",
        parameters = mapOf(
            "routineType" to Schema.string("Type: 'MORNING', 'NIGHT', 'WEEKLY', or 'CUSTOM'", true),
            "routineId" to Schema.string("Optional specific routine ID", true),
            "date" to Schema.string("Date in YYYY-MM-DD. Defaults to today.", true)
        ),
        optionalParameters = listOf("routineType", "routineId", "date")
    )

    val GET_PERSONAL_CARE_STATUS = FunctionDeclaration(
        name = "get_personal_care_status",
        description = "Get today's skincare and personal care routines and their completion status.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // OVERVIEW TOOLS
    // =========================================================================
    val GET_TODAY_OVERVIEW = FunctionDeclaration(
        name = "get_today_overview",
        description = "Get a concise summary of today's schedule, pending tasks, water intake, and wellness.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    val GET_NEXT_ITEM = FunctionDeclaration(
        name = "get_next_item",
        description = "Get the next upcoming scheduled meeting, reminder, or pending task for today.",
        parameters = emptyMap(),
        optionalParameters = emptyList()
    )

    // =========================================================================
    // DYNAMIC TOOL GROUPING
    // =========================================================================
    private val SCHEDULE_TOOLS = listOf(
        GET_SCHEDULE, CREATE_MEETING, UPDATE_MEETING, CANCEL_MEETING,
        GET_TASKS, CREATE_TASK, UPDATE_TASK, COMPLETE_TASK, DELETE_TASK,
        CREATE_REMINDER, UPDATE_REMINDER, DISABLE_REMINDER,
        GET_HABITS, COMPLETE_HABIT, CREATE_HABIT,
        GET_NEXT_ITEM, GET_TODAY_OVERVIEW
    )

    private val NUTRITION_TOOLS = listOf(
        GET_NUTRITION_SUMMARY, SEARCH_FOOD, LOG_MEAL, CREATE_CUSTOM_FOOD, GET_WATER_STATUS, LOG_WATER
    )

    private val FITNESS_TOOLS = listOf(
        GET_WORKOUT_STATUS, START_WORKOUT, LOG_WORKOUT_SET, FINISH_WORKOUT
    )

    private val WELLNESS_TOOLS = listOf(
        GET_WATER_STATUS, LOG_WATER, GET_SLEEP_SUMMARY, LOG_SLEEP,
        GET_WEIGHT_SUMMARY, LOG_WEIGHT, SUBMIT_WELLNESS_CHECKIN,
        GET_PERSONAL_CARE_STATUS, COMPLETE_PERSONAL_CARE_ROUTINE
    )

    val ALL_TOOLS: List<FunctionDeclaration> by lazy {
        listOf(
            GET_TODAY_OVERVIEW, GET_NEXT_ITEM,
            GET_TASKS, CREATE_TASK, UPDATE_TASK, COMPLETE_TASK, DELETE_TASK,
            CREATE_REMINDER, UPDATE_REMINDER, DISABLE_REMINDER,
            GET_SCHEDULE, CREATE_MEETING, UPDATE_MEETING, CANCEL_MEETING,
            GET_HABITS, COMPLETE_HABIT, CREATE_HABIT,
            GET_WATER_STATUS, LOG_WATER,
            GET_SLEEP_SUMMARY, LOG_SLEEP,
            GET_WEIGHT_SUMMARY, LOG_WEIGHT,
            SUBMIT_WELLNESS_CHECKIN,
            GET_NUTRITION_SUMMARY, SEARCH_FOOD, LOG_MEAL, CREATE_CUSTOM_FOOD,
            GET_WORKOUT_STATUS, START_WORKOUT, LOG_WORKOUT_SET, FINISH_WORKOUT,
            GET_PERSONAL_CARE_STATUS, COMPLETE_PERSONAL_CARE_ROUTINE
        )
    }

    /**
     * Dynamically select appropriate tool declarations based on user message content
     * to conserve prompt tokens and improve model focus.
     */
    fun selectToolsForPrompt(prompt: String): List<Tool> {
        val lower = prompt.lowercase()
        val declarations = mutableSetOf<FunctionDeclaration>()

        val isNutrition = lower.contains("food") || lower.contains("eat") || lower.contains("meal") ||
                lower.contains("khana") || lower.contains("khaya") || lower.contains("roti") ||
                lower.contains("dal") || lower.contains("egg") || lower.contains("protein") ||
                lower.contains("calorie") || lower.contains("carb") || lower.contains("diet")

        val isFitness = lower.contains("workout") || lower.contains("gym") || lower.contains("push day") ||
                lower.contains("pull day") || lower.contains("leg day") || lower.contains("reps") ||
                lower.contains("exercise") || lower.contains("set") || lower.contains("weight") && lower.contains("kg")

        val isWellness = lower.contains("water") || lower.contains("paani") || lower.contains("piya") ||
                lower.contains("sleep") || lower.contains("soya") || lower.contains("wake") ||
                lower.contains("wazan") || lower.contains("weight") || lower.contains("skincare") ||
                lower.contains("cream") || lower.contains("routine") || lower.contains("mood") ||
                lower.contains("stress") || lower.contains("checkin")

        val isSchedule = lower.contains("meeting") || lower.contains("task") || lower.contains("remind") ||
                lower.contains("yaad") || lower.contains("kal") || lower.contains("aaj") ||
                lower.contains("schedule") || lower.contains("call") || lower.contains("baje") ||
                lower.contains("habit") || lower.contains("plan") || lower.contains("next")

        if (isNutrition) declarations.addAll(NUTRITION_TOOLS)
        if (isFitness) declarations.addAll(FITNESS_TOOLS)
        if (isWellness) declarations.addAll(WELLNESS_TOOLS)
        if (isSchedule) declarations.addAll(SCHEDULE_TOOLS)

        // If no specific category matched or general prompt, supply comprehensive core daily toolset
        if (declarations.isEmpty()) {
            declarations.addAll(ALL_TOOLS)
        } else {
            // Always include overview tools for situational awareness
            declarations.add(GET_TODAY_OVERVIEW)
            declarations.add(GET_NEXT_ITEM)
        }

        return listOf(Tool.functionDeclarations(declarations.toList()))
    }
}
