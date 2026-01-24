package com.creative.aiquiz.secrets

interface NativeSecretProvider {
    fun getSupabaseUrl(): String
    fun getSupabaseKey(): String
    fun getGoogleClientId(): String
}
