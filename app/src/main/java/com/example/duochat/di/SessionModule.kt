package com.example.duochat.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SessionModule {
    private const val FILE_NAME = "duochat_session_prefs"

    @Provides
    @Singleton
    fun provideSessionSharedPreferences(
        @ApplicationContext
        context: Context
    ): SharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}