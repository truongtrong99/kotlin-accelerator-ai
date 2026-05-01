package com.example.app.secret

object NativeSecretBridge : NativeSecretProvider {
    init {
        System.loadLibrary("app-secrets")
    }

    external override fun getApiKey(): String
    external override fun getApiSecret(): String
}
