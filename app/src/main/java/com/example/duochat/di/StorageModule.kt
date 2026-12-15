package com.example.duochat.di

import aws.sdk.kotlin.runtime.auth.credentials.StaticCredentialsProvider
import aws.sdk.kotlin.services.s3.S3Client
import aws.smithy.kotlin.runtime.auth.awscredentials.Credentials
import aws.smithy.kotlin.runtime.net.url.Url
import com.example.duochat.config.Config
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideS3Client(): S3Client {
        return S3Client {
            endpointUrl = Url.parse(Config.S3_ENDPOINT)
            region = Config.REGION
            credentialsProvider = StaticCredentialsProvider(
                credentials = Credentials(
                    accessKeyId = Config.SUPABASE_ACCESS_KEY,
                    secretAccessKey = Config.SUPABASE_SECRET_KEY
                )
            )
            forcePathStyle = true
        }
    }
}