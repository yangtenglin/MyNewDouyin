package com.bytedance.mynewdouyin.di

import android.content.Context
import androidx.room.Room
import com.bytedance.mynewdouyin.data.local.database.AppDatabase
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.enums.ConversationType
import com.bytedance.mynewdouyin.data.enums.ConversationTypeAdapter
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgContentTypeAdapter
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.enums.MsgStatusAdapter
import com.bytedance.mynewdouyin.data.enums.UserType
import com.bytedance.mynewdouyin.data.enums.UserTypeAdapter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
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
    fun provideGson(): Gson {
        return GsonBuilder()
            .registerTypeAdapter(MsgContentType::class.java, MsgContentTypeAdapter())
            .registerTypeAdapter(UserType::class.java, UserTypeAdapter())
            .registerTypeAdapter(ConversationType::class.java, ConversationTypeAdapter())
            .registerTypeAdapter(MsgStatus::class.java, MsgStatusAdapter())
            .create()
    }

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