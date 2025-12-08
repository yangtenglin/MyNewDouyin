package com.bytedance.mynewdouyin.data.dispatcher

import android.util.Log
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import jakarta.inject.Inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Timer
import java.util.TimerTask
import java.util.UUID
import kotlin.random.Random


class MessageDispatcher @Inject constructor(
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao,
    private val userDao: UserDao
) {
    private var timer = Timer()

    // 消息模板列表
    private val messageTemplates = listOf(
        "分发消息测试1",
        "你好，关于合作方案已更新，请查收，是不是有很多需要展示的内容，展示不完全需要怎么处理",
        "分发消息测试3",
        "分发消息测试4？",
        "分发消息测试5",
        "你好，关于合作方案已更新，请查收，是不是有很多需要展示的内容，展示不完全需要怎么处理"
    )

    companion object{
        private const val TAG = "MessageDispatcher"
    }

    // 启动消息分发器
    fun start() {
        timer = Timer()
        timer.schedule(object : TimerTask() {
            override fun run() {
                generateAndDispatchMessage()
            }
        }, 0, 5000)
    }

    // 停止消息分发器
    fun stop() {
        timer.cancel()
    }

    // 生成并分发消息
    private fun generateAndDispatchMessage() {

        try {
            val conversations = conversationDao.getAllConversations()
            if (conversations.isEmpty()) {
                Log.d(TAG, "没有可用的会话")
                return
            }

            val randomConversation = conversations[Random.nextInt(4)]
            Log.d(TAG, "随机选择会话: ${randomConversation.conversationId}")

            val message = generateMockMessage(randomConversation)
            Log.d(TAG, "生成模拟消息: ${message.content}")

            messageDao.insertMessage(message)
            Log.d(TAG, "消息插入数据库成功")

            updateConversation(randomConversation, message)
            Log.d(TAG, "会话更新成功")

        } catch (e: Exception) {
            Log.e(TAG, "生成并分发消息失败: ${e.message}", e)
        }
    }

    // 生成模拟消息
    private fun generateMockMessage(conversation: Conversation): Message {
        val content = messageTemplates[Random.nextInt(messageTemplates.size)]
        val isIncoming = true

        val senderId = if (isIncoming) {
            conversation.otherUserId
        } else {
            conversation.ownerId
        }
        
        val recipientId = if (isIncoming) {
            conversation.ownerId
        } else {
            conversation.otherUserId
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val contentWithDate = "[$currentDate] $content"

        return Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversation.conversationId,
            senderId = senderId,
            recipientId = recipientId,
            contentType = MsgContentType.TEXT,
            content = contentWithDate,
            timestamp = System.currentTimeMillis(),
            status = MsgStatus.UNREAD
        )
    }

    private fun updateConversation(conversation: Conversation, message: Message) {
        // 获取所有与会话ID相关的会话记录
        val allConversations = conversationDao.getAllConversations()
        val relatedConversations = allConversations.filter { it.conversationId == conversation.conversationId }
        
        relatedConversations.forEach { conv ->
            val currentUnreadCount = allConversations.find {
                it.conversationId == conversation.conversationId && 
                it.ownerId == conv.ownerId 
            }?.unreadCount ?: 0

            val newUnreadCount = if (message.status == MsgStatus.UNREAD && message.recipientId == conv.ownerId) {
                currentUnreadCount + 1
            } else {
                currentUnreadCount
            }
            
            val updatedConversation = conv.copy(
                lastMessageId = message.id,
                lastMessageContent = message.content,
                lastMessageTimestamp = message.timestamp,
                unreadCount = newUnreadCount,
                lastModified = System.currentTimeMillis()
            )

            conversationDao.updateConversation(updatedConversation)
        }
    }
}