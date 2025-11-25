package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

public interface ConversationDao {
    @Query("SELECT * FROM user")
    fun getAllConversations(): MutableList<ConversationDao?>?

    @Insert
    fun insertConversation(user: ConversationDao?)

    @Delete
    fun deleteConversation(user: ConversationDao?)

    @Update
    fun updateConversation(user: ConversationDao?)

}