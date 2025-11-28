package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import kotlinx.coroutines.flow.Flow

@Dao
public interface ConversationDao {
    @Query("SELECT * FROM conversation")
    fun getAllConversations(): List<Conversation>

    @Query("SELECT * FROM conversation ORDER BY isPinned DESC, lastMessageTimestamp DESC")
    fun observeConversations(): Flow<List<Conversation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(conversation: Conversation)

    @Delete
    fun deleteConversation(conversation: Conversation)

    @Update
    fun updateConversation(conversation: Conversation)

    @Query("SELECT COUNT(*) FROM conversation")
    fun countConversations(): Int

}