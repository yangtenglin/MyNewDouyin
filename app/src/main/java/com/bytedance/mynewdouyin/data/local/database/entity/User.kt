package com.bytedance.mynewdouyin.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id : String,
    val username : String,
    val douyinNumber : String,
    val phone : String,
    val sex : Int,
    val nickname : String,
    val avatarUrl : String
)