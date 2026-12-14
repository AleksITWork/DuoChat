package com.example.duochat.config

import com.example.duochat.BuildConfig

object Config {
    val SUPABASE_ACCESS_KEY = BuildConfig.SUPABASE_ACCESS_KEY
    val SUPABASE_SECRET_KEY = BuildConfig.SUPABASE_SECRET_KEY
    val PROJECT_REF = BuildConfig.SUPABASE_PROJECT_REF
    val REGION = BuildConfig.SUPABASE_REGION
    val AVATARS_BUCKET = BuildConfig.SUPABASE_AVATARS_BUCKET

    val S3_ENDPOINT = "https://$PROJECT_REF.supabase.co/storage/v1/s3"
}