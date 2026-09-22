package com.nityaone.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Local-first AI Chat Conversation entity.
 * Isolated strictly by ownerUid.
 */
@Entity(
    tableName = "ai_conversations",
    indices = [
        Index(value = ["ownerUid", "updatedAt"]),
        Index(value = ["ownerUid"])
    ]
)
data class AiConversationEntity(
    @PrimaryKey
    val id: String,
    val ownerUid: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Local AI Chat Message entity.
 * Roles: "USER", "ASSISTANT", "SYSTEM_EVENT".
 * If an action was executed or proposed, stores typed action metadata.
 */
@Entity(
    tableName = "ai_chat_messages",
    indices = [
        Index(value = ["conversationId", "createdAt"]),
        Index(value = ["ownerUid", "createdAt"]),
        Index(value = ["ownerUid"])
    ]
)
data class AiChatMessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val ownerUid: String,
    val role: String, // "USER", "ASSISTANT", "SYSTEM_EVENT"
    val content: String,
    val createdAt: Long,
    val actionName: String? = null,
    val actionStatus: String? = null, // "PENDING_CONFIRMATION", "EXECUTED", "REJECTED", "UNDONE"
    val actionPayload: String? = null, // serialized JSON or compact args
    val actionResultSummary: String? = null,
    val actionEntityId: String? = null
)

/**
 * Compact AI conversation summary for cost control and prompt compaction.
 */
@Entity(
    tableName = "ai_conversation_summaries",
    indices = [
        Index(value = ["ownerUid"])
    ]
)
data class AiConversationSummaryEntity(
    @PrimaryKey
    val conversationId: String,
    val ownerUid: String,
    val summary: String,
    val updatedAt: Long
)

/**
 * Lightweight local AI usage record for cost monitoring and token metrics.
 */
@Entity(
    tableName = "ai_usage_records",
    indices = [
        Index(value = ["ownerUid", "dateEpochDay"]),
        Index(value = ["ownerUid"])
    ]
)
data class AiUsageEntity(
    @PrimaryKey
    val id: String,
    val ownerUid: String,
    val dateEpochDay: Long,
    val requestCount: Int,
    val modelName: String,
    val promptTokens: Int = 0,
    val candidateTokens: Int = 0,
    val totalTokens: Int = 0,
    val updatedAt: Long
)
