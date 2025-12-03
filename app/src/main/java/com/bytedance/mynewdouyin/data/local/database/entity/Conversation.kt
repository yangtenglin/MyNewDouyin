package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bytedance.mynewdouyin.data.enums.ConversationType

/**
 * 会话实体
 */
@Entity(
    tableName = "conversation",
    indices = [
        Index(value = ["ownerId"]),
        Index(value = ["otherUserId"]),
        Index(value = ["lastMessageTimestamp"])
    ]
    )
data class Conversation (
    @PrimaryKey
    val conversationId: String,
    val ownerId: String,
    val otherUserId: String,
    val lastMessageId: String?,
    val lastMessageContent: String?,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val conversationType: ConversationType = ConversationType.PRIVATE,
    val lastModified: Long = System.currentTimeMillis()
)