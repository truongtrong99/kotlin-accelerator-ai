package com.example.app.secret

/**
 * Provider interface for native secrets. Enables testability.
 */
interface NativeSecretProvider {
    fun getApiKey(): String
    fun getApiSecret(): String
}
