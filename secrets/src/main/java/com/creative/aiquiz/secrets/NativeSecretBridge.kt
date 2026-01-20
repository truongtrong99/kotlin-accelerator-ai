package com.creative.aiquiz.secrets

/**
 * JNI bridge to native library for retrieving obfuscated secrets.
 */
object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("aiquiz-secrets")
    }

    external override fun getSupabaseUrl(): String
    external override fun getSupabaseKey(): String
    external override fun getGoogleClientId(): String
}
