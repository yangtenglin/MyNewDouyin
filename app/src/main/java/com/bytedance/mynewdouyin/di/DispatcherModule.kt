package com.bytedance.mynewdouyin.di


import com.bytedance.mynewdouyin.data.dispatcher.MessageDispatcher
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {
    @Provides
    @Singleton
    fun provideMessageDispatcher(
        messageDao: MessageDao,
        conversationDao: ConversationDao,
        userDao: UserDao
    ): MessageDispatcher {
        return MessageDispatcher(messageDao, conversationDao, userDao)
    }
}