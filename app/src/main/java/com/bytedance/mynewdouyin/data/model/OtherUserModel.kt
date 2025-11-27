package com.bytedance.mynewdouyin.data.model

import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import com.bytedance.mynewdouyin.data.local.database.entity.User

/**
 * User的Model层实现
 */
data class OtherUserModel(
    val username: String,
    val douyinNumber: String,
    val phoneNumber: String? = null,
    val sex: String,
    val nickname: String,
    val avatar: String,
    val note: String? = null
){
    companion object {
        fun fromEntity(
            user: User,
            friend: Friend?
        ): OtherUserModel {
            val sexStr = when (user.sex) {
                1 -> "男"
                2 -> "女"
                else -> "未知"
            }
            return OtherUserModel(
                nickname = user.nickname,
                username = user.username,
                note = friend?.note,
                douyinNumber = user.douyinNumber,
                avatar = user.avatarUrl,
                sex = sexStr
            )
        }
    }
}