package com.example.duochat.di

import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.SessionRepository
import com.example.duochat.repository.StorageRepository
import com.example.duochat.repository.UserRepository
import com.example.duochat.repository.fake.FakeAuthRepository
import com.example.duochat.repository.firebase.FirebaseAuthRepository
import com.example.duochat.repository.room.RoomChatRepository
import com.example.duochat.repository.room.RoomMessageRepository
import com.example.duochat.repository.room.RoomUserRepository
import com.example.duochat.repository.session.SharedPrefs
import com.example.duochat.repository.supabase.SupabaseStorageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implements: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        implements: RoomUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        implements: RoomChatRepository
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        implements: RoomMessageRepository
    ): MessageRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        implements: SharedPrefs
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindStorageRepository(
        impl: SupabaseStorageRepository
    ): StorageRepository
}