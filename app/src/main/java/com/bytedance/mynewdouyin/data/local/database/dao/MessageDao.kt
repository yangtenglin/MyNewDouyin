package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.entity.Message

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
}