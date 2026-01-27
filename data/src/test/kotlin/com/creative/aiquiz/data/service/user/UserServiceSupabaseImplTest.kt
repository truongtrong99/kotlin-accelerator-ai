package com.creative.aiquiz.data.service.user

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import io.github.jan.supabase.SupabaseClient
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [UserServiceSupabaseImpl].
 * Verifies interface compliance for user service.
 *
 * Note: Full Supabase Postgrest testing requires:
 * - Real Supabase client with network connectivity
 * - Actual database with schema
 * - Integration tests with test data
 *
 * These tests verify the class can be instantiated and implements the correct interface.
 * Full CRUD operation testing should be done through integration tests.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class UserServiceSupabaseImplTest {

    // region Setup
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockSupabaseClient: SupabaseClient
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var sut: UserServiceSupabaseImpl

    @Before
    fun setup() {
        mockSupabaseClient = mockk(relaxed = true)

        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }

        sut = UserServiceSupabaseImpl(
            supabaseClient = mockSupabaseClient,
            dispatchers = mockDispatchers
        )
    }
    // endregion

    // region Interface Compliance Tests

    @Test
    fun `UserServiceSupabaseImpl when instantiated then implements UserService`() {
        val service: UserService = sut
        assertNotNull(service)
    }

    // endregion

    // Note: Comprehensive testing of UserService requires:
    // 1. Integration tests with real Supabase client
    // 2. Test database with user schema
    // 3. Mock data for testing CRUD operations
    //
    // Unit testing Supabase Postgrest extension functions (from, select, upsert)
    // is not feasible without extensive mocking that provides little value
    // compared to integration testing with an actual database.
    //
    // Recommended testing approach:
    // - Unit tests: Interface compliance (this file)
    // - Integration tests: Real database operations with test data
    // - E2E tests: Full user sync flow with authentication
}
