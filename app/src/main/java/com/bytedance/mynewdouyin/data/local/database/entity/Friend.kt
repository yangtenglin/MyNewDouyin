package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 好友关系
 */
@Entity(tableName = "friend", primaryKeys = ["ownerId", "friendId"])
data class Friend(
    val ownerId: String,
    val friendId: String,
    val note: String,
    val remark: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)