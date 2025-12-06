package com.bytedance.mynewdouyin.data.respository

import android.content.Context
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.datasource.AppJsonDataSource
import com.bytedance.mynewdouyin.data.model.OperationalMessageModel
import com.bytedance.mynewdouyin.data.local.database.converters.OperationalMessageConverter
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject

class MessageRepository @Inject constructor(
    private val appJsonDataSource: AppJsonDataSource,
    private val conversationDao: ConversationDao,
    private val userDao: UserDao,
    private val friendDao: FriendDao,
    private val messageDao: MessageDao,
    private val operationalMessageParser: OperationalMessageConverter,
    @param:dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) {

    //当前用户id
    val currentUserId: String = "user_001"

    // 消息统计方法
    fun observeDailyUnreadCount(): Flow<Int> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        return messageDao.getMessageCountByTimeRange(currentUserId, todayStart, System.currentTimeMillis())
    }

    fun observeTotalUnreadCount(): Flow<Int> {
        return messageDao.getMessageCountByStatus(currentUserId, MsgStatus.UNREAD)
    }

    fun observeTotalMessageCount(): Flow<Int> {
        return messageDao.getTotalMessageCount(currentUserId)
    }

    fun observeReadMessageCount(): Flow<Int> {
        return messageDao.getMessageCountByStatus(currentUserId, MsgStatus.READ)
    }

    fun observeConversationsWithUnread(): Flow<Int> {
        return messageDao.getUniqueConversationsWithStatus(currentUserId, MsgStatus.UNREAD)
    }

    fun observeMessageCountByType(type: MsgContentType): Flow<Int> {
        return messageDao.getMessageCountByContentType(currentUserId, type)
    }

    fun observeReadMessageCountByType(type: MsgContentType): Flow<Int> {
        return messageDao.getMessageCountByContentTypeAndStatus(currentUserId, type, MsgStatus.READ)
    }

    fun parseOperationalMessage(content: String): OperationalMessageModel {
        return operationalMessageParser.parseOperationalMessage(content)
    }
}