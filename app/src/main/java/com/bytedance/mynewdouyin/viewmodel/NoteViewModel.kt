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
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val otherUserRepository: OtherUserRepository
) : ViewModel() {
    private val _userId = MutableStateFlow("")
    private val _noteText = MutableStateFlow("")
    private val _phoneText = MutableStateFlow("")
    val userId: StateFlow<String> = _userId
    val noteText: StateFlow<String> = _noteText
    val phoneText: StateFlow<String> = _phoneText
    val otherUser: StateFlow<OtherUserModel?> = _userId
        .flatMapLatest { id ->
            otherUserRepository.observeOtherUser(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )



    fun updateNoteText(text: String) {
        _noteText.value = text
    }

    fun updatePhoneText(text: String) {
        _phoneText.value = text
    }

    // 验证电话号码是否有效（1开头且11位）
    fun isValidPhone(): Boolean {
        val phone = _phoneText.value
        return phone.matches(Regex("^1\\d{10}$"))
    }

    fun saveNote() {
        viewModelScope.launch {
            if (userId.value.isNotEmpty() && isValidPhone()) {
                otherUserRepository.updateNote(userId.value, _noteText.value)
                otherUserRepository.updatePhone(userId.value, _phoneText.value)
            }
        }
    }

    fun setUserId(id: String) {
        _userId.value = id
    }
    companion object {
        private const val TAG = "ConversationListViewModel"
    }
}