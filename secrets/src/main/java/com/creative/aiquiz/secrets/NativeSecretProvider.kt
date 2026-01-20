package com.creative.aiquiz.secrets

/**
 * Provider interface for native secrets. Enables testability.
 */
interface NativeSecretProvider {
    fun getSupabaseUrl(): String
    fun getSupabaseKey(): String
    fun getGoogleClientId(): String
}
