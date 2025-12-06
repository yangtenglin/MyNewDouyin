package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.bytedance.mynewdouyin.data.enums.MsgContentType
import com.bytedance.mynewdouyin.data.enums.MsgStatus
import com.bytedance.mynewdouyin.data.enums.SystemMsgType
import java.util.Date
import java.util.UUID

/**
 * 消息实体
 */
@Entity(
    tableName = "message",
    indices = [
        Index(value = ["recipientId"]),
        Index(value = ["conversationId"]),
        Index(value = ["timestamp"]),
        Index(value = ["status"])
    ],
)
data class Message(
    @PrimaryKey()
    val id: String = UUID.randomUUID().toString(),
    val conversationId: String = "",
    val senderId: String = "system",
    val recipientId: String,
    val contentType: MsgContentType,
    val systemMessageType: SystemMsgType? = null,
    val content: String,
    val timestamp: Long,
    val status: MsgStatus = MsgStatus.UNREAD,
)
