package com.bytedance.mynewdouyin.data.model

data class ConversationModel (
    val id: String,
    val avatarUrl: String,
    val personName: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isOfficial: Boolean,
    val isOnline: Boolean,


)