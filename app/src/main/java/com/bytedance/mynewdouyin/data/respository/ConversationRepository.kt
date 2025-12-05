package com.bytedance.mynewdouyin.data.respository

import android.content.Context
import android.util.Log
import com.alibaba.sdk.android.oss.callback.OSSCompletedCallback
import com.alibaba.sdk.android.oss.model.GetObjectRequest
import com.alibaba.sdk.android.oss.model.GetObjectResult
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.dao.ConversationDao
import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.MessageDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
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
                    "会话${allData.conversations.size}个, " +
                    "消息${allData.messages.size}条")

            
            // 写入用户数据
            allData.users.forEach { user ->
                userDao.insertUser(user)
            }
            Log.d(TAG, "用户数据写入完成")
            
            // 写入好友数据
            allData.friends.forEach { friendDao.insert(it) }
            Log.d(TAG, "好友数据写入完成")
            
            // 写入会话数据
            allData.conversations.forEach { conversationDao.insert(it) }
            Log.d(TAG, "会话数据写入完成")
            
            // 写入消息数据
            allData.messages.forEach { messageDao.insertMessage(it) }
            Log.d(TAG, "消息数据写入完成")
            
            Log.d(TAG, "所有表数据写入数据库成功")

            
        } catch (e: Exception) {
            Log.e(TAG, "数据初始化失败: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * 异步下载用户头像到本地，并更新数据库
     */
    private suspend fun downloadAvatarAsync(ossUtil: OssUtil, user: User, avatarDir: File) = withContext(Dispatchers.IO) {
        try {
            // 从avatarUrl中提取文件名
            val fileName = user.avatarUrl.substringAfterLast("/")
            val localFilePath = File(avatarDir, fileName).absolutePath
            
            Log.d(TAG, "开始异步下载头像: ${user.avatarUrl} -> $localFilePath")

            // 先检查文件是否已经存在且有效
            val finalFile = File(localFilePath)
            if (finalFile.exists() && finalFile.length() > 0) {
                Log.d(TAG, "头像文件已存在，直接更新数据库: $localFilePath")
                userDao.updateUserAvatar(user.id, localFilePath)
                return@withContext
            }

            val urlParts = user.avatarUrl.split(".")
            val objectKey = user.avatarUrl.substringAfter(".aliyuncs.com/")
            
            val latch = java.util.concurrent.CountDownLatch(1)
            var downloadSuccess = false

            ossUtil.downloadFile(
                objectKey = objectKey,
                localFilePath = localFilePath,
                completedCallback = object : OSSCompletedCallback<GetObjectRequest, GetObjectResult> {
                    override fun onSuccess(request: GetObjectRequest?, result: com.alibaba.sdk.android.oss.model.GetObjectResult?) {
                        Log.d(TAG, "OSS下载成功回调被调用")
                        
                        // 确保文件写入完成 TODO:需完善保证逻辑
                        Thread.sleep(500)
                        
                        // 检查文件是否实际存在且有效
                        val downloadedFile = File(localFilePath)
                        if (downloadedFile.exists() && downloadedFile.length() > 0) {
                            Log.d(TAG, "文件实际写入成功: ${downloadedFile.length()} bytes")
                            downloadSuccess = true
                        } else {
                            Log.e(TAG, "文件写入失败，文件不存在或大小为0")
                            downloadSuccess = false
                        }
                        latch.countDown()
                    }
                    
                    override fun onFailure(request: GetObjectRequest?, clientException: com.alibaba.sdk.android.oss.ClientException?, serviceException: com.alibaba.sdk.android.oss.ServiceException?) {
                        val errorMsg = when {
                            clientException != null -> "客户端错误: ${clientException.message}"
                            serviceException != null -> "服务端错误: ${serviceException.message}"
                            else -> "未知错误"
                        }
                        Log.e(TAG, "头像下载失败: ${user.avatarUrl}, 错误: $errorMsg", clientException ?: serviceException)
                        downloadSuccess = false
                        latch.countDown()
                    }
                }
            )

            latch.await(15, java.util.concurrent.TimeUnit.SECONDS)

            val finalCheckFile = File(localFilePath)
            if (finalCheckFile.exists() && finalCheckFile.length() > 0) {
                Log.d(TAG, "最终检查通过，更新数据库: $localFilePath")
                userDao.updateUserAvatar(user.id, localFilePath)
            } else {
                Log.e(TAG, "最终检查失败，文件不存在或大小为0: $localFilePath")
            }
        } catch (e: Exception) {
            Log.e(TAG, "头像下载失败: ${user.avatarUrl}, 错误: ${e.message}", e)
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
}