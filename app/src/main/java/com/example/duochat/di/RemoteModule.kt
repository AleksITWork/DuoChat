package com.example.duochat.di

import com.example.duochat.repository.ChatRemoteDataSource
import com.example.duochat.repository.MessageRemoteDataSource
import com.example.duochat.repository.UserRemoteDataSource
import com.example.duochat.repository.firebase.FirebaseChatRemoteDataSource
import com.example.duochat.repository.firebase.FirebaseMessageRemoteDataSource
import com.example.duochat.repository.firebase.FirebaseUserRemoteDataSource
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
    abstract fun bindUserRemote(impl: FirebaseUserRemoteDataSource): UserRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindChatRemote(impl: FirebaseChatRemoteDataSource): ChatRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindMessageRemote(impl: FirebaseMessageRemoteDataSource): MessageRemoteDataSource
}
