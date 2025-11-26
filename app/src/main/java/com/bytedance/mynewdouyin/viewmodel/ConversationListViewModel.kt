package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.ui.components.ConversationListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ConversationListViewModel : ViewModel() {

    // 对外只读的会话列表
    private val _conversations = MutableStateFlow<List<ConversationListItem>>(emptyList())
    val conversations: StateFlow<List<ConversationListItem>> = _conversations

    // 模拟加载数据
    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _conversations.value = listOf(
                ConversationListItem(
                    id = "1",
                    nickname = "好友 A",
                    lastMessage = "最近怎么样？",
                    timestamp = System.currentTimeMillis(),
                    unreadCount = 2
                ),
                ConversationListItem(
                    id = "2",
                    nickname = "好友 B",
                    lastMessage = "一起玩游戏吗？",
                    timestamp = System.currentTimeMillis() - 60_000,
                    unreadCount = 0
                )
            )
        }
    }

    // 下拉到底部时加载更多
    fun loadMore() {
        viewModelScope.launch {
            val current = _conversations.value
            val nextId = (current.size + 1).toString()
            _conversations.value = current + ConversationListItem(
                id = nextId,
                nickname = "新好友 $nextId",
                lastMessage = "新消息",
                timestamp = System.currentTimeMillis(),
                unreadCount = 0
            )
        }
    }

    // TODO：点击会话，跳转到进入备注页
    fun onItemClick(id: String) {

    }
}
