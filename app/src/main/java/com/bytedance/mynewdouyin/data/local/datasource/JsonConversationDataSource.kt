package com.bytedance.mynewdouyin.data.local.datasource

import android.content.Context
import com.bytedance.mynewdouyin.R
import com.bytedance.mynewdouyin.ui.components.ConversationListItem
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class JsonConversationDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
     private val gson: Gson
) {
    fun loadConversationList(): List<ConversationListItem> {
        // 读取JSON文件
        val jsonString = context.resources.openRawResource(R.raw.conversation_list)
            .bufferedReader()
            .use { it.readText() }

        // 解析为ConversationListItem列表
        val listType = object : TypeToken<List<ConversationListItem>>() {}.type
        return gson.fromJson(jsonString, listType)
    }
}