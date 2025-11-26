package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 会话实体
 */
@Entity(tableName = "conversation")
data class Conversation (
    @PrimaryKey
    val conversationId: String,
    val otherUserId: String,
    val lastMessageId: String?,
    val lastMessageContent: String?,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isOfficial: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)