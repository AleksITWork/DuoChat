package com.example.duochat.model.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.duochat.model.entity.ChatEntity
import com.example.duochat.model.entity.MessageEntity
import com.example.duochat.model.entity.UserEntity
import com.example.duochat.repository.dao.ChatDao
import com.example.duochat.repository.dao.MessageDao
import com.example.duochat.repository.dao.UserDao

@Database(
    entities = [
        UserEntity::class,
        ChatEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
}