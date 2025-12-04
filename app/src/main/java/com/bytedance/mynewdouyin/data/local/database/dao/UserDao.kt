package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bytedance.mynewdouyin.data.local.database.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
public interface UserDao {
    @Query("SELECT * FROM user")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT * FROM user")
    fun observeUsers(): Flow<List<User>>

    @Query("SELECT * FROM user WHERE id = :userId")
    fun observeUserById(userId: String): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE user SET avatarUrl = :avatarUrl WHERE id = :userId")
    suspend fun updateUserAvatar(userId: String, avatarUrl: String)

    @Query("UPDATE user SET phone = :phone WHERE id = :userId")
    suspend fun updateUserPhone(userId: String, phone: String)

}