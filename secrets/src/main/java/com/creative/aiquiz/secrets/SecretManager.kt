package com.creative.aiquiz.secrets

/**
 * Interface for accessing application secrets.
 *
 * Static secrets are compile-time values from BuildConfig.
 * Interface enables testability via mocking.
 */
interface SecretManager {
    /**
     * Get a static secret value by key.
     * @param key The secret key to retrieve
     * @return The secret value (never null for static keys)
     */
    fun getStaticSecret(key: StaticSecretKey): String
}
