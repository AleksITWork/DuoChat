package com.example.duochat.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long,
    val uid: String? = null,
    val lastName: String,
    val firstName: String,
    val email: String,
    val avatarUri: String?
)