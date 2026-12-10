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

    @Query("SELECT * FROM users WHERE id != :excludeId AND id = :id")
    fun observeSearch(id: Long, excludeId: Long): Flow<List<UserEntity>>

    @Upsert
    suspend fun upsertAll(users: List<UserEntity>)
}