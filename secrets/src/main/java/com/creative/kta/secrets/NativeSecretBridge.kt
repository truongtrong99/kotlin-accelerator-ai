package com.creative.kta.secrets

object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("kta-secrets")
    }

    external override fun getSupabaseUrl(): String
    external override fun getSupabaseKey(): String
    external override fun getGoogleClientId(): String
}
