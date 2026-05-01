package com.example.app.secret

interface NativeSecretProvider {
    fun getApiKey(): String
    fun getApiSecret(): String
}
