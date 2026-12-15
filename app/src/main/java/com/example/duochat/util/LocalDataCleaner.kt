package com.example.duochat.util

import androidx.room.withTransaction
import com.example.duochat.model.database.AppDatabase
import com.example.duochat.repository.dao.ChatDao
import com.example.duochat.repository.dao.MessageDao
import com.example.duochat.repository.dao.UserDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataCleaner @Inject constructor(
    private val db: AppDatabase,
    private val userDao: UserDao,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) {
    suspend fun clearAll() {
        db.withTransaction {
            messageDao.deleteAll()
            chatDao.deleteAll()
            userDao.deleteAll()
        }
    }
}