package com.nityaone.app.ai.model

/**
 * High-level AI message model for the conversational layer.
 */
data class NityaChatMessage(
    val id: String,
    val role: MessageRole,
    val content: String,
    val createdAt: Long,
    val actionCard: AiActionCard? = null,
    val pendingConfirmation: PendingConfirmation? = null
)

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM_EVENT
}

enum class AiActionStatus {
    PENDING_CONFIRMATION,
    EXECUTED,
    REJECTED,
    UNDONE
}

data class AiActionCard(
    val actionName: String,
    val title: String,
    val details: String,
    val entityId: String? = null,
    val canUndo: Boolean = false,
    val isUndone: Boolean = false,
    val undoPayload: String? = null
)

data class PendingConfirmation(
    val confirmationId: String,
    val prompt: String,
    val actionName: String,
    val actionArgsJson: String,
    val affectedItemCount: Int = 1
)

data class AiActionResult(
    val success: Boolean,
    val actionName: String,
    val entityId: String? = null,
    val summary: String,
    val errorCode: ActionErrorCode? = null,
    val canUndo: Boolean = false,
    val undoPayload: String? = null
)

enum class ActionErrorCode {
    UNAUTHENTICATED,
    INVALID_ARGUMENTS,
    ENTITY_NOT_FOUND,
    UNAUTHORIZED_ACCESS,
    EXECUTION_FAILED,
    CONFIRMATION_REQUIRED,
    ALREADY_COMPLETED,
    OUT_OF_RANGE
}

data class ToolExecutionResult(
    val toolName: String,
    val callId: String? = null,
    val responseData: Map<String, Any?>
)
