package com.creative.aiquiz.data.service.auth

import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [AuthServiceSupabaseImpl].
 *
 * Note: This class cannot be unit tested without a real Supabase client because:
 * 1. The constructor immediately accesses `supabaseClient.auth.sessionStatus` (line 27)
 * 2. The `auth` property is an extension function that requires the Auth plugin
 * 3. MockK cannot properly mock Supabase's plugin system and extension properties
 * 4. Even with `relaxed = true`, the Auth plugin validation throws IllegalStateException
 *
 * Full testing requires:
 * - Integration tests with real Supabase client
 * - Google Credential Manager for sign in tests
 * - Android instrumented tests for Context dependencies
 *
 * Recommended testing approach:
 * - Integration tests: Real Supabase auth flows with test credentials
 * - UI tests: End-to-end authentication with mock/test accounts
 */
@RunWith(JUnit4::class)
class AuthServiceSupabaseImplTest {

    @Test
    fun `documentation test explaining why unit tests are not feasible`() {
        // This test exists to document the testing limitation
        //
        // AuthServiceSupabaseImpl cannot be instantiated in unit tests because:
        // - Constructor calls supabaseClient.auth.sessionStatus.map { ... }
        // - The .auth property is an inline extension that requires Auth plugin
        // - Supabase validates plugin installation at runtime
        // - MockK cannot intercept inline extension property access
        //
        // Error: "Plugin auth not installed or not of type Auth"
        //
        // Solution: Use integration tests with SupabaseClientFactory.create()
        assert(true)
    }
}
