package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 好友关系
 */
@Entity(
    tableName = "friend",
    primaryKeys = ["ownerId", "friendId"],
    indices = [
        Index(value = ["ownerId"]),
        Index(value = ["friendId"])
    ]
)
data class Friend(
    val ownerId: String,
    val friendId: String,
    val note: String? = null,
    val remark: String? = null,
    val photoOne: String? = null,
    val photoTwo: String? = null,
    val photoThree: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)