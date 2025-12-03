package com.bytedance.mynewdouyin.data.model

import com.bytedance.mynewdouyin.data.enums.ConversationType
import com.bytedance.mynewdouyin.data.local.database.entity.Conversation
import com.bytedance.mynewdouyin.data.local.database.entity.User
import com.bytedance.mynewdouyin.utils.toMessageTime

/**
 * Conservation的Model层实现
 */
data class ConversationModel (
    val conversationId: String,
    val otherUserId: String,
    val nickname: String,
    val avatarUrl: String?,
    val note: String? = null,
    val lastMessage: String?,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isOfficial: Boolean = false,
    val conversationType: String = "private"
) {
    
    /**
     * 格式化后的时间
     */
    val formattedTime: String
        get() = lastMessageTimestamp.toMessageTime()
    
    /**
     * 显示名称
     * 优先显示备注，没有备注则显示昵称
     */
    val displayName: String
        get() = note ?: nickname
    
    /**
     * 从数据库实体转换为Model
     */
    companion object {
        fun fromEntity(
            conversation: Conversation,
            user: User?,
            friendNote: String?
        ): ConversationModel {
            val isSystemConversation = conversation.conversationType == ConversationType.SYSTEM || conversation.otherUserId == "system"
            
            return ConversationModel(
                conversationId = conversation.conversationId,
                otherUserId = conversation.otherUserId,
                nickname = if (isSystemConversation) "系统消息" else (user?.nickname ?: conversation.otherUserId),
                avatarUrl = if (isSystemConversation) null else user?.avatarUrl,
                note = friendNote,
                lastMessage = conversation.lastMessageContent,
                lastMessageTimestamp = conversation.lastMessageTimestamp,
                unreadCount = conversation.unreadCount,
                isPinned = conversation.isPinned,
                conversationType = if (isSystemConversation) "system" else conversation.conversationType.value
            )
        }
    }
}