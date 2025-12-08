package com.bytedance.mynewdouyin.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bytedance.mynewdouyin.data.local.database.converters.DateConverters
import com.bytedance.mynewdouyin.data.local.database.converters.MessageTypeConverters
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import com.bytedance.mynewdouyin.data.local.database.migration.DatabaseMigrations.MIGRATION_8_9
import kotlin.concurrent.Volatile

@Database(
    entities = [Message::class, User::class, Conversation::class, Friend::class],
    version =  9,
    exportSchema = false
)

@TypeConverters(DateConverters::class, MessageTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun messageDao(): MessageDao
    abstract fun conversationDao(): ConversationDao
    abstract fun friendDao(): FriendDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database.db"
                )
                    .addMigrations(MIGRATION_8_9)
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
