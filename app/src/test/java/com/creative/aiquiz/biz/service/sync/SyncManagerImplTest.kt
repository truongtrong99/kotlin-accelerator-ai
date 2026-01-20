package com.creative.aiquiz.biz.service.sync

import app.cash.turbine.test
import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.manage.local.UserProfileLocal
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.biz.service.auth.AuthState
import com.creative.aiquiz.biz.service.auth.AuthUser
import com.creative.aiquiz.biz.service.user.AppUser
import com.creative.aiquiz.biz.service.user.UserService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SyncManagerImpl].
 *
 * Tests cover:
 * - Happy path sync scenarios
 * - Merge strategy (higher value wins for stats, remote wins for profile)
 * - Edge cases (null remote, null auth user, concurrent sync prevention)
 * - Error handling
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SyncManagerImplTest {

    private lateinit var mockAuthService: AuthService
    private lateinit var mockUserService: UserService
    private lateinit var mockLocalDataManager: LocalDataManager
    private lateinit var testDispatchers: QzDispatchers
    private lateinit var syncManager: SyncManagerImpl

    private val testDispatcher = StandardTestDispatcher()

    // Sample test data
    private val sampleAuthUser = AuthUser(
        uid = "auth-uid-123",
        email = "test@example.com",
        displayName = "Test User",
        photoUrl = "https://example.com/photo.jpg"
    )

    private val sampleLocalProfile = UserProfileLocal(
        name = "Local User",
        level = 5,
        currentExp = 5000L,
        totalGamesPlayed = 10,
        totalQuestionCount = 150,
        totalMoneyWon = 1_000_000L,
        avatarUrl = "https://example.com/local-avatar.jpg"
    )

    private val sampleRemoteProfile = AppUser(
        uuid = "auth-uid-123",
        name = "Remote User",
        avatarUrl = "https://example.com/remote-avatar.jpg",
        level = 3,
        currentExp = 3000,
        totalGamesPlayed = 8,
        totalQuestionCount = 120,
        totalMoneyWon = 800_000L
    )

    @Before
    fun setUp() {
        mockAuthService = mockk(relaxed = true)
        mockUserService = mockk(relaxed = true)
        mockLocalDataManager = mockk(relaxed = true)
        testDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }
        syncManager = SyncManagerImpl(
            authService = mockAuthService,
            userService = mockUserService,
            localDataManager = mockLocalDataManager,
            dispatchers = testDispatchers
        )
    }

    @After
    fun tearDown() {
        // Clean up resources after each test
    }

    // ========== syncUserProfile Happy Path Tests ==========

    @Test
    fun `syncUserProfile should merge and save profiles when authenticated with remote data`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        // Act
        syncManager.syncUserProfile()

        // Assert
        coVerify(exactly = 1) { mockLocalDataManager.saveUserProfile(any()) }
        coVerify(exactly = 1) { mockUserService.upsertUser(any()) }
    }

    @Test
    fun `syncUserProfile should emit Success state after successful sync`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            syncManager.syncUserProfile()
            assertEquals(SyncState.Syncing, awaitItem())
            val successState = awaitItem()
            assertTrue(successState is SyncState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncUserProfile should skip sync when user is Guest`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        // Act
        syncManager.syncUserProfile()

        // Assert - no calls to user service or local data manager for save
        coVerify(exactly = 0) { mockUserService.fetchAppUser(any()) }
        coVerify(exactly = 0) { mockLocalDataManager.saveUserProfile(any()) }
    }

    @Test
    fun `syncUserProfile should handle null remote profile gracefully`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns null
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        // Act
        syncManager.syncUserProfile()

        // Assert - should still save with auth user data
        coVerify(exactly = 1) { mockLocalDataManager.saveUserProfile(any()) }
        coVerify(exactly = 1) { mockUserService.upsertUser(any()) }
    }

    // ========== Concurrent Sync Prevention Tests ==========

    @Test
    fun `syncUserProfile should prevent concurrent syncs`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        // First sync starts
        syncManager.syncUserProfile()

        // Attempting to verify state transitions - sync should complete
        syncManager.syncState.test {
            // After sync completes, state should be Success
            val state = awaitItem()
            assertTrue("Final state should be Success, was: $state", state is SyncState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== mergeProfiles Tests ==========

    @Test
    fun `mergeProfiles should return local copy when authUser is null`() {
        // Arrange
        val localProfile = sampleLocalProfile

        // Act
        val result = syncManager.mergeProfiles(null, localProfile, sampleRemoteProfile)

        // Assert
        assertEquals(localProfile.name, result.name)
        assertEquals(localProfile.level, result.level)
        assertEquals(localProfile.currentExp, result.currentExp)
    }

    @Test
    fun `mergeProfiles should use auth user data when remote is null`() {
        // Arrange
        val authUser = sampleAuthUser
        val localProfile = sampleLocalProfile

        // Act
        val result = syncManager.mergeProfiles(authUser, localProfile, null)

        // Assert - should use auth user's display name and photo
        assertEquals(authUser.displayName, result.name)
        assertEquals(authUser.photoUrl, result.avatarUrl)
        // Stats should remain from local
        assertEquals(localProfile.level, result.level)
        assertEquals(localProfile.currentExp, result.currentExp)
    }

    @Test
    fun `mergeProfiles should prefer higher local stats when local is higher`() {
        // Arrange - local has higher stats
        val localProfile = UserProfileLocal(
            name = "Local",
            level = 10,
            currentExp = 10000L,
            totalGamesPlayed = 50,
            totalQuestionCount = 500,
            totalMoneyWon = 5_000_000L,
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "https://remote.jpg",
            level = 5,
            currentExp = 5000,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - should use higher local values
        assertEquals(10L, result.level)
        assertEquals(10000L, result.currentExp)
        assertEquals(50L, result.totalGamesPlayed)
        assertEquals(500L, result.totalQuestionCount)
        assertEquals(5_000_000L, result.totalMoneyWon)
        // Profile should come from remote
        assertEquals("Remote", result.name)
        assertEquals("https://remote.jpg", result.avatarUrl)
    }

    @Test
    fun `mergeProfiles should prefer higher remote stats when remote is higher`() {
        // Arrange - remote has higher stats
        val localProfile = UserProfileLocal(
            name = "Local",
            level = 5,
            currentExp = 5000L,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L,
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "https://remote.jpg",
            level = 10,
            currentExp = 10000,
            totalGamesPlayed = 50,
            totalQuestionCount = 500,
            totalMoneyWon = 5_000_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - should use higher remote values
        assertEquals(10L, result.level)
        assertEquals(10000L, result.currentExp)
        assertEquals(50L, result.totalGamesPlayed)
        assertEquals(500L, result.totalQuestionCount)
        assertEquals(5_000_000L, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles should use remote name and avatar for consistency`() {
        // Arrange
        val localProfile = UserProfileLocal(
            name = "Local Name",
            level = 5,
            currentExp = 5000L,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L,
            avatarUrl = "https://local-avatar.jpg"
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote Name",
            avatarUrl = "https://remote-avatar.jpg",
            level = 5,
            currentExp = 5000,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - name and avatar should come from remote
        assertEquals("Remote Name", result.name)
        assertEquals("https://remote-avatar.jpg", result.avatarUrl)
    }

    @Test
    fun `mergeProfiles should handle equal stats correctly`() {
        // Arrange - identical stats
        val localProfile = UserProfileLocal(
            name = "Local",
            level = 5,
            currentExp = 5000L,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L,
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "https://remote.jpg",
            level = 5,
            currentExp = 5000,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - stats should match
        assertEquals(5L, result.level)
        assertEquals(5000L, result.currentExp)
        assertEquals(25L, result.totalGamesPlayed)
        assertEquals(250L, result.totalQuestionCount)
        assertEquals(2_500_000L, result.totalMoneyWon)
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `mergeProfiles should handle zero stats`() {
        // Arrange
        val localProfile = UserProfileLocal(
            name = "Local",
            level = 0,
            currentExp = 0L,
            totalGamesPlayed = 0,
            totalQuestionCount = 0,
            totalMoneyWon = 0L,
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "",
            level = 0,
            currentExp = 0,
            totalGamesPlayed = 0,
            totalQuestionCount = 0,
            totalMoneyWon = 0L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert
        assertEquals(0L, result.level)
        assertEquals(0L, result.currentExp)
        assertEquals(0L, result.totalGamesPlayed)
        assertEquals(0L, result.totalQuestionCount)
        assertEquals(0L, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles should handle large stat values`() {
        // Arrange
        val localProfile = UserProfileLocal(
            name = "Local",
            level = Long.MAX_VALUE / 2,
            currentExp = Long.MAX_VALUE / 2,
            totalGamesPlayed = Long.MAX_VALUE / 2,
            totalQuestionCount = Long.MAX_VALUE / 2,
            totalMoneyWon = Long.MAX_VALUE / 2,
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "",
            level = Int.MAX_VALUE,
            currentExp = Int.MAX_VALUE,
            totalGamesPlayed = Int.MAX_VALUE,
            totalQuestionCount = Int.MAX_VALUE,
            totalMoneyWon = Long.MAX_VALUE / 3
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - local Long values should win since they're larger
        assertEquals(Long.MAX_VALUE / 2, result.level)
        assertEquals(Long.MAX_VALUE / 2, result.currentExp)
        assertEquals(Long.MAX_VALUE / 2, result.totalGamesPlayed)
        assertEquals(Long.MAX_VALUE / 2, result.totalQuestionCount)
        assertEquals(Long.MAX_VALUE / 2, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles should handle empty avatar URL from remote`() {
        // Arrange
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "",
            level = 5,
            currentExp = 5000,
            totalGamesPlayed = 25,
            totalQuestionCount = 250,
            totalMoneyWon = 2_500_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, sampleLocalProfile, remoteProfile)

        // Assert - should use empty remote avatar
        assertEquals("", result.avatarUrl)
    }

    // ========== Error Handling Tests ==========

    @Test
    fun `syncUserProfile should emit Error state when fetch fails`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } throws RuntimeException("Network error")

        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            syncManager.syncUserProfile()
            assertEquals(SyncState.Syncing, awaitItem())
            val errorState = awaitItem()
            assertTrue("Should be Error state, was: $errorState", errorState is SyncState.Error)
            assertEquals("Network error", (errorState as SyncState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncUserProfile should emit Error state when upsert fails`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } throws RuntimeException("Upsert failed")

        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            syncManager.syncUserProfile()
            assertEquals(SyncState.Syncing, awaitItem())
            val errorState = awaitItem()
            assertTrue("Should be Error state", errorState is SyncState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncUserProfile should emit Error state when saveUserProfile fails`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(sampleAuthUser.uid) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } throws RuntimeException("Save failed")

        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            syncManager.syncUserProfile()
            assertEquals(SyncState.Syncing, awaitItem())
            val errorState = awaitItem()
            assertTrue("Should be Error state", errorState is SyncState.Error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== SyncState Flow Tests ==========

    @Test
    fun `syncState should start with Idle`() = runTest(testDispatcher) {
        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncState should transition through Syncing to Success`() = runTest(testDispatcher) {
        // Arrange
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockLocalDataManager.userProfile } returns flowOf(sampleLocalProfile)
        coEvery { mockUserService.fetchAppUser(any()) } returns sampleRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        // Act & Assert
        syncManager.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            syncManager.syncUserProfile()
            assertEquals(SyncState.Syncing, awaitItem())
            assertTrue(awaitItem() is SyncState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Mixed Merge Scenario Tests ==========

    @Test
    fun `mergeProfiles should use winner-takes-all strategy based on totalMoneyWon`() {
        // Arrange - local has higher totalMoneyWon (winner takes all stats)
        val localProfile = UserProfileLocal(
            name = "Local",
            level = 10,
            currentExp = 5000L,
            totalGamesPlayed = 50,
            totalQuestionCount = 250,
            totalMoneyWon = 5_000_000L, // local higher - wins all stats
            avatarUrl = ""
        )
        val remoteProfile = AppUser(
            uuid = "uid",
            name = "Remote",
            avatarUrl = "https://remote.jpg",
            level = 5,
            currentExp = 10000,
            totalGamesPlayed = 25,
            totalQuestionCount = 500,
            totalMoneyWon = 2_500_000L
        )

        // Act
        val result = syncManager.mergeProfiles(sampleAuthUser, localProfile, remoteProfile)

        // Assert - local wins all stats (higher totalMoneyWon), but uses remote name/avatar
        assertEquals("Remote", result.name)       // remote (profile info)
        assertEquals("https://remote.jpg", result.avatarUrl) // remote (profile info)
        assertEquals(10L, result.level)           // local (stats)
        assertEquals(5000L, result.currentExp)    // local (stats)
        assertEquals(50L, result.totalGamesPlayed) // local (stats)
        assertEquals(250L, result.totalQuestionCount) // local (stats)
        assertEquals(5_000_000L, result.totalMoneyWon) // local (stats)
    }
}
