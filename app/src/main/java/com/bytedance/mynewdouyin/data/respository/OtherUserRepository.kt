package com.bytedance.mynewdouyin.data.respository

import com.bytedance.mynewdouyin.data.local.database.dao.FriendDao
import com.bytedance.mynewdouyin.data.local.database.dao.UserDao
import com.bytedance.mynewdouyin.data.model.OtherUserModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class OtherUserRepository @Inject constructor(
    private val userDao: UserDao,
    private val friendDao: FriendDao,
){
    private val currentUserId: String = "user_001"
    /**
     * 会话列表
     */
    fun observeOtherUser(userId: String): Flow<OtherUserModel?> {
        val userFlow = userDao.observeUserById(userId)
        val friendFlow = friendDao.observeFriendByFriendId(currentUserId, userId)

        return combine(userFlow, friendFlow) { user, friend ->
            user?.let {
                val sexStr = when (it.sex) {
                    1 -> "男"
                    2 -> "女"
                    else -> "未知"
                }
                OtherUserModel(
                    id = it.id,
                    username = it.username,
                    douyinNumber = it.douyinNumber,
                    phoneNumber = it.phone,
                    sex = sexStr,
                    nickname = it.nickname,
                    avatar = it.avatarUrl,
                    note = friend?.note,
                    photoOne = friend?.photoOne,
                    photoTwo = friend?.photoTwo,
                    photoThree = friend?.photoThree
                )
            }
        }
    }

    suspend fun updateNote(friendId: String, note: String) {
        friendDao.updateNote(currentUserId, friendId, note)
    }

    suspend fun updatePhone(userId: String, phone: String) {
        userDao.updateUserPhone(userId, phone)
    }

    suspend fun updatePhotos(friendId: String, photoOne: String?, photoTwo: String?, photoThree: String?) {
        friendDao.updatePhotos(currentUserId, friendId, photoOne, photoTwo, photoThree)
    }
}