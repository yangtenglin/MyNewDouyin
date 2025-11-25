package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.local.database.entity.User

public interface UserDao {
    @Query("SELECT * FROM user")
    fun getAllUsers(): MutableList<User?>?

    @Insert
    fun insertUser(user: User?)

    @Delete
    fun deleteUser(user: User?)

    @Update
    fun updateUser(user: User?)

}