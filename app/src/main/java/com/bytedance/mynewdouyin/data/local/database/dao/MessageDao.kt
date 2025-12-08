package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import kotlinx.coroutines.flow.Flow

@Dao
public interface MessageDao {
    @Query("SELECT * FROM message")
    fun getAllMessages(): List<Message>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMessage(message: Message)

    @Delete
    fun deleteMessage(message: Message)

    @Update
    fun updateMessage(message: Message)

    @Query("UPDATE message SET status = :status WHERE conversationId = :conversationId AND status = :oldStatus")
    fun updateMessagesStatus(conversationId: String, oldStatus: MsgStatus, status: MsgStatus)

    @Query("SELECT * FROM message WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesByConversationId(conversationId: String): List<Message>

    @Query("SELECT * FROM message WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeMessagesByConversationId(conversationId: String): Flow<List<Message>>

    // 统计查询方法
    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND status = :status")
    fun getMessageCountByStatus(userId: String, status: MsgStatus): Flow<Int>

    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND timestamp BETWEEN :startTime AND :endTime")
    fun getMessageCountByTimeRange(userId: String, startTime: Long, endTime: Long): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND timestamp BETWEEN :startTime AND :endTime AND status = :status")
    fun getMessageCountByTimeRangeAndStatus(userId: String, startTime: Long, endTime: Long, status: MsgStatus): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND timestamp >= :todayStart AND status = :status")
    fun getUnreadMessagesByDateRange(userId: String, todayStart: Long, status: MsgStatus = MsgStatus.UNREAD): Flow<Int>

    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND contentType = :contentType")
    fun getMessageCountByContentType(userId: String, contentType: MsgContentType): Flow<Int>

    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId AND contentType = :contentType AND status = :status")
    fun getMessageCountByContentTypeAndStatus(userId: String, contentType: MsgContentType, status: MsgStatus): Flow<Int>

    @Query("SELECT COUNT(*) FROM message WHERE recipientId = :userId")
    fun getTotalMessageCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT conversationId) FROM message WHERE recipientId = :userId AND status = :status")
    fun getUniqueConversationsWithStatus(userId: String, status: MsgStatus): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM message WHERE conversationId = :conversationId AND recipientId = :userId AND status = :status")
    fun getUnreadMessageCountByConversationIdAndUserId(conversationId: String, userId: String, status: MsgStatus = MsgStatus.UNREAD): Int
}