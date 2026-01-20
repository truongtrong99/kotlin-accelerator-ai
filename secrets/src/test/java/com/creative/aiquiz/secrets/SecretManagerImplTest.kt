package com.creative.aiquiz.secrets

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SecretManagerImpl].
 *
 * These tests verify the SecretManager correctly maps keys to native provider calls.
 * NativeSecretProvider is mocked since JNI isn't available in JVM tests.
 */
class SecretManagerImplTest {

    private lateinit var secretManager: SecretManagerImpl
    private lateinit var mockProvider: NativeSecretProvider

    @Before
    fun setUp() {
        mockProvider = mockk()
        every { mockProvider.getSupabaseUrl() } returns "https://test.supabase.co"
        every { mockProvider.getSupabaseKey() } returns "test-anon-key"
        every { mockProvider.getGoogleClientId() } returns "test-client-id"
        secretManager = SecretManagerImpl(mockProvider)
    }

    @Test
    fun `getStaticSecret returns value for GOOGLE_OAUTH_CLIENT_ID`() {
        val result = secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID)
        assertEquals("test-client-id", result)
    }

    @Test
    fun `getStaticSecret returns value for SUPABASE_URL`() {
        val result = secretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        assertEquals("https://test.supabase.co", result)
    }

    @Test
    fun `getStaticSecret returns value for SUPABASE_ANON_KEY`() {
        val result = secretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        assertEquals("test-anon-key", result)
    }

    @Test
    fun `getStaticSecret covers all enum values`() {
        StaticSecretKey.entries.forEach { key ->
            val result = secretManager.getStaticSecret(key)
            assertNotNull("Key $key should return non-null", result)
        }
    }
}
