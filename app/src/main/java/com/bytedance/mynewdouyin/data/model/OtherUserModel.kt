package com.bytedance.mynewdouyin.data.model

import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import com.bytedance.mynewdouyin.data.local.database.entity.User

/**
 * User的Model层实现
 */
data class OtherUserModel(
    val id: String,
    val username: String,
    val douyinNumber: String = "",
    val phoneNumber: String? = null,
    val sex: String = "未知",
    val nickname: String,
    val avatar: String? = null,
    val note: String? = null,
    val photoOne: String? = null,
    val photoTwo: String? = null,
    val photoThree: String? = null,
    val isOfficial: Boolean = false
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
                id = user.id,
                username = user.username,
                nickname = user.nickname,
                note = friend?.note,
                douyinNumber = user.douyinNumber,
                avatar = user.avatarUrl,
                sex = sexStr,
                isOfficial = user.isStranger.not(),
                photoOne = friend?.photoOne,
                photoTwo = friend?.photoTwo,
                photoThree = friend?.photoThree
            )
        }
    }
}