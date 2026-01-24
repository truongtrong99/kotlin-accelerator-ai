package com.creative.aiquiz.secrets

object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("aiquiz-secrets")
    }

    external override fun getSupabaseUrl(): String
    external override fun getSupabaseKey(): String
    external override fun getGoogleClientId(): String
}
