package com.bytedance.mynewdouyin.data.dispatcher

import android.R.attr.tag
import android.util.Log
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import jakarta.inject.Inject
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
        }, 0, 10000)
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
            "user_001"
        }

        return Message(
            id = UUID.randomUUID().toString(),
            ownerId = "user_001",
            conversationId = conversation.conversationId,
            senderId = senderId,
            contentType = MsgContentType.TEXT,
            content = content,
            timestamp = System.currentTimeMillis(),
            status = MsgStatus.UNREAD
        )
    }

    private fun updateConversation(conversation: Conversation, message: Message) {
        // 查询当前会话的最新状态
        val latestConversations = conversationDao.getAllConversations()
        val latestConversation = latestConversations.find { it.conversationId == conversation.conversationId } ?: conversation
        
        val updatedConversation = latestConversation.copy(
            lastMessageId = message.id.toString(),
            lastMessageContent = message.content,
            lastMessageTimestamp = message.timestamp,
            unreadCount = latestConversation.unreadCount + 1,
            lastModified = System.currentTimeMillis()
        )

        // 更新数据库
        conversationDao.updateConversation(updatedConversation)
    }
}