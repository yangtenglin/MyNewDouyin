package com.bytedance.mynewdouyin.data.local.datasource

import android.content.Context
import com.bytedance.mynewdouyin.R
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 处理JSON数据，包含用户、好友、会话和消息
 */
class AppJsonDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val gson: Gson
) {
    
    /**
     * 加载所有表的JSON数据
     */
    suspend fun loadAllData(): AppData = withContext(Dispatchers.IO) {
        val jsonString = context.resources.openRawResource(R.raw.app_data)
            .bufferedReader()
            .use { it.readText() }

        gson.fromJson(jsonString, AppData::class.java)?: AppData()
    }
}

/**
 * 数据模型
 */
data class AppData(
    val users: List<User> = emptyList(),
    val friends: List<Friend> = emptyList(),
    val conversations: List<Conversation> = emptyList(),
    val messages: List<Message> = emptyList()
)