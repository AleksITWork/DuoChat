package com.example.duochat.di

import com.example.duochat.repository.ChatRemoteDataSource
import com.example.duochat.repository.MessageRemoteDataSource
import com.example.duochat.repository.UserRemoteDataSource
import com.example.duochat.repository.fake.FakeChatRemoteDataSource
import com.example.duochat.repository.fake.FakeMessageRemoteDataSource
import com.example.duochat.repository.fake.FakeUserRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RemoteModule {
    @Binds
    @Singleton
    abstract fun bindUserRemote(impl: FakeUserRemoteDataSource): UserRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindChatRemote(impl: FakeChatRemoteDataSource): ChatRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindMessageRemote(impl: FakeMessageRemoteDataSource): MessageRemoteDataSource
}
