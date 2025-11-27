package com.bytedance.mynewdouyin.di

import android.content.Context
import androidx.room.Room
import com.bytedance.mynewdouyin.data.local.database.AppDatabase
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_database.db"
        )
            .fallbackToDestructiveMigration() //TODO：临时迁移
            .build()

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    fun provideConversationDao(db: AppDatabase): ConversationDao =
        db.conversationDao()

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao =
        db.userDao()

    @Provides
    fun provideFriendDao(db: AppDatabase): FriendDao =
        db.friendDao()

    @Provides
    fun provideMessageDao(db: AppDatabase): MessageDao =
        db.messageDao()
}