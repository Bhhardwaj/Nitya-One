package com.nityaone.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nityaone.app.data.local.entity.AiChatMessageEntity
import com.nityaone.app.data.local.entity.AiConversationEntity
import com.nityaone.app.data.local.entity.AiConversationSummaryEntity
import com.nityaone.app.data.local.entity.AiUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiChatDao {

    // Conversations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: AiConversationEntity)

    @Update
    suspend fun updateConversation(conversation: AiConversationEntity)

    @Query("SELECT * FROM ai_conversations WHERE ownerUid = :ownerUid ORDER BY updatedAt DESC")
    fun getConversations(ownerUid: String): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE id = :id LIMIT 1")
    suspend fun getConversationById(id: String): AiConversationEntity?

    @Query("SELECT * FROM ai_conversations WHERE ownerUid = :ownerUid ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestConversation(ownerUid: String): AiConversationEntity?

    @Query("DELETE FROM ai_conversations WHERE id = :id")
    suspend fun deleteConversation(id: String)

    // Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiChatMessageEntity)

    @Update
    suspend fun updateMessage(message: AiChatMessageEntity)

    @Query("UPDATE ai_chat_messages SET actionStatus = :status WHERE id = :messageId")
    suspend fun updateMessageActionStatus(messageId: String, status: String)

    @Query("SELECT * FROM ai_chat_messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun getMessages(conversationId: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages WHERE conversationId = :conversationId ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentMessagesDesc(conversationId: String, limit: Int): List<AiChatMessageEntity>

    @Query("SELECT * FROM ai_chat_messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: String): AiChatMessageEntity?

    @Query("DELETE FROM ai_chat_messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)

    // Summaries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSummary(summary: AiConversationSummaryEntity)

    @Query("SELECT * FROM ai_conversation_summaries WHERE conversationId = :conversationId LIMIT 1")
    suspend fun getSummary(conversationId: String): AiConversationSummaryEntity?

    // Usage Tracking
    @Query("SELECT * FROM ai_usage_records WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getUsageForDate(ownerUid: String, dateEpochDay: Long): AiUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUsage(usage: AiUsageEntity)

    @Query("SELECT COALESCE(SUM(requestCount), 0) FROM ai_usage_records WHERE ownerUid = :ownerUid")
    suspend fun getTotalRequests(ownerUid: String): Int
}
