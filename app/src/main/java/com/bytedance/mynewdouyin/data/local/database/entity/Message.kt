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
    @PrimaryKey
    val id : String,
    val userId: String,
    val nickname: String,
    val userAvatar: String,
    val contentText: String,
    val contentImageUrl: String?,
    val contentImageThumbnailUrl: String?,
    val contentButtonText: String?,
    val contentActionUrl: String?,
    val contentType: String,
    val timestamp: Date,
    var isRead: Boolean = false
)
