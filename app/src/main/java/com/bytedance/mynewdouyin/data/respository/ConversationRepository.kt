package com.bytedance.mynewdouyin.data.respository

import android.content.Context
import android.util.Log
import com.alibaba.sdk.android.oss.callback.OSSCompletedCallback
import com.alibaba.sdk.android.oss.model.GetObjectRequest
import com.alibaba.sdk.android.oss.model.GetObjectResult
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.enums.ConversationType
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.bytedance.mynewdouyin.data.local.datasource.AppJsonDataSource
import com.bytedance.mynewdouyin.data.model.ConversationModel
import com.bytedance.mynewdouyin.utils.OssUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import javax.inject.Inject

class ConversationRepository @Inject constructor(
    private val appJsonDataSource: AppJsonDataSource,
    private val conversationDao: ConversationDao,
    private val userDao: UserDao,
    private val friendDao: FriendDao,
    private val messageDao: MessageDao,
    @param:dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) {

    //当前用户id
    val currentUserId: String = "user_001"

    companion object {
        private const val TAG = "ConversationRepository"
    }

    /**
     * 检查数据库是否已经有数据
     */
    suspend fun isDatabaseEmpty(): Boolean = withContext(Dispatchers.IO) {
        return@withContext conversationDao.countConversations() == 0
    }

    /**
     * 从app_data.json读取数据并存入数据库
     */
    suspend fun initAllTablesFromJson() = withContext(Dispatchers.IO) {
        try {
            // 加载JSON数据
            val allData = appJsonDataSource.loadAllData()
            
            Log.d(TAG, "成功读取到所有表数据: 用户${allData.users.size}个, " +
                    "好友${allData.friends.size}个, " +
                    "消息${allData.messages.size}条")

            allData.users.forEach { user ->
                userDao.insertUser(user)
            }
            Log.d(TAG, "用户数据写入完成")
            
            allData.friends.forEach { friendDao.insert(it) }
            Log.d(TAG, "好友数据写入完成")
            
            createConversationsFromFriends(allData.friends)
            Log.d(TAG, "从好友关系创建会话完成")
            
            val processedMessages = allData.messages.map { message ->
                val conversationId = generateConversationId(message.recipientId, message.senderId)
                message.copy(conversationId = conversationId)
            }

            processedMessages.forEach { messageDao.insertMessage(it) }
            Log.d(TAG, "消息数据写入完成")
            
            updateConversationsFromMessages(processedMessages)
            Log.d(TAG, "根据消息更新会话完成")
            
            Log.d(TAG, "所有表数据写入数据库成功")

            
        } catch (e: Exception) {
            Log.e(TAG, "数据初始化失败: ${e.message}", e)
            throw e
        }
    }

    /**
     * 从好友关系创建单一会话
     */
    private suspend fun createConversationsFromFriends(friends: List<Friend>) = withContext(Dispatchers.IO) {
        val conversations = mutableListOf<Conversation>()
        val existingConversations = mutableSetOf<String>()

        // 为每个好友关系创建单一会话
        friends.forEach { friend ->
            val conversationId = generateConversationId(friend.ownerId, friend.friendId)

            if (!existingConversations.contains(conversationId)) {
                existingConversations.add(conversationId)

                conversations.add(Conversation(
                    conversationId = conversationId,
                    ownerId = friend.ownerId,
                    otherUserId = friend.friendId,
                    lastMessageId = null,
                    lastMessageContent = null,
                    lastMessageTimestamp = 0L,
                    unreadCount = 0,
                    isPinned = false,
                    conversationType = ConversationType.PRIVATE,
                    lastModified = System.currentTimeMillis()
                ))
            }
        }

        conversations.forEach { conversation ->
            conversationDao.insert(conversation)
        }

        Log.d(TAG, "从好友关系创建了 ${conversations.size} 个会话记录")
    }

    /**
     * 根据消息更新会话信息
     */
    private suspend fun updateConversationsFromMessages(messages: List<Message>) = withContext(Dispatchers.IO) {

        val messagesByConversation = messages.groupBy { it.conversationId }

        val allConversations = conversationDao.getAllConversations()
        
        messagesByConversation.forEach { (conversationId, conversationMessages) ->

            val latestMessage = conversationMessages.maxByOrNull { it.timestamp } ?: return@forEach

            val relatedConversations = allConversations.filter { it.conversationId == conversationId }
            
            relatedConversations.forEach { conversation ->
                val unreadCount = conversationMessages.count { msg ->
                    msg.status == MsgStatus.UNREAD && msg.recipientId == conversation.ownerId
                }
                
                val displayContent = when (latestMessage.contentType) {
                    MsgContentType.IMAGE -> "[图片]"
                    MsgContentType.VIDEO -> "[视频]"
                    MsgContentType.VOICE -> "[语音]"
                    MsgContentType.OPERATIONAL -> "[需要操作]"
                    else -> latestMessage.content
                }

                conversationDao.updateConversation(conversation.copy(
                    lastMessageId = latestMessage.id,
                    lastMessageContent = displayContent,
                    lastMessageTimestamp = latestMessage.timestamp,
                    unreadCount = unreadCount,
                    lastModified = System.currentTimeMillis()
                ))
            }
        }
        
        Log.d(TAG, "根据消息更新了会话")
    }
    
    /**
     * 生成会话ID
     */
    private fun generateConversationId(userId1: String, userId2: String): String {
        val sortedIds = listOf(userId1, userId2).sorted()
        return "conv_${sortedIds[0]}_${sortedIds[1]}"
    }

    /**
     * 会话列表
     */
    fun observeConversationList(): Flow<List<ConversationModel>> {
        val convFlow = conversationDao.observeConversations()
        val userFlow = userDao.observeUsers()
        val friendFlow = friendDao.observeFriends(currentUserId)

        return combine(convFlow, userFlow, friendFlow) { conversations, users, friends ->
            val userMap = users.associateBy { it.id }
            val friendMap = friends.associateBy { it.friendId }

            conversations.map { conv ->
                val user = userMap[conv.otherUserId]
                val friendNote = friendMap[conv.otherUserId]?.note
                ConversationModel.fromEntity(conv, user, friendNote)
            }
        }
    }

    /**
     * 分页获取会话列表
     */
    suspend fun getConversationsByPage(offset: Int, limit: Int): List<ConversationModel> = withContext(Dispatchers.IO) {
        val conversations = conversationDao.getConversationsByPage(offset, limit)
        val users = userDao.getAllUsers()
        val friends = friendDao.getFriendsList(currentUserId)
        
        val userMap = users.associateBy { it?.id }
        val friendMap = friends.associateBy { it.friendId }
        
        return@withContext conversations.map { conv ->
            val user = userMap[conv.otherUserId]
            val friendNote = friendMap[conv.otherUserId]?.note
            ConversationModel.fromEntity(conv, user, friendNote)
        }
    }

    /**
     * 将指定会话的所有未读消息标记为已读
     */
    suspend fun markConversationMessagesAsRead(otherUserId: String) = withContext(Dispatchers.IO) {
        try {
            val conversationId = conversationDao.getConversationIdByOwnerIdAndOtherUserId(currentUserId, otherUserId)
            if (conversationId != null) {
                messageDao.updateMessagesStatus(conversationId, MsgStatus.UNREAD, MsgStatus.READ)
                conversationDao.resetUnreadCount(conversationId)
                Log.d(TAG, "会话 $conversationId 的所有未读消息已标记为已读并重置未读计数")
            }
        } catch (e: Exception) {
            Log.e(TAG, "将未读消息标记为已读失败: ${e.message}", e)
        }
    }

    /**
     * 获取指定用户的聊天消息
     */
    fun observeMessagesByUserId(otherUserId: String) = conversationDao
        .observeConversationIdByOwnerIdAndOtherUserId(currentUserId, otherUserId)
        .flatMapLatest { conversationId ->
            if (conversationId != null) {
                messageDao.observeMessagesByConversationId(conversationId)
            } else {
                flowOf(emptyList())
            }
        }

    /**
     * 获取指定会话的聊天消息
     */
    suspend fun getMessagesByConversationId(conversationId: String) = withContext(Dispatchers.IO) {
        messageDao.getMessagesByConversationId(conversationId)
    }
    

    /**
     * 根据单条消息更新会话
     */
    private suspend fun updateConversationFromMessage(message: Message) {
        val relatedConversations = conversationDao.getAllConversations().filter {
            it.conversationId == message.conversationId
        }
        
        relatedConversations.forEach { conv ->

            val unreadCount = messageDao.getUnreadMessageCountByConversationIdAndUserId(
                message.conversationId, conv.ownerId
            )

            val displayContent = when (message.contentType) {
                MsgContentType.IMAGE -> "[图片]"
                MsgContentType.VIDEO -> "[视频]"
                MsgContentType.VOICE -> "[语音]"
                MsgContentType.OPERATIONAL -> "[需要操作]"
                else -> message.content
            }
            
            conversationDao.updateConversation(conv.copy(
                lastMessageId = message.id,
                lastMessageContent = displayContent,
                lastMessageTimestamp = message.timestamp,
                unreadCount = unreadCount,
                lastModified = System.currentTimeMillis()
            ))
        }
    }
}