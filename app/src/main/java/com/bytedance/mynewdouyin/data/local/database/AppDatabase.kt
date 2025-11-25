package com.bytedance.mynewdouyin.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bytedance.mynewdouyin.data.local.database.converters.DateConverters
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.local.database.entity.User
import kotlin.concurrent.Volatile

@Database(
    entities = [Message::class, User::class, Conversation::class],
    version =  1,
    exportSchema = false
)

@TypeConverters(DateConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun messageDao(): MessageDao
    abstract fun ConversationDao(): ConversationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}