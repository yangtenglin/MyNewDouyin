package com.bytedance.mynewdouyin.data.respository

import android.util.Log
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.bytedance.mynewdouyin.data.local.datasource.JsonConversationDataSource
import com.bytedance.mynewdouyin.ui.components.ConversationListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ConversationRepository @Inject constructor(
    private val jsonDataSource: JsonConversationDataSource,
    private val conversationDao: ConversationDao,
    private val userDao: UserDao,
    private val friendDao: FriendDao
) {

    //当前用户id
    private val currentUserId: String = "1"

    companion object {
        private const val TAG = "ConversationRepository"
    }

    /**
     * 读取JSON数据存入数据库表
     */
    suspend fun initFromJson() = withContext(Dispatchers.IO) {
        val jsonList = jsonDataSource.loadConversationList()
        Log.d(TAG,"成功读取到数据")
        val entities = jsonList.map { it.toEntity() }
        entities.forEach { conversationDao.insert(it) }
        Log.d(TAG,"成功写入到数据库")
    }

    /**
     * 提供给ViewModel的会话列表
     */
    fun observeConversationList(): Flow<List<ConversationListItem>> {
        val convFlow = conversationDao.observeConversations()
        val userFlow = userDao.observeUsers()
        val friendFlow = friendDao.observeFriends(currentUserId)

        return combine(convFlow, userFlow, friendFlow) { conversations, users, friends ->
            val userMap = users.associateBy { it.id }
            val friendMap = friends.associateBy { it.friendId }

            conversations.map { conv ->
                val user = userMap[conv.otherUserId]
                val friend = friendMap[conv.otherUserId]
                conv.toUiModel(user = user, friendNote = friend?.note)
            }
        }
    }
}

/**
 * Conversation -> UI 模型
 */
private fun Conversation.toUiModel(
    user: User?,
    friendNote: String?
): ConversationListItem =
    ConversationListItem(
        id = conversationId,
        nickname = user?.nickname ?: otherUserId,
        note = friendNote,
        lastMessage = lastMessageContent,
        timestamp = lastMessageTimestamp,
        unreadCount = unreadCount,
        isPinned = isPinned,
        isOfficial = isOfficial
    )

/**
 * JSON 里的 ConversationListItem -> Conversation
 */
private fun ConversationListItem.toEntity(): Conversation =
    Conversation(
        conversationId = id,
        otherUserId = id,
        lastMessageId = null,
        lastMessageContent = lastMessage,
        lastMessageTimestamp = timestamp,
        unreadCount = unreadCount,
        isPinned = isPinned,
        isMuted = false,
        isOfficial = isOfficial
    )
