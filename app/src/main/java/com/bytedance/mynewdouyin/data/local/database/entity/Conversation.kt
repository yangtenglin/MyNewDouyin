package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation")
data class Conversation (
    @PrimaryKey
    val conversationId: String,
    val userId: String,
    val lastMessageId: String?,
    val lastMessageContent: String?,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)