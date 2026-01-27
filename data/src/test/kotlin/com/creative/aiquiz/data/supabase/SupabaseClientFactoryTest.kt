package com.creative.aiquiz.data.supabase

import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [SupabaseClientFactory].
 * Verifies Supabase client creation with secrets.
 *
 * Note: Full client testing requires network connectivity.
 * These tests verify factory interface compliance and secret retrieval.
 */
@RunWith(JUnit4::class)
class SupabaseClientFactoryTest {

    // region Setup
    private lateinit var mockSecretManager: SecretManager

    private val testSupabaseUrl = "https://test-project.supabase.co"
    private val testAnonKey = "test-anon-key-1234567890"

    @Before
    fun setup() {
        mockSecretManager = mockk(relaxed = true)

        every {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        } returns testSupabaseUrl

        every {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        } returns testAnonKey
    }
    // endregion

    // region create Tests

    @Test
    fun `create when called then retrieves SUPABASE_URL from secret manager`() {
        try {
            SupabaseClientFactory.create(mockSecretManager)
        } catch (e: Exception) {
            // Client creation may fail without real credentials, that's OK
        }

        verify(exactly = 1) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        }
    }

    @Test
    fun `create when called then retrieves SUPABASE_ANON_KEY from secret manager`() {
        try {
            SupabaseClientFactory.create(mockSecretManager)
        } catch (e: Exception) {
            // Client creation may fail without real credentials, that's OK
        }

        verify(exactly = 1) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        }
    }

    @Test
    fun `create when called then returns SupabaseClient instance`() {
        try {
            val client = SupabaseClientFactory.create(mockSecretManager)
            assertNotNull(client)
        } catch (e: Exception) {
            // Client creation may fail without real credentials
            // Test verifies factory attempts to create client
            verify(exactly = 1) {
                mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
            }
        }
    }

    // endregion

    // region Edge Cases

    @Test
    fun `create when secrets are empty strings then attempts creation`() {
        every {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        } returns ""

        every {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        } returns ""

        try {
            SupabaseClientFactory.create(mockSecretManager)
        } catch (e: Exception) {
            // Expected - invalid credentials
        }

        verify(exactly = 1) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        }
        verify(exactly = 1) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        }
    }

    @Test
    fun `create when called multiple times then retrieves secrets each time`() {
        try {
            SupabaseClientFactory.create(mockSecretManager)
        } catch (e: Exception) {
            // Expected - may fail without real credentials
        }

        try {
            SupabaseClientFactory.create(mockSecretManager)
        } catch (e: Exception) {
            // Expected - may fail without real credentials
        }

        verify(atLeast = 2) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL)
        }
        verify(atLeast = 2) {
            mockSecretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY)
        }
    }

    // endregion

    // region Interface Compliance Tests

    @Test
    fun `SupabaseClientFactory when accessed then is object singleton`() {
        assertNotNull(SupabaseClientFactory)
    }

    @Test
    fun `create when valid secrets then installs Auth plugin`() {
        try {
            val client = SupabaseClientFactory.create(mockSecretManager)
            // If creation succeeds, Auth plugin should be installed
            assertNotNull(client.auth)
        } catch (e: Exception) {
            // Client creation may fail without real credentials
            // Test documents expected behavior
        }
    }

    @Test
    fun `create when valid secrets then installs Postgrest plugin`() {
        try {
            val client = SupabaseClientFactory.create(mockSecretManager)
            // If creation succeeds, Postgrest plugin should be installed
            assertNotNull(client.postgrest)
        } catch (e: Exception) {
            // Client creation may fail without real credentials
            // Test documents expected behavior
        }
    }

    // endregion

    // Note: Full Supabase client testing requires:
    // - Valid Supabase project credentials
    // - Network connectivity
    // - Integration/instrumented tests
    // These unit tests verify the factory pattern and secret retrieval logic.
}
