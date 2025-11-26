package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 好友关系
 */
@Entity(tableName = "friend")
data class Friend(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val ownerId: String,
    val friendId: String,
    val note: String,
    val remark: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)