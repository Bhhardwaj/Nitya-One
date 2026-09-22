package com.nityaone.app.ai.orchestrator

import android.content.Context
import com.nityaone.app.ai.config.AiConfig
import com.nityaone.app.ai.context.NityaContextBuilder
import com.nityaone.app.ai.executor.NityaActionExecutor
import com.nityaone.app.ai.model.ActionErrorCode
import com.nityaone.app.ai.model.AiActionCard
import com.nityaone.app.ai.model.AiActionResult
import com.nityaone.app.ai.model.MessageRole
import com.nityaone.app.ai.model.NityaChatMessage
import com.nityaone.app.ai.model.PendingConfirmation
import com.nityaone.app.ai.registry.NityaToolRegistry
import com.nityaone.app.ai.service.AiFunctionCall
import com.nityaone.app.ai.service.NityaAiService
import com.nityaone.app.data.local.dao.AiChatDao
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.AiChatMessageEntity
import com.nityaone.app.data.local.entity.AiConversationEntity
import com.nityaone.app.data.local.entity.AiUsageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

/**
 * The Central AI Orchestrator for Nitya One.
 * Connects user intents, context construction, tool selection, action execution,
 * and offline-first Room persistence.
 */
class NityaAiOrchestrator(
    private val context: Context,
    private val aiService: NityaAiService,
    private val actionExecutor: NityaActionExecutor,
    private val database: NityaDatabase = NityaDatabase.getInstance(context),
    private val chatDao: AiChatDao = database.aiChatDao()
) {

    /**
     * Observes all messages in a conversation as domain models.
     */
    fun observeMessages(conversationId: String): Flow<List<NityaChatMessage>> {
        return chatDao.getMessages(conversationId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Ensures an active conversation exists for the user.
     */
    suspend fun getOrCreateActiveConversation(ownerUid: String): String {
        val latest = chatDao.getLatestConversation(ownerUid)
        if (latest != null) return latest.id

        val newId = UUID.randomUUID().toString()
        val conversation = AiConversationEntity(
            id = newId,
            ownerUid = ownerUid,
            title = "Nitya Conversation",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        chatDao.insertConversation(conversation)
        return newId
    }

    /**
     * Main entry point for processing user messages.
     */
    suspend fun processUserMessage(
        conversationId: String,
        userText: String,
        ownerUid: String,
        userName: String = "User",
        preferredLanguage: String = "English",
        communicationStyle: String = "Balanced"
    ): NityaChatMessage {
        val now = System.currentTimeMillis()

        // 1. Save user message locally in Room
        val userMsgId = UUID.randomUUID().toString()
        val userEntity = AiChatMessageEntity(
            id = userMsgId,
            conversationId = conversationId,
            ownerUid = ownerUid,
            role = "USER",
            content = userText.trim(),
            createdAt = now
        )
        chatDao.insertMessage(userEntity)

        // 2. Fetch recent local history
        val recentEntities = chatDao.getRecentMessagesDesc(conversationId, limit = AiConfig.MAX_HISTORY_MESSAGES)
            .reversed()
        val historyContents = NityaContextBuilder.buildHistoryContents(recentEntities)

        // 3. Build system instruction and select tools
        val systemInstruction = NityaContextBuilder.buildSystemInstruction(
            userName = userName,
            preferredLanguage = preferredLanguage,
            communicationStyle = communicationStyle
        )
        val dynamicTools = NityaToolRegistry.selectToolsForPrompt(userText)

        // 4. Call AI service
        val response = try {
            aiService.generateResponse(
                prompt = userText,
                systemInstruction = systemInstruction,
                history = historyContents,
                tools = dynamicTools
            )
        } catch (e: Exception) {
            // Graceful fallback on network or API failure
            return handleNetworkFailure(conversationId, ownerUid, e.message)
        }

        // 5. Track token and request usage locally
        recordUsage(ownerUid, response.promptTokens, response.candidateTokens, response.totalTokens)

        // 6. Handle tool executions or text response
        var actionCard: AiActionCard? = null
        var pendingConfirmation: PendingConfirmation? = null
        var finalReply = response.replyText

        if (response.functionCalls.isNotEmpty()) {
            val primaryCall = response.functionCalls.first()
            val actionResult = handleFunctionCall(primaryCall, ownerUid)

            if (actionResult.errorCode == ActionErrorCode.CONFIRMATION_REQUIRED) {
                pendingConfirmation = PendingConfirmation(
                    confirmationId = UUID.randomUUID().toString(),
                    prompt = actionResult.summary,
                    actionName = primaryCall.name,
                    actionArgsJson = primaryCall.args.toString()
                )
                finalReply = actionResult.summary
            } else if (actionResult.success) {
                actionCard = AiActionCard(
                    actionName = actionResult.actionName,
                    title = actionResult.summary,
                    details = "Action applied successfully",
                    entityId = actionResult.entityId,
                    canUndo = actionResult.canUndo,
                    isUndone = false,
                    undoPayload = actionResult.undoPayload
                )
                if (finalReply.isBlank()) {
                    finalReply = actionResult.summary
                }
            } else {
                finalReply = "I encountered an issue: ${actionResult.summary}"
            }
        }

        // 7. Persist assistant reply locally in Room
        val assistantMsgId = UUID.randomUUID().toString()
        val assistantEntity = AiChatMessageEntity(
            id = assistantMsgId,
            conversationId = conversationId,
            ownerUid = ownerUid,
            role = "ASSISTANT",
            content = finalReply,
            createdAt = System.currentTimeMillis(),
            actionName = actionCard?.actionName,
            actionStatus = if (actionCard != null) "EXECUTED" else if (pendingConfirmation != null) "PENDING_CONFIRMATION" else null,
            actionPayload = actionCard?.undoPayload,
            actionResultSummary = actionCard?.title,
            actionEntityId = actionCard?.entityId
        )
        chatDao.insertMessage(assistantEntity)

        // Update conversation updatedAt
        chatDao.getConversationById(conversationId)?.let { conv ->
            chatDao.updateConversation(conv.copy(updatedAt = System.currentTimeMillis()))
        }

        return assistantEntity.toDomain(actionCard, pendingConfirmation)
    }

    private suspend fun handleFunctionCall(call: AiFunctionCall, ownerUid: String): AiActionResult {
        val readTools = setOf(
            "get_today_overview", "get_next_item", "get_nutrition_summary",
            "get_water_status", "get_workout_status", "get_personal_care_status"
        )

        return if (call.name in readTools) {
            val readData = when (call.name) {
                "get_today_overview" -> actionExecutor.getTodayOverview(ownerUid)
                "get_next_item" -> actionExecutor.getNextItem(ownerUid)
                "get_nutrition_summary" -> actionExecutor.getNutritionSummary(ownerUid, call.args["date"]?.toString())
                "get_water_status" -> actionExecutor.getWaterStatus(ownerUid)
                "get_workout_status" -> actionExecutor.getWorkoutStatus(ownerUid)
                "get_personal_care_status" -> actionExecutor.getPersonalCareStatus(ownerUid, call.args["date"]?.toString())
                else -> emptyMap()
            }
            AiActionResult(
                success = true,
                actionName = call.name,
                summary = formatReadDataSummary(call.name, readData)
            )
        } else {
            actionExecutor.execute(call.name, call.args, ownerUid)
        }
    }

    private fun formatReadDataSummary(toolName: String, data: Map<String, Any?>): String {
        return when (toolName) {
            "get_water_status" -> {
                val intake = data["currentIntakeMl"] ?: 0
                val goal = data["dailyGoalMl"] ?: 2000
                "You have consumed $intake ml of water today out of your $goal ml goal."
            }
            "get_nutrition_summary" -> {
                val consumed = data["consumedCalories"] ?: 0
                val goal = data["dailyCalorieGoal"] ?: 2000
                val remaining = data["remainingCalories"] ?: 0
                val protein = data["consumedProteinGrams"] ?: 0
                "Today's Nutrition: $consumed / $goal kcal consumed ($remaining kcal remaining). Protein: ${protein}g."
            }
            "get_workout_status" -> {
                val hasActive = data["hasActiveWorkout"] as? Boolean ?: false
                if (hasActive) {
                    val name = data["workoutName"] ?: "Workout"
                    val sets = data["totalCompletedSets"] ?: 0
                    "Active workout '$name' is in progress with $sets sets completed."
                } else {
                    "No active workout session right now. Would you like to start one?"
                }
            }
            "get_next_item" -> {
                val title = data["title"]
                val time = data["time"]
                if (title != null) "Your next item is '$title' at $time." else "No more scheduled items for today."
            }
            else -> data.toString()
        }
    }

    /**
     * Reverts a previously executed action without making a network call.
     */
    suspend fun undoMessageAction(messageId: String, ownerUid: String): Result<String> {
        val msg = chatDao.getMessageById(messageId)
            ?: return Result.failure(IllegalArgumentException("Message not found"))

        val actionName = msg.actionName ?: return Result.failure(IllegalArgumentException("No action associated with this message"))
        val entityId = msg.actionEntityId ?: return Result.failure(IllegalArgumentException("No entity to undo"))

        val undoResult = actionExecutor.undo(actionName, entityId, msg.actionPayload, ownerUid)
        if (undoResult.isSuccess) {
            chatDao.updateMessageActionStatus(messageId, "UNDONE")
        }
        return undoResult
    }

    private suspend fun recordUsage(ownerUid: String, promptTokens: Int, candidateTokens: Int, totalTokens: Int) {
        val todayEpoch = LocalDate.now().toEpochDay()
        val existing = chatDao.getUsageForDate(ownerUid, todayEpoch)
        if (existing != null) {
            chatDao.insertOrUpdateUsage(
                existing.copy(
                    requestCount = existing.requestCount + 1,
                    promptTokens = existing.promptTokens + promptTokens,
                    candidateTokens = existing.candidateTokens + candidateTokens,
                    totalTokens = existing.totalTokens + totalTokens,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else {
            chatDao.insertOrUpdateUsage(
                AiUsageEntity(
                    id = UUID.randomUUID().toString(),
                    ownerUid = ownerUid,
                    dateEpochDay = todayEpoch,
                    requestCount = 1,
                    modelName = AiConfig.DEFAULT_MODEL,
                    promptTokens = promptTokens,
                    candidateTokens = candidateTokens,
                    totalTokens = totalTokens,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun handleNetworkFailure(conversationId: String, ownerUid: String, errorMsg: String?): NityaChatMessage {
        val fallbackText = "Nitya AI is temporarily unavailable. You can still manage your tasks, reminders, hydration, and meals directly from their respective tabs while offline."
        val assistantEntity = AiChatMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            ownerUid = ownerUid,
            role = "ASSISTANT",
            content = fallbackText,
            createdAt = System.currentTimeMillis()
        )
        chatDao.insertMessage(assistantEntity)
        return assistantEntity.toDomain()
    }
}

internal fun AiChatMessageEntity.toDomain(
    actionCard: AiActionCard? = null,
    pendingConfirmation: PendingConfirmation? = null
): NityaChatMessage {
    val roleEnum = when (this.role.uppercase()) {
        "USER" -> MessageRole.USER
        "ASSISTANT" -> MessageRole.ASSISTANT
        else -> MessageRole.SYSTEM_EVENT
    }

    val card = actionCard ?: if (actionName != null && actionResultSummary != null) {
        AiActionCard(
            actionName = actionName,
            title = actionResultSummary,
            details = if (actionStatus == "UNDONE") "Action undone" else "Applied",
            entityId = actionEntityId,
            canUndo = actionStatus == "EXECUTED",
            isUndone = actionStatus == "UNDONE",
            undoPayload = actionPayload
        )
    } else null

    return NityaChatMessage(
        id = id,
        role = roleEnum,
        content = content,
        createdAt = createdAt,
        actionCard = card,
        pendingConfirmation = pendingConfirmation
    )
}
