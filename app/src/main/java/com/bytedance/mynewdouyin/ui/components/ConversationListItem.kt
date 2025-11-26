package com.bytedance.mynewdouyin.ui.components

data class ConversationListItem(
    val id: String,
    val nickname: String,
    val note: String? = null,
    val lastMessage: String?,
    val timestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isOfficial: Boolean = false
)