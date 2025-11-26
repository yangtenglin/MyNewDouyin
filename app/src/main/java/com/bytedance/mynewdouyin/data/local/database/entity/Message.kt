package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

/**
 * 消息实体
 */
@Entity(tableName = "message")
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id : Long = 0L,
    val conversationId: String,
    val senderId: String,
    val contentType: String,
    val content: String,
    val timestamp: Long,
    var isRead: Boolean = false
)
