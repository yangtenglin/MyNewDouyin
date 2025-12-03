package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bytedance.mynewdouyin.data.enums.UserType
import java.util.UUID

/**
 * 用户实体
 */
@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id : String = UUID.randomUUID().toString(),
    val username : String,
    val douyinNumber : String,
    val phone : String,
    val sex : Int,
    val nickname : String,
    val avatarUrl : String,
    val userType: UserType = UserType.NORMAL_USER,
    val isStranger : Boolean,
    val createdAt: Long = System.currentTimeMillis()
)