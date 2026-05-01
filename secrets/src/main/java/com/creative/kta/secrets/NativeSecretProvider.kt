package com.creative.kta.secrets

interface NativeSecretProvider {
    fun getSupabaseUrl(): String
    fun getSupabaseKey(): String
    fun getGoogleClientId(): String
}
