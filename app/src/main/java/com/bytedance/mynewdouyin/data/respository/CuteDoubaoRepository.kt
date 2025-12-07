package com.bytedance.mynewdouyin.data.respository

import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CuteDoubaoRepository @Inject constructor(
    private val friendDao: FriendDao,
    private val userDao: UserDao,
    private val messageDao: MessageDao
) {

    // 当前用户ID
    private val currentUserId = "user_001"

    /**
     * 获取好友数据，用于AI分析
     */
    suspend fun getFriendData(): String {
        return withContext(Dispatchers.IO) {
            try {
                val friends = friendDao.getFriendsList(currentUserId)

                val friendData = StringBuilder()
                friendData.append("好友数量：${friends.size}\n")
                friends.forEachIndexed { index, friend ->
                    friendData.append("${index + 1}. ${friend.friendId} (备注：${friend.note ?: "无"})\n")
                }
                
                friendData.toString()
            } catch (e: Exception) {
                ""
            }
        }
    }

    /**
     * 获取聊天数据，用于AI分析
     */
    suspend fun getChatData(): String {
        return withContext(Dispatchers.IO) {
            try {
                val allMessages = messageDao.getAllMessages()

                val recentMessages = allMessages
                    .sortedByDescending { it.timestamp }
                    .take(20)
                    .reversed()

                val chatData = StringBuilder()
                chatData.append("最近聊天消息：\n")
                recentMessages.forEachIndexed { index, message ->
                    val senderType = if (message.senderId == currentUserId) "我" else "对方"
                    val content = when (message.contentType.value) {
                        "image" -> "[图片]"
                        "voice" -> "[语音]"
                        "video" -> "[视频]"
                        else -> message.content
                    }
                    chatData.append("${index + 1}. $senderType：$content\n")
                }
                
                chatData.toString()
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }
}