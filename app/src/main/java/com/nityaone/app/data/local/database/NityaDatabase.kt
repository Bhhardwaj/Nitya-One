package com.nityaone.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nityaone.app.data.local.dao.AiChatDao
import com.nityaone.app.data.local.dao.CompletionRecordDao
import com.nityaone.app.data.local.dao.FitnessDao
import com.nityaone.app.data.local.dao.HabitDao
import com.nityaone.app.data.local.dao.HydrationDao
import com.nityaone.app.data.local.dao.NutritionDao
import com.nityaone.app.data.local.dao.PersonalCareDao
import com.nityaone.app.data.local.dao.ReminderDao
import com.nityaone.app.data.local.dao.RoutineDao
import com.nityaone.app.data.local.dao.ScheduledEventDao
import com.nityaone.app.data.local.dao.SleepDao
import com.nityaone.app.data.local.dao.TaskDao
import com.nityaone.app.data.local.dao.WeightDao
import com.nityaone.app.data.local.dao.WellnessCheckInDao
import com.nityaone.app.data.local.entity.AiChatMessageEntity
import com.nityaone.app.data.local.entity.AiConversationEntity
import com.nityaone.app.data.local.entity.AiConversationSummaryEntity
import com.nityaone.app.data.local.entity.AiUsageEntity
import com.nityaone.app.data.local.entity.CompletionRecordEntity
import com.nityaone.app.data.local.entity.CustomExerciseEntity
import com.nityaone.app.data.local.entity.CustomFoodEntity
import com.nityaone.app.data.local.entity.ExerciseSessionEntity
import com.nityaone.app.data.local.entity.HabitEntity
import com.nityaone.app.data.local.entity.HydrationSettingsEntity
import com.nityaone.app.data.local.entity.MealEntryEntity
import com.nityaone.app.data.local.entity.NutritionSettingsEntity
import com.nityaone.app.data.local.entity.PersonalCareCompletionEntity
import com.nityaone.app.data.local.entity.PersonalCareProductEntity
import com.nityaone.app.data.local.entity.PersonalCareRoutineEntity
import com.nityaone.app.data.local.entity.PersonalCareStepEntity
import com.nityaone.app.data.local.entity.ReminderEntity
import com.nityaone.app.data.local.entity.RoutineActivityEntity
import com.nityaone.app.data.local.entity.RoutineEntity
import com.nityaone.app.data.local.entity.ScheduledEventEntity
import com.nityaone.app.data.local.entity.SleepSessionEntity
import com.nityaone.app.data.local.entity.SleepSettingsEntity
import com.nityaone.app.data.local.entity.TaskEntity
import com.nityaone.app.data.local.entity.UserHeightEntity
import com.nityaone.app.data.local.entity.WaterLogEntity
import com.nityaone.app.data.local.entity.WeightEntryEntity
import com.nityaone.app.data.local.entity.WellnessCheckInEntity
import com.nityaone.app.data.local.entity.WorkoutSessionEntity
import com.nityaone.app.data.local.entity.WorkoutSetEntity
import com.nityaone.app.data.local.entity.WorkoutTemplateEntity
import com.nityaone.app.data.local.entity.WorkoutTemplateExerciseEntity

@Database(
    entities = [
        TaskEntity::class,
        ReminderEntity::class,
        ScheduledEventEntity::class,
        RoutineEntity::class,
        RoutineActivityEntity::class,
        HabitEntity::class,
        CompletionRecordEntity::class,
        HydrationSettingsEntity::class,
        WaterLogEntity::class,
        SleepSettingsEntity::class,
        SleepSessionEntity::class,
        WeightEntryEntity::class,
        UserHeightEntity::class,
        WellnessCheckInEntity::class,
        NutritionSettingsEntity::class,
        CustomFoodEntity::class,
        MealEntryEntity::class,
        CustomExerciseEntity::class,
        WorkoutTemplateEntity::class,
        WorkoutTemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        ExerciseSessionEntity::class,
        WorkoutSetEntity::class,
        PersonalCareRoutineEntity::class,
        PersonalCareStepEntity::class,
        PersonalCareProductEntity::class,
        PersonalCareCompletionEntity::class,
        AiConversationEntity::class,
        AiChatMessageEntity::class,
        AiConversationSummaryEntity::class,
        AiUsageEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class NityaDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun reminderDao(): ReminderDao
    abstract fun scheduledEventDao(): ScheduledEventDao
    abstract fun routineDao(): RoutineDao
    abstract fun habitDao(): HabitDao
    abstract fun completionRecordDao(): CompletionRecordDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun sleepDao(): SleepDao
    abstract fun weightDao(): WeightDao
    abstract fun wellnessCheckInDao(): WellnessCheckInDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun fitnessDao(): FitnessDao
    abstract fun personalCareDao(): PersonalCareDao
    abstract fun aiChatDao(): AiChatDao

    companion object {
        @Volatile
        private var INSTANCE: NityaDatabase? = null

        /**
         * Migration from Schema 1 (Phase 3 Life Engine) to Schema 2 (Phase 4 Wellness Engine).
         * Strictly non-destructive. All existing tasks, reminders, events, routines, habits,
         * and completion records are preserved untouched.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. hydration_settings
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hydration_settings` (
                        `ownerUid` TEXT NOT NULL,
                        `dailyGoalMl` INTEGER NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `reminderIntervalMinutes` INTEGER NOT NULL,
                        `reminderStartTimeMinutes` INTEGER NOT NULL,
                        `reminderEndTimeMinutes` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`ownerUid`)
                    )
                    """.trimIndent()
                )

                // 2. water_logs
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `water_logs` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `amountMl` INTEGER NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_water_logs_ownerUid_dateEpochDay` ON `water_logs` (`ownerUid`, `dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_water_logs_ownerUid_timestamp` ON `water_logs` (`ownerUid`, `timestamp`)")

                // 3. sleep_settings
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sleep_settings` (
                        `ownerUid` TEXT NOT NULL,
                        `targetDurationMinutes` INTEGER NOT NULL,
                        `preferredBedtimeMinutes` INTEGER,
                        `preferredWakeTimeMinutes` INTEGER,
                        `activeSleepTrackingStartMs` INTEGER,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`ownerUid`)
                    )
                    """.trimIndent()
                )

                // 4. sleep_sessions
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sleep_sessions` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `sleepStartEpochMs` INTEGER NOT NULL,
                        `wakeEpochMs` INTEGER NOT NULL,
                        `durationMinutes` INTEGER NOT NULL,
                        `wakeDateEpochDay` INTEGER NOT NULL,
                        `quality` TEXT,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sleep_sessions_ownerUid_wakeDateEpochDay` ON `sleep_sessions` (`ownerUid`, `wakeDateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sleep_sessions_ownerUid_sleepStartEpochMs` ON `sleep_sessions` (`ownerUid`, `sleepStartEpochMs`)")

                // 5. weight_entries
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `weight_entries` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_entries_ownerUid_timestamp` ON `weight_entries` (`ownerUid`, `timestamp`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_weight_entries_ownerUid_dateEpochDay` ON `weight_entries` (`ownerUid`, `dateEpochDay`)")

                // 6. user_height
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_height` (
                        `ownerUid` TEXT NOT NULL,
                        `heightCm` REAL NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`ownerUid`)
                    )
                    """.trimIndent()
                )

                // 7. wellness_check_ins
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wellness_check_ins` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `moodScore` INTEGER NOT NULL,
                        `energyScore` INTEGER NOT NULL,
                        `stressScore` INTEGER NOT NULL,
                        `notes` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_wellness_check_ins_ownerUid_dateEpochDay` ON `wellness_check_ins` (`ownerUid`, `dateEpochDay`)")
            }
        }

        /**
         * Migration from Schema 2 (Phase 4 Wellness Engine) to Schema 3 (Phase 5 Lifestyle Engine).
         * Strictly non-destructive. All existing tasks, reminders, events, routines, habits,
         * completions, water logs, sleep sessions, weight entries, and check-ins are preserved.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. nutrition_settings
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nutrition_settings` (
                        `ownerUid` TEXT NOT NULL,
                        `dailyCalorieGoal` INTEGER NOT NULL,
                        `proteinGoalGrams` INTEGER,
                        `carbsGoalGrams` INTEGER,
                        `fatGoalGrams` INTEGER,
                        `preferredUnitSystem` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`ownerUid`)
                    )
                    """.trimIndent()
                )

                // 2. custom_foods
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_foods` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `servingDescription` TEXT NOT NULL,
                        `calories` INTEGER NOT NULL,
                        `protein` REAL NOT NULL,
                        `carbs` REAL NOT NULL,
                        `fat` REAL NOT NULL,
                        `fiber` REAL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_foods_ownerUid_name` ON `custom_foods` (`ownerUid`, `name`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_foods_ownerUid_createdAt` ON `custom_foods` (`ownerUid`, `createdAt`)")

                // 3. meal_entries
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `meal_entries` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `foodReferenceId` TEXT,
                        `customFoodId` TEXT,
                        `manualName` TEXT NOT NULL,
                        `mealType` TEXT NOT NULL,
                        `servings` REAL NOT NULL,
                        `calories` INTEGER NOT NULL,
                        `protein` REAL NOT NULL,
                        `carbs` REAL NOT NULL,
                        `fat` REAL NOT NULL,
                        `loggedAt` INTEGER NOT NULL,
                        `localDateEpochDay` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_entries_ownerUid_localDateEpochDay` ON `meal_entries` (`ownerUid`, `localDateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_entries_ownerUid_mealType` ON `meal_entries` (`ownerUid`, `mealType`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_entries_ownerUid_loggedAt` ON `meal_entries` (`ownerUid`, `loggedAt`)")

                // 4. custom_exercises
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_exercises` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `trackingType` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_exercises_ownerUid_name` ON `custom_exercises` (`ownerUid`, `name`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_exercises_ownerUid_category` ON `custom_exercises` (`ownerUid`, `category`)")

                // 5. workout_templates
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_templates` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT,
                        `selectedDays` TEXT,
                        `reminderTimeMinutes` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_templates_ownerUid_name` ON `workout_templates` (`ownerUid`, `name`)")

                // 6. workout_template_exercises
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_template_exercises` (
                        `id` TEXT NOT NULL,
                        `templateId` TEXT NOT NULL,
                        `exerciseId` TEXT NOT NULL,
                        `exerciseName` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `targetSets` INTEGER,
                        `targetReps` INTEGER,
                        `targetDurationSeconds` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_template_exercises_templateId_orderIndex` ON `workout_template_exercises` (`templateId`, `orderIndex`)")

                // 7. workout_sessions
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_sessions` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `templateId` TEXT,
                        `name` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `endedAt` INTEGER,
                        `status` TEXT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_ownerUid_status` ON `workout_sessions` (`ownerUid`, `status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_ownerUid_dateEpochDay` ON `workout_sessions` (`ownerUid`, `dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sessions_ownerUid_startedAt` ON `workout_sessions` (`ownerUid`, `startedAt`)")

                // 8. exercise_sessions
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercise_sessions` (
                        `id` TEXT NOT NULL,
                        `workoutSessionId` TEXT NOT NULL,
                        `exerciseName` TEXT NOT NULL,
                        `exerciseReferenceId` TEXT,
                        `category` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_sessions_workoutSessionId_orderIndex` ON `exercise_sessions` (`workoutSessionId`, `orderIndex`)")

                // 9. workout_sets
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `workout_sets` (
                        `id` TEXT NOT NULL,
                        `exerciseSessionId` TEXT NOT NULL,
                        `setNumber` INTEGER NOT NULL,
                        `weightKg` REAL,
                        `reps` INTEGER,
                        `durationSeconds` INTEGER,
                        `distanceMeters` REAL,
                        `completed` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_workout_sets_exerciseSessionId_setNumber` ON `workout_sets` (`exerciseSessionId`, `setNumber`)")

                // 10. personal_care_routines
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_care_routines` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `routineType` TEXT NOT NULL,
                        `selectedDays` TEXT NOT NULL,
                        `scheduledTimeMinutes` INTEGER,
                        `reminderEnabled` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_care_routines_ownerUid_routineType` ON `personal_care_routines` (`ownerUid`, `routineType`)")

                // 11. personal_care_steps
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_care_steps` (
                        `id` TEXT NOT NULL,
                        `routineId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `productId` TEXT,
                        `notes` TEXT,
                        `enabled` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_care_steps_routineId_orderIndex` ON `personal_care_steps` (`routineId`, `orderIndex`)")

                // 12. personal_care_products
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_care_products` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `brand` TEXT,
                        `category` TEXT NOT NULL,
                        `openedDateEpochDay` INTEGER,
                        `expiryDateEpochDay` INTEGER,
                        `notes` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_care_products_ownerUid_name` ON `personal_care_products` (`ownerUid`, `name`)")

                // 13. personal_care_completions
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_care_completions` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `routineId` TEXT NOT NULL,
                        `localDateEpochDay` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_personal_care_completions_ownerUid_routineId_localDateEpochDay` ON `personal_care_completions` (`ownerUid`, `routineId`, `localDateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_care_completions_ownerUid_localDateEpochDay` ON `personal_care_completions` (`ownerUid`, `localDateEpochDay`)")
            }
        }

        /**
         * Migration from Schema 3 (Phase 5 Lifestyle Engine) to Schema 4 (Phase 6 AI Engine).
         * Strictly non-destructive. Creates local tables for AI conversations, chat messages,
         * summaries, and token/request usage tracking.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. ai_conversations
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_conversations` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_conversations_ownerUid_updatedAt` ON `ai_conversations` (`ownerUid`, `updatedAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_conversations_ownerUid` ON `ai_conversations` (`ownerUid`)")

                // 2. ai_chat_messages
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_messages` (
                        `id` TEXT NOT NULL,
                        `conversationId` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `actionName` TEXT,
                        `actionStatus` TEXT,
                        `actionPayload` TEXT,
                        `actionResultSummary` TEXT,
                        `actionEntityId` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_messages_conversationId_createdAt` ON `ai_chat_messages` (`conversationId`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_messages_ownerUid_createdAt` ON `ai_chat_messages` (`ownerUid`, `createdAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_chat_messages_ownerUid` ON `ai_chat_messages` (`ownerUid`)")

                // 3. ai_conversation_summaries
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_conversation_summaries` (
                        `conversationId` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`conversationId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_conversation_summaries_ownerUid` ON `ai_conversation_summaries` (`ownerUid`)")

                // 4. ai_usage_records
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_usage_records` (
                        `id` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `requestCount` INTEGER NOT NULL,
                        `modelName` TEXT NOT NULL,
                        `promptTokens` INTEGER NOT NULL,
                        `candidateTokens` INTEGER NOT NULL,
                        `totalTokens` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_usage_records_ownerUid_dateEpochDay` ON `ai_usage_records` (`ownerUid`, `dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_usage_records_ownerUid` ON `ai_usage_records` (`ownerUid`)")
            }
        }

        fun getInstance(context: Context): NityaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NityaDatabase::class.java,
                    "nitya_life_engine.db"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
