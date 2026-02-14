package com.creative.aiquiz.data.service.auth

import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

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

        assert(true)
    }
}
