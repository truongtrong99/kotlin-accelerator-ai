package com.example.app.secret

/**
 * Interface for accessing application secrets.
 * Enables testability via mocking.
 */
interface SecretManager {
    fun getStaticSecret(key: StaticSecretKey): String
}
