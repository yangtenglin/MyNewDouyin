package com.bytedance.mynewdouyin.data.respository

import android.util.Log
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.local.datasource.AppJsonDataSource
import com.bytedance.mynewdouyin.data.model.ConversationModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ConversationRepository @Inject constructor(
    private val appJsonDataSource: AppJsonDataSource,
    private val conversationDao: ConversationDao,
    private val userDao: UserDao,
    private val friendDao: FriendDao,
    private val messageDao: MessageDao
) {

    //当前用户id
    private val currentUserId: String = "user_001"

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
                    "会话${allData.conversations.size}个, " +
                    "消息${allData.messages.size}条")
            
            // 2. 写入用户数据
            allData.users.forEach { userDao.insertUser(it) }
            Log.d(TAG, "用户数据写入完成")
            
            // 3. 写入好友数据
            allData.friends.forEach { friendDao.insert(it) }
            Log.d(TAG, "好友数据写入完成")
            
            // 4. 写入会话数据
            allData.conversations.forEach { conversationDao.insert(it) }
            Log.d(TAG, "会话数据写入完成")
            
            // 5. 写入消息数据
            allData.messages.forEach { messageDao.insertMessage(it) }
            Log.d(TAG, "消息数据写入完成")
            
            Log.d(TAG, "所有表数据写入数据库成功")
        } catch (e: Exception) {
            Log.e(TAG, "数据初始化失败: ${e.message}", e)
            throw e
        }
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
}