package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import com.bytedance.mynewdouyin.data.respository.OtherUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel 
class ConversationDetailViewModel @Inject constructor( 
    private val otherUserRepository: OtherUserRepository 
) : ViewModel(){ 
    private val _userId = MutableStateFlow("") 
    val userId: StateFlow<String> = _userId 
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
    } 
 }