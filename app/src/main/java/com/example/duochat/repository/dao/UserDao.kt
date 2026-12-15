package com.example.duochat.repository.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.duochat.model.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE uid = :uid")
    fun observeByUid(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getByUid(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE id != :excludeId AND id = :id")
    suspend fun searchSync(id: Long, excludeId: Long): List<UserEntity>

    @Query("SELECT * FROM users WHERE id != :excludeId AND id = :userId")
    fun observeSearch(userId: Long, excludeId: Long): Flow<List<UserEntity>>

    @Upsert
    suspend fun upsertAll(users: List<UserEntity>)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}