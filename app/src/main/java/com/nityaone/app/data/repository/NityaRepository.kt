package com.nityaone.app.data.repository

import com.nityaone.app.models.ActivityMetric
import com.nityaone.app.models.ChatMessage
import com.nityaone.app.models.DayActivity
import com.nityaone.app.models.HabitItem
import com.nityaone.app.models.ItemType
import com.nityaone.app.models.NutritionMetric
import com.nityaone.app.models.PlanItem
import com.nityaone.app.models.PlanPriority
import com.nityaone.app.models.PlanTimeFilter
import com.nityaone.app.models.SleepMetric
import com.nityaone.app.models.TimelineCategory
import com.nityaone.app.models.TimelineItem
import com.nityaone.app.models.UserProfile
import com.nityaone.app.models.WaterMetric
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface NityaRepository {
    val timelineItems: Flow<List<TimelineItem>>
    val planItems: Flow<List<PlanItem>>
    val waterMetric: Flow<WaterMetric>
    val sleepMetric: Flow<SleepMetric>
    val nutritionMetric: Flow<NutritionMetric>
    val activityMetric: Flow<ActivityMetric>
    val habits: Flow<List<HabitItem>>
    val weeklyProgress: Flow<List<DayActivity>>
    val chatMessages: Flow<List<ChatMessage>>
    val userProfile: Flow<UserProfile>

    fun toggleTimelineItem(id: String)
    fun addQuickItem(title: String, category: TimelineCategory, type: ItemType, time: String)
    fun togglePlanItem(id: String)
    fun addPlanItem(title: String, time: String, type: ItemType, categoryLabel: String, priority: PlanPriority)
    fun logWater(amountMl: Int)
    fun toggleHabit(id: String)
    fun sendChatMessage(userText: String)
    fun updateProfileName(name: String)
}

class MockNityaRepository : NityaRepository {

    private val _timelineItems = MutableStateFlow<List<TimelineItem>>(initialTimelineItems())
    override val timelineItems: Flow<List<TimelineItem>> = _timelineItems.asStateFlow()

    private val _planItems = MutableStateFlow<List<PlanItem>>(initialPlanItems())
    override val planItems: Flow<List<PlanItem>> = _planItems.asStateFlow()

    private val _waterMetric = MutableStateFlow(WaterMetric(currentLiters = 1.6f, targetLiters = 3.0f))
    override val waterMetric: Flow<WaterMetric> = _waterMetric.asStateFlow()

    private val _sleepMetric = MutableStateFlow(SleepMetric())
    override val sleepMetric: Flow<SleepMetric> = _sleepMetric.asStateFlow()

    private val _nutritionMetric = MutableStateFlow(NutritionMetric())
    override val nutritionMetric: Flow<NutritionMetric> = _nutritionMetric.asStateFlow()

    private val _activityMetric = MutableStateFlow(ActivityMetric())
    override val activityMetric: Flow<ActivityMetric> = _activityMetric.asStateFlow()

    private val _habits = MutableStateFlow(initialHabits())
    override val habits: Flow<List<HabitItem>> = _habits.asStateFlow()

    private val _weeklyProgress = MutableStateFlow(initialWeeklyProgress())
    override val weeklyProgress: Flow<List<DayActivity>> = _weeklyProgress.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(initialChatMessages())
    override val chatMessages: Flow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    override val userProfile: Flow<UserProfile> = _userProfile.asStateFlow()

    override fun toggleTimelineItem(id: String) {
        _timelineItems.update { items ->
            items.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }

    override fun addQuickItem(title: String, category: TimelineCategory, type: ItemType, time: String) {
        val newItem = TimelineItem(
            id = UUID.randomUUID().toString(),
            title = title,
            timeOrDetail = time,
            category = category,
            type = type,
            isCompleted = false
        )
        _timelineItems.update { it + newItem }
    }

    override fun togglePlanItem(id: String) {
        _planItems.update { items ->
            items.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }

    override fun addPlanItem(title: String, time: String, type: ItemType, categoryLabel: String, priority: PlanPriority) {
        val newItem = PlanItem(
            id = UUID.randomUUID().toString(),
            title = title,
            time = time,
            type = type,
            isCompleted = false,
            categoryLabel = categoryLabel,
            priority = priority
        )
        _planItems.update { it + newItem }
    }

    override fun logWater(amountMl: Int) {
        val litersToAdd = amountMl / 1000f
        _waterMetric.update { current ->
            val updated = (current.currentLiters + litersToAdd).coerceAtMost(5.0f)
            current.copy(currentLiters = (Math.round(updated * 10f) / 10f))
        }
        // Also update health timeline item if present
        _timelineItems.update { items ->
            items.map { item ->
                if (item.id == "health_water") {
                    val updatedVal = _waterMetric.value.currentLiters
                    item.copy(
                        timeOrDetail = "${updatedVal} / 3.0 L",
                        progressValue = updatedVal
                    )
                } else item
            }
        }
    }

    override fun toggleHabit(id: String) {
        _habits.update { items ->
            items.map { habit ->
                if (habit.id == id) {
                    val completed = !habit.isCompleted
                    val streak = if (completed) habit.streakDays + 1 else (habit.streakDays - 1).coerceAtLeast(0)
                    habit.copy(isCompleted = completed, streakDays = streak)
                } else habit
            }
        }
    }

    override fun sendChatMessage(userText: String) {
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = userText,
            isFromNitya = false,
            timestamp = "Just now"
        )
        val replyText = generateSimulatedNityaReply(userText)
        val nityaMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = replyText,
            isFromNitya = true,
            timestamp = "Just now"
        )

        _chatMessages.update { it + userMsg + nityaMsg }
    }

    override fun updateProfileName(name: String) {
        _userProfile.update { it.copy(displayName = name) }
    }

    private fun generateSimulatedNityaReply(input: String): String {
        val lower = input.lowercase()
        return when {
            "plan" in lower || "day" in lower ->
                "I've organized your day! You have 2 focus sessions, a Client Meeting at 11:30 AM, and 1.4L of water remaining toward your daily target."
            "eat" in lower || "food" in lower || "nutrition" in lower ->
                "You've consumed 1,280 kcal so far (820 kcal remaining). For lunch or dinner, a balanced meal rich in lean protein (like grilled salmon or tofu with quinoa) would perfectly match your goals."
            "water" in lower || "drink" in lower ->
                "You're currently at 1.6L of your 3.0L goal (53%). Drink one glass now to keep your hydration on schedule for the afternoon."
            "progress" in lower || "stats" in lower ->
                "You're doing great! 4 of 6 daily habits completed, 4,850 steps logged, and your sleep quality last night was optimal at 6h 45m."
            "reminder" in lower ->
                "Reminder noted. I will alert you 15 minutes prior to your next scheduled item."
            else ->
                "I've noted that for your schedule. In Phase 6, I'll connect to our intelligent reasoning engine to give you deeper personalized suggestions for your daily routine."
        }
    }

    companion object {
        fun initialTimelineItems(): List<TimelineItem> = listOf(
            // Morning
            TimelineItem(
                id = "m1",
                title = "Drink Water",
                timeOrDetail = "8:00 AM",
                category = TimelineCategory.MORNING,
                type = ItemType.ROUTINE,
                isCompleted = true,
                subtitle = "500ml with lemon"
            ),
            TimelineItem(
                id = "m2",
                title = "Morning Skincare",
                timeOrDetail = "8:30 AM",
                category = TimelineCategory.MORNING,
                type = ItemType.ROUTINE,
                isCompleted = true,
                subtitle = "Cleanser, Serum, SPF 50"
            ),
            TimelineItem(
                id = "m3",
                title = "Breakfast",
                timeOrDetail = "9:00 AM",
                category = TimelineCategory.MORNING,
                type = ItemType.TASK,
                isCompleted = true,
                subtitle = "Oatmeal with berries & seeds"
            ),
            // Work
            TimelineItem(
                id = "w1",
                title = "Client Meeting",
                timeOrDetail = "11:30 AM",
                category = TimelineCategory.WORK,
                type = ItemType.MEETING,
                isCompleted = false,
                subtitle = "Sprint alignment & deliverable review"
            ),
            TimelineItem(
                id = "w2",
                title = "Project Review",
                timeOrDetail = "1:00 PM",
                category = TimelineCategory.WORK,
                type = ItemType.TASK,
                isCompleted = false,
                subtitle = "Architecture & UI milestone"
            ),
            // Health
            TimelineItem(
                id = "health_water",
                title = "Water",
                timeOrDetail = "1.6 / 3.0 L",
                category = TimelineCategory.HEALTH,
                type = ItemType.METRIC,
                isCompleted = false,
                progressValue = 1.6f,
                targetValue = 3.0f,
                unit = "L"
            ),
            TimelineItem(
                id = "health_steps",
                title = "Steps",
                timeOrDetail = "4,850 / 8,000",
                category = TimelineCategory.HEALTH,
                type = ItemType.METRIC,
                isCompleted = false,
                progressValue = 4850f,
                targetValue = 8000f,
                unit = "steps"
            ),
            // Evening
            TimelineItem(
                id = "e1",
                title = "Workout",
                timeOrDetail = "7:00 PM",
                category = TimelineCategory.EVENING,
                type = ItemType.ROUTINE,
                isCompleted = false,
                subtitle = "30m Strength training & mobility"
            ),
            TimelineItem(
                id = "e2",
                title = "Dinner",
                timeOrDetail = "8:30 PM",
                category = TimelineCategory.EVENING,
                type = ItemType.TASK,
                isCompleted = false,
                subtitle = "High-protein bowl"
            ),
            // Night
            TimelineItem(
                id = "n1",
                title = "Night Skincare",
                timeOrDetail = "10:30 PM",
                category = TimelineCategory.NIGHT,
                type = ItemType.ROUTINE,
                isCompleted = false,
                subtitle = "Hydrating toner, Retinol, Night cream"
            ),
            TimelineItem(
                id = "n2",
                title = "Sleep Target",
                timeOrDetail = "11:30 PM",
                category = TimelineCategory.NIGHT,
                type = ItemType.ROUTINE,
                isCompleted = false,
                subtitle = "Wind down & digital cutoff at 11:00 PM"
            )
        )

        fun initialPlanItems(): List<PlanItem> = listOf(
            PlanItem(
                id = "p1",
                title = "Drink Water (Morning boost)",
                time = "8:00 AM",
                type = ItemType.ROUTINE,
                isCompleted = true,
                categoryLabel = "Routine",
                priority = PlanPriority.HIGH
            ),
            PlanItem(
                id = "p2",
                title = "Morning Skincare Routine",
                time = "8:30 AM",
                type = ItemType.ROUTINE,
                isCompleted = true,
                categoryLabel = "Personal Care",
                priority = PlanPriority.MEDIUM
            ),
            PlanItem(
                id = "p3",
                title = "Client Strategy Sync",
                time = "11:30 AM",
                type = ItemType.MEETING,
                isCompleted = false,
                categoryLabel = "Meeting",
                locationOrNotes = "Video Call • 45 mins",
                priority = PlanPriority.HIGH
            ),
            PlanItem(
                id = "p4",
                title = "Phase 1 Applet Review",
                time = "1:00 PM",
                type = ItemType.TASK,
                isCompleted = false,
                categoryLabel = "Work Task",
                priority = PlanPriority.HIGH
            ),
            PlanItem(
                id = "p5",
                title = "Hydration Check-in",
                time = "4:00 PM",
                type = ItemType.REMINDER,
                isCompleted = false,
                categoryLabel = "Reminder",
                priority = PlanPriority.LOW
            ),
            PlanItem(
                id = "p6",
                title = "Full-Body Workout",
                time = "7:00 PM",
                type = ItemType.ROUTINE,
                isCompleted = false,
                categoryLabel = "Fitness",
                priority = PlanPriority.MEDIUM
            ),
            PlanItem(
                id = "p7",
                title = "Night Skincare & Wind down",
                time = "10:30 PM",
                type = ItemType.ROUTINE,
                isCompleted = false,
                categoryLabel = "Routine",
                priority = PlanPriority.MEDIUM
            )
        )

        fun initialHabits(): List<HabitItem> = listOf(
            HabitItem("h1", "Morning Hydration", true, 12, "water_drop"),
            HabitItem("h2", "Skincare Routine", true, 8, "face"),
            HabitItem("h3", "8,000 Daily Steps", false, 5, "directions_walk"),
            HabitItem("h4", "30-min Reading", true, 14, "menu_book"),
            HabitItem("h5", "Evening Workout", false, 3, "fitness_center"),
            HabitItem("h6", "Sleep by 11:30 PM", true, 6, "bedtime")
        )

        fun initialWeeklyProgress(): List<DayActivity> = listOf(
            DayActivity("Mon", 0.85f),
            DayActivity("Tue", 0.92f),
            DayActivity("Wed", 0.78f),
            DayActivity("Thu", 0.95f),
            DayActivity("Fri", 0.88f),
            DayActivity("Sat", 0.70f),
            DayActivity("Sun", 0.82f, isToday = true)
        )

        fun initialChatMessages(): List<ChatMessage> = listOf(
            ChatMessage(
                id = "msg1",
                text = "Good morning. What can I help you with today?",
                isFromNitya = true,
                timestamp = "8:00 AM"
            )
        )
    }
}
