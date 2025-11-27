package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.respository.ConversationRepository
import com.bytedance.mynewdouyin.data.model.ConversationModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationListViewModel @Inject constructor(
    private val repository: ConversationRepository
) : ViewModel() {

    companion object {
        private const val TAG = "ConversationListViewModel"
    }

    // 会话列表
    private val _conversations = MutableStateFlow<List<ConversationModel>>(emptyList())
    val conversations: StateFlow<List<ConversationModel>> = _conversations
    
    // 加载状态
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    // 刷新状态
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing
    
    // 加载数据
    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        // 初始化表数据
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.initAllTablesFromJson()
            } finally {
                _isLoading.value = false
            }
        }

        viewModelScope.launch {
            repository
                .observeConversationList()  // Flow<List<ConversationModel>>
                .collect { list ->
                    _conversations.value = list
                }
        }
    }

    // 下拉到底部时加载更多
    fun loadMore() {

        // 避免重复加载
        if (_isLoading.value) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val current = _conversations.value
                val nextId = (current.size + 1).toString()
                // 模拟网络延迟
                kotlinx.coroutines.delay(500)
                _conversations.value = current + ConversationModel(
                    conversationId = nextId,
                    otherUserId = nextId,
                    nickname = "新好友 $nextId",
                    note = null,
                    lastMessage = "新消息",
                    lastMessageTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    isPinned = false,
                    isOfficial = false,
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    // TODO：点击会话，跳转到进入备注页
    fun onItemClick(id: String) {

    }
    
    // 下拉刷新
    fun onRefresh() {
        // 避免重复刷新
        if (_isRefreshing.value) return
        
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                // 模拟网络延迟
                kotlinx.coroutines.delay(1000)
                // 重新加载数据
                loadInitialData()
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
