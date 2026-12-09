package com.example.duochat.di

import com.example.duochat.repository.AuthRepository
import com.example.duochat.repository.ChatRepository
import com.example.duochat.repository.MessageRepository
import com.example.duochat.repository.SessionRepository
import com.example.duochat.repository.UserRepository
import com.example.duochat.repository.fake.FakeAuthRepository
import com.example.duochat.repository.fake.FakeChatRepository
import com.example.duochat.repository.fake.FakeMessageRepository
import com.example.duochat.repository.fake.FakeUserRepository
import com.example.duochat.repository.session.SharedPrefs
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
        implements: FakeAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        implements: FakeUserRepository
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        implements: FakeChatRepository
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        implements: FakeMessageRepository
    ): MessageRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        implements: SharedPrefs
    ): SessionRepository
}