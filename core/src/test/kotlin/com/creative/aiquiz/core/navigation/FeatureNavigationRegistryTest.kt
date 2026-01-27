package com.creative.aiquiz.core.navigation

import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import timber.log.Timber

/**
 * Unit tests for [FeatureNavigationRegistry].
 * Verifies reflection-based provider discovery, error handling, and fallback behavior.
 *
 * Note: These tests verify actual behavior without mocking Class.forName()
 * to avoid StackOverflowError issues with MockK static mocking.
 */
class FeatureNavigationRegistryTest {

    private lateinit var mockTimberTree: Timber.Tree

    @Before
    fun setUp() {
        // Mock Timber to prevent logging errors in tests
        mockTimberTree = mockk(relaxed = true)
        Timber.plant(mockTimberTree)
    }

    @After
    fun tearDown() {
        Timber.uprootAll()
        unmockkAll()
    }

    // region discoverFeatureNavigationProviders Tests

    @Test
    fun `discoverFeatureNavigationProviders returns non-null list`() {
        // When
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then
        assertNotNull("Result should never be null", result)
    }

    @Test
    fun `discoverFeatureNavigationProviders returns List of FeatureNavigationRegistrar type`() {
        // When
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then
        assertTrue("Result should be a List", result is List<*>)

        // All items should be FeatureNavigationRegistrar instances (if any exist)
        result.forEach { item ->
            assertTrue(
                "All items should be FeatureNavigationRegistrar instances",
                item is FeatureNavigationRegistrar
            )
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders does not throw exception`() {
        // When/Then: Should complete without throwing
        try {
            val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()
            assertNotNull("Should complete successfully", result)
        } catch (e: Exception) {
            throw AssertionError("discoverFeatureNavigationProviders should not throw exceptions", e)
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders logs start message`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then
        verify(atLeast = 1) {
            mockTimberTree.d(match<String> { it.contains("Loading navigation providers manually") })
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders logs completion message with count`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then
        verify(atLeast = 1) {
            mockTimberTree.d(match<String> {
                it.contains("Manual loading: Total navigation providers loaded")
            })
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders logs error for missing providers`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should log errors for providers that can't be loaded (ClassNotFoundException)
        verify(atLeast = 1) {
            mockTimberTree.e(
                ofType<ClassNotFoundException>(),
                match<String> { it.contains("Navigation provider not found") }
            )
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders is deterministic on repeated calls`() {
        // When
        val result1 = FeatureNavigationRegistry.discoverFeatureNavigationProviders()
        val result2 = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Both calls should return same size
        assertEquals(
            "Repeated calls should return same result size",
            result1.size,
            result2.size
        )
    }

    @Test
    fun `discoverFeatureNavigationProviders attempts to load all known providers`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should log attempts for all 4 providers (game, menu, leaderboard, settings)
        // Since they're missing in test environment, we should see error logs
        verify(atLeast = 4) {
            mockTimberTree.e(
                any<Throwable>(),
                any<String>()
            )
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders handles ClassNotFoundException gracefully`() {
        // When
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should return empty list when providers not found
        // Note: In test environment, feature modules are not available
        assertNotNull("Should handle ClassNotFoundException gracefully", result)

        // Should log ClassNotFoundException for missing providers
        verify(atLeast = 1) {
            mockTimberTree.e(
                ofType<ClassNotFoundException>(),
                any<String>()
            )
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders returns empty list when no providers available`() {
        // When: In test environment, feature module providers are not on classpath
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should return empty list
        assertTrue(
            "Should return empty list when providers unavailable in test environment",
            result.isEmpty()
        )
    }

    @Test
    fun `discoverFeatureNavigationProviders handles multiple provider loading attempts`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should attempt to load GameNavigationProvider
        verify(atLeast = 1) {
            mockTimberTree.e(
                any<Throwable>(),
                match<String> { it.contains("GameNavigationProvider") }
            )
        }

        // And: Should attempt to load MenuNavigationProvider
        verify(atLeast = 1) {
            mockTimberTree.e(
                any<Throwable>(),
                match<String> { it.contains("MenuNavigationProvider") }
            )
        }

        // And: Should attempt to load LeaderboardNavigationProvider
        verify(atLeast = 1) {
            mockTimberTree.e(
                any<Throwable>(),
                match<String> { it.contains("LeaderboardNavigationProvider") }
            )
        }

        // And: Should attempt to load SettingsNavigationProvider
        verify(atLeast = 1) {
            mockTimberTree.e(
                any<Throwable>(),
                match<String> { it.contains("SettingsNavigationProvider") }
            )
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders continues after encountering errors`() {
        // When
        FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should log multiple errors (one for each missing provider)
        // This proves it doesn't stop after the first failure
        verify(atLeast = 4) {
            mockTimberTree.e(any<Throwable>(), any<String>())
        }
    }

    @Test
    fun `discoverFeatureNavigationProviders result is safe to iterate`() {
        // When
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then: Should be safe to iterate without exceptions
        var iterationCount = 0
        result.forEach { registrar ->
            assertNotNull("Each registrar should not be null", registrar)
            assertTrue(
                "Each item should be FeatureNavigationRegistrar",
                registrar is FeatureNavigationRegistrar
            )
            iterationCount++
        }

        // Iteration count should match size
        assertEquals("Iteration count should match list size", result.size, iterationCount)
    }

    @Test
    fun `discoverFeatureNavigationProviders handles null safety correctly`() {
        // When
        val result = FeatureNavigationRegistry.discoverFeatureNavigationProviders()

        // Then
        assertNotNull("Result should never be null", result)
        assertEquals("Should be non-null empty list in test environment", 0, result.size)
    }

    // endregion
}
