package com.example.duochat.repository

interface SessionRepository {
    fun getUid(): String?
    fun saveUid(uid: String)
    fun hasUid(): Boolean
    fun clearUid()
}