package com.bytedance.mynewdouyin.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation

@Database(
    entities = [Message::class, User::class, Conversation::class],
    version =  1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
}