package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.respository.ConversationRepository
import com.bytedance.mynewdouyin.ui.components.ConversationListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationListViewModel @Inject constructor(
    private val repository: ConversationRepository
) : ViewModel() {

    // 对外只读的会话列表
    private val _conversations = MutableStateFlow<List<ConversationListItem>>(emptyList())
    val conversations: StateFlow<List<ConversationListItem>> = _conversations
    // 模拟加载数据
    init {
        loadInitialData()
    }

    private fun loadInitialData() {

        viewModelScope.launch {
            repository.initFromJson()
        }

        viewModelScope.launch {
            repository
                .observeConversationList()  // Flow<List<ConversationListItem>>
                .collect { list ->
                    _conversations.value = list
                }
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
