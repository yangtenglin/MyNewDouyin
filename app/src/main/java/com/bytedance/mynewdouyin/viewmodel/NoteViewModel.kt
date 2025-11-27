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
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val otherUserRepository: OtherUserRepository
) : ViewModel() {
    private val _userId = MutableStateFlow("")
    val userId: StateFlow<String> = _userId
    val otherUser: StateFlow<OtherUserModel?> = _userId
        .flatMapLatest { id ->
            otherUserRepository.observeOtherUser(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun setUserId(id: String) {
        _userId.value = id
    }
    companion object {
        private const val TAG = "ConversationListViewModel"
    }
}