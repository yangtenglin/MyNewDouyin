package com.bytedance.mynewdouyin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bytedance.mynewdouyin.data.enums.UserType
import com.bytedance.mynewdouyin.data.local.database.entity.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {
    // 当前用户信息
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    // 加载状态
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadCurrentUser()
    }

    // 加载当前用户信息
    fun loadCurrentUser() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val mockUser = User(
                    id = "1",
                    username = "current_user",
                    nickname = "我的抖音",
                    douyinNumber = "1234567890",
                    phone = "13800138000",
                    avatarUrl = "",
                    userType = UserType.NORMAL_USER,
                    sex = 1,
                    isStranger = false
                )
                _currentUser.value = mockUser
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateUserInfo(
        nickname: String? = null,
        avatarUrl: String? = null
    ) {
        viewModelScope.launch {
            val current = _currentUser.value
            if (current != null) {
                _currentUser.value = current.copy(
                    nickname = nickname ?: current.nickname,
                    avatarUrl = avatarUrl ?: current.avatarUrl
                )
            }
        }
    }
}
