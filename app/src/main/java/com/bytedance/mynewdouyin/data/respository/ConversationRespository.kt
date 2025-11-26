package com.bytedance.mynewdouyin.data.respository

import com.bytedance.mynewdouyin.data.local.datasource.JsonConversationDataSource
import com.bytedance.mynewdouyin.ui.components.ConversationListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ConversationRepository @Inject constructor(
    private val jsonDataSource: JsonConversationDataSource
) {
    suspend fun getConversationList(): List<ConversationListItem> {
        return withContext(Dispatchers.IO) {
            jsonDataSource.loadConversationList()  // 调用DataSource读取JSON
        }
    }
}