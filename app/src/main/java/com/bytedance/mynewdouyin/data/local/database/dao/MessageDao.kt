package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.local.database.entity.Message

public interface MessageDao {
    @Query("SELECT * FROM user")
    fun getAllMessages(): MutableList<Message?>?

    @Insert
    fun insertMessage(user: Message?)

    @Delete
    fun deleteMessage(user: Message?)

    @Update
    fun updateMessage(user: Message?)

}