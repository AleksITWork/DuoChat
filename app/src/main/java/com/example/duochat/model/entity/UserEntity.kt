package com.example.duochat.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.duochat.model.domain.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long,
    val lastName: String,
    val firstName: String,
    val email: String,
    val avatarUri: String?
)

fun UserEntity.toDomain(): User =
    User(
        id = id,
        lastName = lastName,
        firstName = firstName,
        email = email,
        avatarUri = avatarUri
    )