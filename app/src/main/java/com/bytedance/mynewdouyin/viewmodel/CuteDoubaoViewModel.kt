package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.respository.CuteDoubaoRepository
import com.bytedance.mynewdouyin.service.CuteDoubaoService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CuteDoubaoViewModel @Inject constructor(
    private val cuteDoubaoService: CuteDoubaoService,
    private val cuteDoubaoRepository: CuteDoubaoRepository
) : ViewModel() {
    
    // 定义消息数据类
    data class MessageModel(val content: String, val isUser: Boolean)

    private val _messages = MutableStateFlow<List<MessageModel>>(mutableListOf())
    val messages: StateFlow<List<MessageModel>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // 添加欢迎消息
        _messages.value = mutableListOf(
            MessageModel("你好！我是你的AI助手，有什么可以帮你的吗？", false)
        )
    }

    fun sendMessage(text: String) {
        viewModelScope.launch {
            // 添加用户消息
            val newMessages = _messages.value.toMutableList()
            newMessages.add(MessageModel(text, true))
            _messages.value = newMessages
            _isLoading.value = true

            try {
                val friendData = cuteDoubaoRepository.getFriendData()
                val chatData = cuteDoubaoRepository.getChatData()

                val aiResponse = cuteDoubaoService.getAIResponse(text, friendData, chatData)
                newMessages.add(MessageModel(aiResponse, false))
                _messages.value = newMessages
            } catch (e: Exception) {
                newMessages.add(MessageModel("抱歉，我现在无法回答您的问题，请稍后再试。", false))
                _messages.value = newMessages
            } finally {
                _isLoading.value = false
            }
        }
    }
}