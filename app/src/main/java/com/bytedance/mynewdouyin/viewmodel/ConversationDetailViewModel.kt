package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.local.database.entity.Message
import com.bytedance.mynewdouyin.data.model.OperationalMessageModel
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.data.respository.ConversationRepository
import com.bytedance.mynewdouyin.data.respository.MessageRepository
import com.bytedance.mynewdouyin.data.respository.OtherUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel 
class ConversationDetailViewModel @Inject constructor( 
    private val otherUserRepository: OtherUserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository
) : ViewModel(){ 
    private val _userId = MutableStateFlow("") 
    val userId: StateFlow<String> = _userId
    
    // 当前登录用户ID
    val currentUserId: StateFlow<String> = MutableStateFlow(conversationRepository.currentUserId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = conversationRepository.currentUserId
    ) 
    val otherUser: StateFlow<OtherUserModel?> = _userId 
        .flatMapLatest { id -> 
            if (id == "system") {
                flowOf(
                    OtherUserModel(
                        id = "system",
                        username = "system",
                        nickname = "系统消息",
                        avatar = null,
                        note = null,
                        isOfficial = true
                    )
                )
            } else {
                otherUserRepository.observeOtherUser(id) 
            }
        } 
        .stateIn( 
            scope = viewModelScope, 
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null 
        ) 
    
    fun setUserId(id: String) { 
        _userId.value = id 
        // 进入会话详情页时，将该会话的所有未读消息标记为已读
        viewModelScope.launch(Dispatchers.IO) {
            conversationRepository.markConversationMessagesAsRead(id)
        }
    } 

    /**
     * 获取当前用户与指定用户的聊天消息
     */
    fun observeMessages(): Flow<List<Message>> {
        return userId.flatMapLatest { targetUserId ->
            if (targetUserId.isNotEmpty()) {
                conversationRepository.observeMessagesByUserId(targetUserId)
            } else {
                flowOf(emptyList())
            }
        }
    }

    fun parseOperationalMessage(content: String): OperationalMessageModel {
        return messageRepository.parseOperationalMessage(content)
    }

    fun handleOperationalButtonClick(action: String, actionParams: Map<String, String>? = null) {

    }
 }