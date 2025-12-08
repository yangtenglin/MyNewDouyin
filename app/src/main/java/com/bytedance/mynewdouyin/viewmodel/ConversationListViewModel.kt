package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.dispatcher.MessageDispatcher
import com.bytedance.mynewdouyin.data.respository.ConversationRepository
import com.bytedance.mynewdouyin.data.respository.MessageRepository
import com.bytedance.mynewdouyin.data.model.ConversationModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationListViewModel @Inject constructor(
    private val repository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val messageDispatcher: MessageDispatcher
) : ViewModel() {

    companion object {
        private const val TAG = "ConversationListViewModel"
        private const val PAGE_SIZE = 20
    }

    // 上滑刷新Toast
    private val _conversations = MutableStateFlow<List<ConversationModel>>(emptyList())
    val conversations: StateFlow<List<ConversationModel>> = _conversations

    // 会话列表
    private val _showToast = MutableStateFlow(false)
    val showToast: StateFlow<Boolean> = _showToast
    
    // 加载状态
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    // 刷新状态
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing
    
    // 分页
    private val _currentPage = MutableStateFlow(0)
    private val _hasMore = MutableStateFlow(true)
    val hasMore: StateFlow<Boolean> = _hasMore
    
    // 消息分发器状态
    private val _isDispatcherRunning = MutableStateFlow(false) // 默认关闭
    val isDispatcherRunning: StateFlow<Boolean> = _isDispatcherRunning
    
    // 今日未读消息数
    val dailyUnreadCount: StateFlow<Int> = messageRepository.observeDailyUnreadCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    // 加载数据
    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        // 初始化表数据 - 只在数据库为空时执行一次
        viewModelScope.launch {
            try {
                _isLoading.value = true
                // 检查数据库是否已经有数据，如果没有则初始化
                if (repository.isDatabaseEmpty()) {
                    repository.initAllTablesFromJson()
                }
            } finally {
                _isLoading.value = false
            }
        }

        // 持续监听数据库中的会话列表变化
        viewModelScope.launch {
            repository
                .observeConversationList()  // Flow<List<ConversationModel>>
                .collect { list ->
                    _conversations.value = list
                    _currentPage.value = 1 // 重置当前页码
                    _hasMore.value = list.size >= PAGE_SIZE // 检查是否有更多数据
                }
            }
        }

    // 下拉到底部时加载更多
    fun loadMore() {
        // 避免重复加载
        if (_isLoading.value || !_hasMore.value) return
        
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val nextPage = _currentPage.value + 1
                val offset = (nextPage - 1) * PAGE_SIZE
                val moreConversations = repository.getConversationsByPage(offset, PAGE_SIZE)
                
                if (moreConversations.isNotEmpty()) {
                    _conversations.value += moreConversations
                    _currentPage.value = nextPage
                    _hasMore.value = moreConversations.size >= PAGE_SIZE
                } else {
                    _hasMore.value = false
                }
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
                // 重置分页状态
                _currentPage.value = 0
                _hasMore.value = true
                
                // 重新加载初始数据
                val initialConversations = repository.getConversationsByPage(0, PAGE_SIZE)
                _conversations.value = initialConversations
                _currentPage.value = 1
                _hasMore.value = initialConversations.size >= PAGE_SIZE
                
                // 延迟500ms再结束刷新状态，优化动画效果
                kotlinx.coroutines.delay(500)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun resetToastState() {
        _showToast.value = false
    }
    
    // 切换消息分发器开关状态
    fun toggleMessageDispatcher() {
        _isDispatcherRunning.value = !_isDispatcherRunning.value
        if (_isDispatcherRunning.value) {
            messageDispatcher.start()
        } else {
            messageDispatcher.stop()
        }
    }
    
    // 清空会话数据，用于模拟无数据情况
    fun clearConversations() {
        viewModelScope.launch {
            _conversations.value = emptyList()
        }
    }
}
