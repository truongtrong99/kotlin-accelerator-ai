package com.creative.kta.data.service.sync

import app.cash.turbine.test
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.local.UserProfileLocal
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.service.auth.AuthUser
import com.creative.kta.domain.service.sync.SyncState
import com.creative.kta.data.service.user.AppUser
import com.creative.kta.data.service.user.UserService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class SyncManagerImplTest {

    // region Setup
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockAuthService: AuthService
    private lateinit var mockUserService: UserService
    private lateinit var mockLocalDataManager: LocalDataManager
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var sut: SyncManagerImpl

    private val testAuthUser = AuthUser(
        uid = "test-uid-123",
        email = "test@example.com",
        displayName = "Test User",
        photoUrl = "https://example.com/photo.jpg"
    )

    private val testLocalProfile = UserProfileLocal(
        name = "Local User",
        level = 10,
        currentExp = 5000,
        totalGamesPlayed = 50,
        totalQuestionCount = 500,
        totalMoneyWon = 250000,
        avatarUrl = "local-avatar.jpg"
    )

    private val testRemoteProfile = AppUser(
        uuid = "test-uid-123",
        name = "Remote User",
        avatarUrl = "https://example.com/remote-avatar.jpg",
        level = 15,
        currentExp = 8000,
        totalGamesPlayed = 75,
        totalQuestionCount = 750,
        totalMoneyWon = 400000
    )

    @Before
    fun setup() {
        mockAuthService = mockk(relaxed = true)
        mockUserService = mockk(relaxed = true)
        mockLocalDataManager = mockk(relaxed = true)

        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
            override val mainImmediate: CoroutineDispatcher = testDispatcher
        }

        sut = SyncManagerImpl(
            authService = mockAuthService,
            userService = mockUserService,
            localDataManager = mockLocalDataManager,
            dispatchers = mockDispatchers
        )
    }
    // endregion

    // region syncState Flow Tests

    @Test
    fun `syncState when initialized then emits Idle`() = runTest {
        sut.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region syncUserProfile Tests

    @Test
    fun `syncUserProfile when not authenticated then does nothing`() = runTest {
        coEvery { mockAuthService.loadAuthState() } returns AuthState.Guest

        sut.syncUserProfile()

        coVerify(exactly = 0) { mockUserService.fetchAppUser(any()) }
        coVerify(exactly = 0) { mockLocalDataManager.saveUserProfile(any()) }
    }

    @Test
    fun `syncUserProfile when authenticated with remote profile then syncs successfully`() = runTest {
        coEvery { mockAuthService.loadAuthState() } returns AuthState.Authenticated(testAuthUser)
        every { mockLocalDataManager.userProfile } returns flowOf(testLocalProfile)
        coEvery { mockUserService.fetchAppUser(testAuthUser.uid) } returns testRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        sut.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())

            sut.syncUserProfile()

            assertEquals(SyncState.Success("Profile synced to server"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockUserService.fetchAppUser(testAuthUser.uid) }
        coVerify(exactly = 1) { mockLocalDataManager.saveUserProfile(any()) }
        coVerify(exactly = 1) { mockUserService.upsertUser(any()) }
    }

    @Test
    fun `syncUserProfile when authenticated without remote profile then creates from local`() = runTest {
        coEvery { mockAuthService.loadAuthState() } returns AuthState.Authenticated(testAuthUser)
        every { mockLocalDataManager.userProfile } returns flowOf(testLocalProfile)
        coEvery { mockUserService.fetchAppUser(testAuthUser.uid) } returns null
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        sut.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())

            sut.syncUserProfile()

            assertEquals(SyncState.Success("Profile synced to server"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockLocalDataManager.saveUserProfile(any()) }
        coVerify(exactly = 1) { mockUserService.upsertUser(any()) }
    }

    @Test
    fun `syncUserProfile when sync fails then emits Error state`() = runTest {
        coEvery { mockAuthService.loadAuthState() } returns AuthState.Authenticated(testAuthUser)
        every { mockLocalDataManager.userProfile } returns flowOf(testLocalProfile)
        coEvery { mockUserService.fetchAppUser(any()) } throws RuntimeException("Network error")

        sut.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())

            sut.syncUserProfile()

            val state = awaitItem()
            assertTrue(state is SyncState.Error)
            assertEquals("Network error", (state as SyncState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `syncUserProfile when transitions through states then emits Success after Idle`() = runTest {
        coEvery { mockAuthService.loadAuthState() } returns AuthState.Authenticated(testAuthUser)
        every { mockLocalDataManager.userProfile } returns flowOf(testLocalProfile)
        coEvery { mockUserService.fetchAppUser(testAuthUser.uid) } returns testRemoteProfile
        coEvery { mockLocalDataManager.saveUserProfile(any()) } returns Unit
        coEvery { mockUserService.upsertUser(any()) } returns Result.success(Unit)

        sut.syncState.test {
            assertEquals(SyncState.Idle, awaitItem())

            sut.syncUserProfile()

            assertEquals(SyncState.Success("Profile synced to server"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // endregion

    // region mergeProfiles Tests

    @Test
    fun `mergeProfiles when authUser is null then returns local copy`() {
        val result = sut.mergeProfiles(
            authUser = null,
            localProfile = testLocalProfile,
            remoteProfile = testRemoteProfile
        )

        assertEquals(testLocalProfile, result)
    }

    @Test
    fun `mergeProfiles when remoteProfile is null then merges auth info with local`() {
        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = testLocalProfile,
            remoteProfile = null
        )

        assertEquals(testAuthUser.displayName, result.name)
        assertEquals(testAuthUser.photoUrl, result.avatarUrl)
        assertEquals(testLocalProfile.level, result.level)
        assertEquals(testLocalProfile.totalMoneyWon, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles when remote has higher money then uses remote stats`() {
        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = testLocalProfile.copy(totalMoneyWon = 100000),
            remoteProfile = testRemoteProfile.copy(totalMoneyWon = 500000)
        )

        assertEquals(testRemoteProfile.name, result.name)
        assertEquals(testRemoteProfile.avatarUrl, result.avatarUrl)
        assertEquals(testRemoteProfile.level.toLong(), result.level)
        assertEquals(testRemoteProfile.currentExp.toLong(), result.currentExp)
        assertEquals(testRemoteProfile.totalGamesPlayed.toLong(), result.totalGamesPlayed)
        assertEquals(testRemoteProfile.totalQuestionCount.toLong(), result.totalQuestionCount)
        assertEquals(500000L, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles when local has higher money then uses local stats with remote identity`() {
        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = testLocalProfile.copy(totalMoneyWon = 600000),
            remoteProfile = testRemoteProfile.copy(totalMoneyWon = 400000)
        )

        // Should keep local stats but use remote name/avatar
        assertEquals(testRemoteProfile.name, result.name)
        assertEquals(testRemoteProfile.avatarUrl, result.avatarUrl)
        assertEquals(testLocalProfile.level, result.level)
        assertEquals(testLocalProfile.currentExp, result.currentExp)
        assertEquals(testLocalProfile.totalGamesPlayed, result.totalGamesPlayed)
        assertEquals(testLocalProfile.totalQuestionCount, result.totalQuestionCount)
        assertEquals(600000L, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles when remote and local money equal then uses remote stats`() {
        val sameMoney = 300000L
        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = testLocalProfile.copy(totalMoneyWon = sameMoney),
            remoteProfile = testRemoteProfile.copy(totalMoneyWon = sameMoney)
        )

        // When equal, uses remote (useRemote = totalMoneyWon >= localProfile.totalMoneyWon)
        assertEquals(testRemoteProfile.level.toLong(), result.level)
        assertEquals(sameMoney, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles when remote profile exists then always uses remote name and avatar`() {
        val localHigherMoney = testLocalProfile.copy(totalMoneyWon = 600000)
        val remoteHigherMoney = testRemoteProfile.copy(totalMoneyWon = 100000)

        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = localHigherMoney,
            remoteProfile = remoteHigherMoney
        )

        // Even with local having higher stats, name/avatar come from remote
        assertEquals(testRemoteProfile.name, result.name)
        assertEquals(testRemoteProfile.avatarUrl, result.avatarUrl)
    }

    // endregion

    // region Edge Cases

    @Test
    fun `mergeProfiles when remote has zero money and local has progress then keeps local`() {
        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = testLocalProfile.copy(totalMoneyWon = 50000, level = 5),
            remoteProfile = testRemoteProfile.copy(totalMoneyWon = 0, level = 1)
        )

        assertEquals(5L, result.level)
        assertEquals(50000L, result.totalMoneyWon)
    }

    @Test
    fun `mergeProfiles when both profiles have zero stats then merges safely`() {
        val emptyLocal = testLocalProfile.copy(
            totalMoneyWon = 0,
            level = 1,
            currentExp = 0,
            totalGamesPlayed = 0,
            totalQuestionCount = 0
        )
        val emptyRemote = testRemoteProfile.copy(
            totalMoneyWon = 0,
            level = 1,
            currentExp = 0,
            totalGamesPlayed = 0,
            totalQuestionCount = 0
        )

        val result = sut.mergeProfiles(
            authUser = testAuthUser,
            localProfile = emptyLocal,
            remoteProfile = emptyRemote
        )

        assertEquals(testRemoteProfile.name, result.name)
        assertEquals(0L, result.totalMoneyWon)
    }

}
