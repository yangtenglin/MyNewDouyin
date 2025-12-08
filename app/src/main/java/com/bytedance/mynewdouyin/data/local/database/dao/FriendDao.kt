package com.bytedance.mynewdouyin.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bytedance.mynewdouyin.data.local.database.entity.Friend
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {

    @Query("SELECT * FROM friend WHERE ownerId = :ownerId")
    fun getAllFriends(ownerId: String): Flow<List<Friend>>

    @Query("SELECT * FROM friend WHERE ownerId = :ownerId")
    fun observeFriends(ownerId: String): Flow<List<Friend>>

    @Query("SELECT * FROM friend WHERE ownerId = :ownerId")
    suspend fun getFriendsList(ownerId: String): List<Friend>

    @Query("SELECT * FROM friend WHERE ownerId = :ownerId AND friendId = :friendId")
    fun observeFriendByFriendId(ownerId: String, friendId: String): Flow<Friend?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(friend: Friend)

    @Query("DELETE FROM friend WHERE ownerId = :ownerId")
    suspend fun clearByOwner(ownerId: String)

    @Query("UPDATE friend SET note = :note WHERE ownerId = :ownerId AND friendId = :friendId")
    suspend fun updateNote(ownerId: String, friendId: String, note: String)

    @Query("UPDATE friend SET photoOne = :photoOne, photoTwo = :photoTwo, photoThree = :photoThree WHERE ownerId = :ownerId AND friendId = :friendId")
    suspend fun updatePhotos(ownerId: String, friendId: String, photoOne: String?, photoTwo: String?, photoThree: String?)
}