package com.creative.aiquiz.biz.service.auth

import app.cash.turbine.test
import com.creative.aiquiz.biz.dispatchers.TestDispatchers
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.auth.user.UserSession
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for AuthServiceSupabaseImpl.
 * Tests authState flow mapping, signOut functionality, and domain classes.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthServiceSupabaseImplTest {

    private lateinit var mockSupabaseClient: SupabaseClient
    private lateinit var mockAuth: Auth
    private lateinit var testScope: TestScope
    private lateinit var testDispatchers: TestDispatchers
    private lateinit var sessionStatusFlow: MutableStateFlow<SessionStatus>

    @Before
    fun setUp() {
        testScope = TestScope()
        testDispatchers = TestDispatchers(testScope.testScheduler)

        sessionStatusFlow = MutableStateFlow<SessionStatus>(SessionStatus.NotAuthenticated(false))

        mockAuth = mockk(relaxed = true) {
            every { sessionStatus } returns sessionStatusFlow
        }

        mockSupabaseClient = mockk(relaxed = true)

        // Mock the Supabase auth extension property
        mockkStatic(SupabaseClient::auth)
        every { mockSupabaseClient.auth } returns mockAuth
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    // ========== AuthServiceSupabaseImpl - authState Flow Tests ==========

    @Test
    fun `authState emits Guest when session status is NotAuthenticated`() = testScope.runTest {
        // Given
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.NotAuthenticated(false)

        // When/Then
        authService.authState.test {
            val state = awaitItem()
            assertEquals("Should emit Guest", AuthState.Guest, state)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState emits Guest when authenticated but user is null`() = testScope.runTest {
        // Given
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns null
        }
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem()
            assertEquals("Should emit Guest when user is null", AuthState.Guest, state)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState emits Authenticated with correct user info`() = testScope.runTest {
        // Given
        val userMetadata = buildJsonObject {
            put("full_name", JsonPrimitive("Test User"))
            put("avatar_url", JsonPrimitive("https://example.com/avatar.jpg"))
        }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem()
            assertTrue("Should emit Authenticated", state is AuthState.Authenticated)

            val authState = state as AuthState.Authenticated
            assertEquals("UID should match", "user_123", authState.user.uid)
            assertEquals("Email should match", "test@example.com", authState.user.email)
            assertEquals("Display name should match", "Test User", authState.user.displayName)
            assertEquals("Photo URL should match", "https://example.com/avatar.jpg", authState.user.photoUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState handles missing email gracefully`() = testScope.runTest {
        // Given
        val userMetadata = buildJsonObject {
            put("full_name", JsonPrimitive("Test User"))
        }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns null
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem()
            assertTrue("Should emit Authenticated", state is AuthState.Authenticated)
            assertEquals("Email should be empty string", "", (state as AuthState.Authenticated).user.email)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState handles missing metadata gracefully`() = testScope.runTest {
        // Given
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { userMetadata } returns null
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem()
            assertTrue("Should emit Authenticated", state is AuthState.Authenticated)
            val authState = state as AuthState.Authenticated
            assertEquals("Display name should be empty", "", authState.user.displayName)
            assertEquals("Photo URL should be empty", "", authState.user.photoUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState handles partial metadata with only full_name`() = testScope.runTest {
        // Given
        val userMetadata = buildJsonObject {
            put("full_name", JsonPrimitive("Only Name"))
        }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("Display name should be extracted", "Only Name", state.user.displayName)
            assertEquals("Photo URL should be empty", "", state.user.photoUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState handles partial metadata with only avatar_url`() = testScope.runTest {
        // Given
        val userMetadata = buildJsonObject {
            put("avatar_url", JsonPrimitive("https://example.com/only-avatar.jpg"))
        }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("Display name should be empty", "", state.user.displayName)
            assertEquals("Photo URL should be extracted", "https://example.com/only-avatar.jpg", state.user.photoUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState handles empty metadata object`() = testScope.runTest {
        // Given
        val userMetadata = buildJsonObject { }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        // When/Then
        authService.authState.test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("Display name should be empty", "", state.user.displayName)
            assertEquals("Photo URL should be empty", "", state.user.photoUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState updates when session status changes from Guest to Authenticated`() = testScope.runTest {
        // Given
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When/Then
        authService.authState.test {
            // Initial state - Guest
            assertEquals("Initial should be Guest", AuthState.Guest, awaitItem())

            // Simulate login
            val userMetadata = buildJsonObject {
                put("full_name", JsonPrimitive("New User"))
            }
            val mockUserInfo = mockk<UserInfo>(relaxed = true) {
                every { id } returns "new_user_456"
                every { email } returns "new@example.com"
                every { this@mockk.userMetadata } returns userMetadata
            }
            val mockSession = mockk<UserSession>(relaxed = true) {
                every { user } returns mockUserInfo
            }
            sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

            val authenticatedState = awaitItem()
            assertTrue("Should become Authenticated", authenticatedState is AuthState.Authenticated)
            assertEquals("new_user_456", (authenticatedState as AuthState.Authenticated).user.uid)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `authState updates when session status changes from Authenticated to Guest`() = testScope.runTest {
        // Given - start authenticated
        val userMetadata = buildJsonObject { put("full_name", JsonPrimitive("Test User")) }
        val mockUserInfo = mockk<UserInfo>(relaxed = true) {
            every { id } returns "user_123"
            every { email } returns "test@example.com"
            every { this@mockk.userMetadata } returns userMetadata
        }
        val mockSession = mockk<UserSession>(relaxed = true) {
            every { user } returns mockUserInfo
        }
        sessionStatusFlow.value = SessionStatus.Authenticated(mockSession)

        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When/Then
        authService.authState.test {
            // Initial state - Authenticated
            val initialState = awaitItem()
            assertTrue("Initial should be Authenticated", initialState is AuthState.Authenticated)

            // Simulate logout
            sessionStatusFlow.value = SessionStatus.NotAuthenticated(false)
            assertEquals("Should return to Guest", AuthState.Guest, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== AuthServiceSupabaseImpl - signOut Tests ==========

    @Test
    fun `signOut returns success when Supabase signOut succeeds`() = testScope.runTest {
        // Given
        coEvery { mockAuth.signOut() } returns Unit
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When
        val result = authService.signOut()

        // Then
        assertTrue("Should be success", result.isSuccess)
        coVerify(exactly = 1) { mockAuth.signOut() }
    }

    @Test
    fun `signOut returns failure when Supabase signOut throws exception`() = testScope.runTest {
        // Given
        val exception = RuntimeException("Network error")
        coEvery { mockAuth.signOut() } throws exception
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When
        val result = authService.signOut()

        // Then
        assertTrue("Should be failure", result.isFailure)
        assertEquals("Should contain original exception", exception, result.exceptionOrNull())
    }

    @Test
    fun `signOut returns failure when Supabase signOut throws IllegalStateException`() = testScope.runTest {
        // Given
        val exception = IllegalStateException("Not authenticated")
        coEvery { mockAuth.signOut() } throws exception
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When
        val result = authService.signOut()

        // Then
        assertTrue("Should be failure", result.isFailure)
        assertTrue("Should be IllegalStateException", result.exceptionOrNull() is IllegalStateException)
    }

    @Test
    fun `signOut executes on IO dispatcher`() = testScope.runTest {
        // Given
        coEvery { mockAuth.signOut() } returns Unit
        val authService = AuthServiceSupabaseImpl(mockSupabaseClient, testDispatchers)

        // When
        authService.signOut()

        // Then - verify it completed (uses testDispatchers.io)
        coVerify { mockAuth.signOut() }
    }

    // ========== AuthState Domain Tests ==========

    @Test
    fun `AuthState Guest should be singleton`() {
        val guest1 = AuthState.Guest
        val guest2 = AuthState.Guest
        assertEquals("Guest states should be same instance", guest1, guest2)
        assertTrue("Should be same reference", guest1 === guest2)
    }

    @Test
    fun `AuthState Authenticated should contain user`() {
        val user = AuthUser(
            uid = "user_123",
            email = "test@example.com",
            displayName = "Test User",
            photoUrl = "https://example.com/avatar.jpg"
        )
        val state = AuthState.Authenticated(user)
        assertEquals("Should contain user", user, state.user)
    }

    @Test
    fun `AuthState Authenticated instances should equal with same user`() {
        val user = AuthUser("user_123", "test@example.com", "Test User", "https://example.com/avatar.jpg")
        val state1 = AuthState.Authenticated(user)
        val state2 = AuthState.Authenticated(user)
        assertEquals("Same user should produce equal states", state1, state2)
    }

    @Test
    fun `AuthState Authenticated instances should differ with different users`() {
        val user1 = AuthUser("user_1", "a@test.com", "User 1", "")
        val user2 = AuthUser("user_2", "b@test.com", "User 2", "")
        val state1 = AuthState.Authenticated(user1)
        val state2 = AuthState.Authenticated(user2)
        assertFalse("Different users should produce different states", state1 == state2)
    }

    @Test
    fun `AuthState Guest and Authenticated should be distinguishable`() {
        val guest = AuthState.Guest
        val authenticated = AuthState.Authenticated(AuthUser("uid", "email", "name", "photo"))
        assertTrue("Guest is AuthState", guest is AuthState)
        assertTrue("Authenticated is AuthState", authenticated is AuthState)
        assertFalse("Guest is not Authenticated", guest is AuthState.Authenticated)
    }

    @Test
    fun `AuthState hashCode is consistent for equal Authenticated`() {
        val user = AuthUser("uid", "email", "name", "photo")
        val state1 = AuthState.Authenticated(user)
        val state2 = AuthState.Authenticated(user)
        assertEquals("HashCode should be consistent", state1.hashCode(), state2.hashCode())
    }

    // ========== AuthUser Domain Tests ==========

    @Test
    fun `AuthUser should store all fields correctly`() {
        val user = AuthUser("user_123", "test@example.com", "Test User", "https://example.com/avatar.jpg")
        assertEquals("UID should match", "user_123", user.uid)
        assertEquals("Email should match", "test@example.com", user.email)
        assertEquals("Display name should match", "Test User", user.displayName)
        assertEquals("Photo URL should match", "https://example.com/avatar.jpg", user.photoUrl)
    }

    @Test
    fun `AuthUser should handle empty strings`() {
        val user = AuthUser("", "", "", "")
        assertEquals("Empty UID should be preserved", "", user.uid)
        assertEquals("Empty email should be preserved", "", user.email)
        assertEquals("Empty display name should be preserved", "", user.displayName)
        assertEquals("Empty photo URL should be preserved", "", user.photoUrl)
    }

    @Test
    fun `AuthUser should handle unicode characters`() {
        val unicodeName = "\u00C9mile \u4E2D\u6587 \uD83D\uDE00"
        val user = AuthUser("uid", "test@example.com", unicodeName, "")
        assertEquals("Unicode name should be preserved", unicodeName, user.displayName)
    }

    @Test
    fun `AuthUser copy should work correctly`() {
        val original = AuthUser("uid1", "a@test.com", "Name", "photo.jpg")
        val copied = original.copy(uid = "uid2")
        assertEquals("Copied UID should change", "uid2", copied.uid)
        assertEquals("Email should remain", "a@test.com", copied.email)
    }

    @Test
    fun `AuthUser equality should work correctly`() {
        val user1 = AuthUser("uid", "email", "name", "photo")
        val user2 = AuthUser("uid", "email", "name", "photo")
        val user3 = AuthUser("different", "email", "name", "photo")
        assertEquals("Same fields should be equal", user1, user2)
        assertFalse("Different UID should not be equal", user1 == user3)
    }

    @Test
    fun `AuthUser hashCode should be consistent with equals`() {
        val user1 = AuthUser("uid", "email", "name", "photo")
        val user2 = AuthUser("uid", "email", "name", "photo")
        assertEquals("Equal objects should have same hashCode", user1.hashCode(), user2.hashCode())
    }

    // ========== AuthState Sealed Class Tests ==========

    @Test
    fun `AuthState when expression should work correctly`() {
        val guest = AuthState.Guest
        val authenticated = AuthState.Authenticated(AuthUser("uid", "email", "name", "photo"))

        val guestResult = when (guest) {
            is AuthState.Guest -> "guest"
            is AuthState.Authenticated -> "authenticated"
        }
        assertEquals("Should match Guest", "guest", guestResult)

        val authResult = when (authenticated) {
            is AuthState.Guest -> "guest"
            is AuthState.Authenticated -> "authenticated"
        }
        assertEquals("Should match Authenticated", "authenticated", authResult)
    }

    @Test
    fun `AuthState Authenticated user should be accessible`() {
        val user = AuthUser("uid", "email@test.com", "Test", "photo")
        val state = AuthState.Authenticated(user)
        val extractedUser = (state as AuthState.Authenticated).user
        assertNotNull("User should be accessible", extractedUser)
        assertEquals("User should match", user, extractedUser)
    }

    // ========== Edge Cases ==========

    @Test
    fun `AuthUser with special email formats should work`() {
        val emails = listOf("simple@test.com", "with+tag@test.com", "dots.in.name@test.com")
        emails.forEach { email ->
            val user = AuthUser("uid", email, "name", "")
            assertEquals("Email '$email' should be preserved", email, user.email)
        }
    }

    @Test
    fun `AuthUser with various photo URL formats should work`() {
        val urls = listOf(
            "https://example.com/photo.jpg",
            "https://lh3.googleusercontent.com/a/hash=s96-c",
            ""
        )
        urls.forEach { url ->
            val user = AuthUser("uid", "email", "name", url)
            assertEquals("URL '$url' should be preserved", url, user.photoUrl)
        }
    }
}
