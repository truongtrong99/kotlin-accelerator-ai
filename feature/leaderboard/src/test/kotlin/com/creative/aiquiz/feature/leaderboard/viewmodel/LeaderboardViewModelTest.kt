package com.creative.aiquiz.feature.leaderboard.viewmodel

import app.cash.turbine.test
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardEntry
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardRepository
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LeaderboardViewModelTest {

    private lateinit var mockLeaderboardRepository: LeaderboardRepository
    private lateinit var mockAuthService: AuthService
    private lateinit var viewModel: LeaderboardViewModel

    private val testDispatcher = StandardTestDispatcher()

    private val sampleEntries = listOf(
        LeaderboardEntry(rank = 1, id = "user1", name = "Alice", avatarUrl = null, level = 10, totalMoneyWon = 15000, totalGamesPlayed = 50),
        LeaderboardEntry(rank = 2, id = "user2", name = "Bob", avatarUrl = null, level = 8, totalMoneyWon = 12000, totalGamesPlayed = 40),
        LeaderboardEntry(rank = 3, id = "user3", name = "Charlie", avatarUrl = null, level = 7, totalMoneyWon = 9000, totalGamesPlayed = 30),
        LeaderboardEntry(rank = 4, id = "user4", name = "David", avatarUrl = null, level = 5, totalMoneyWon = 6000, totalGamesPlayed = 20),
    )

    private val sampleAuthUser = AuthUser(
        uid = "user2",
        email = "bob@example.com",
        displayName = "Bob",
        photoUrl = "https://example.com/bob.jpg"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockLeaderboardRepository = mockk(relaxed = true)
        mockAuthService = mockk(relaxed = true)
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns null
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): LeaderboardViewModel {
        return LeaderboardViewModel(
            leaderboardRepository = mockLeaderboardRepository,
            authService = mockAuthService
        )
    }

    @Test
    fun `initial state should be skeleton placeholders`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val state = awaitItem() as LeaderboardUiState.Success
            assertTrue(state.leaderboard.topProfiles.all { it == null })
            assertNull(state.leaderboard.myProfile)
            assertTrue(state.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should emit Success with leaderboard data when entries exist`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals(4, state.leaderboard.topProfiles.size)
            assertFalse(state.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should emit Empty when no entries exist`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(emptyList())
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem()
            assertTrue(state is LeaderboardUiState.Empty)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should map rank 1 to GOLD tier`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals(UserProfileTier.GOLD.displayName, success.leaderboard.topProfiles[0]?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should map rank 2 to SILVER tier`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals(UserProfileTier.SILVER.displayName, success.leaderboard.topProfiles[1]?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should map rank 3 to BRONZE tier`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals(UserProfileTier.BRONZE.displayName, success.leaderboard.topProfiles[2]?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should map rank 4+ to NORMAL tier`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals(UserProfileTier.NORMAL.displayName, success.leaderboard.topProfiles[3]?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should show user rank when authenticated`() = runTest(testDispatcher) {
        val userRankEntry = LeaderboardEntry(
            rank = 2, id = "user2", name = "Bob", avatarUrl = null,
            level = 8, totalMoneyWon = 12000, totalGamesPlayed = 40
        )
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockLeaderboardRepository.getUserRank("user2") } returns Result.success(userRankEntry)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Authenticated(sampleAuthUser))

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals("Bob", success.leaderboard.myProfile?.name)
            assertEquals(UserProfileTier.MY_PROFILE.displayName, success.leaderboard.myProfile?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should show default profile when guest user`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals("You", success.leaderboard.myProfile?.name)
            assertEquals(UserProfileTier.MY_PROFILE.displayName, success.leaderboard.myProfile?.tier)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `navigateBack should emit NavigateBack event`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.navigationEvents.test {
            viewModel.navigateBack()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is LeaderboardNavigationEvent.NavigateBack)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadLeaderboard should refresh data`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip initial skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            awaitItem() // Skip initial Success

            // Trigger reload
            viewModel.loadLeaderboard()
            testDispatcher.scheduler.advanceUntilIdle()
            val reloaded = expectMostRecentItem() as LeaderboardUiState.Success
            assertFalse(reloaded.isRefreshing)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should format money with dollar sign and commas`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals("$15,000", success.leaderboard.topProfiles[0]?.totalMoney)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should format level with Lv prefix`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertEquals("Lv.10", success.leaderboard.topProfiles[0]?.level)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Error state, caching, and pull-to-refresh tests ---

    @Test
    fun `should emit Error when fetch fails and no cache exists`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns
            Result.failure(RuntimeException("Network error"))
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns null
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem()
            assertTrue(state is LeaderboardUiState.Error)
            assertEquals("Network error", (state as LeaderboardUiState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should emit Error with fallback message when exception has no message`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns
            Result.failure(RuntimeException())
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns null
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem()
            assertTrue(state is LeaderboardUiState.Error)
            assertEquals("Failed to load leaderboard", (state as LeaderboardUiState.Error).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should show cached data with isRefreshing when cache exists`() = runTest(testDispatcher) {
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns sampleEntries
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue("Expected Success (skeleton) initially", initial is LeaderboardUiState.Success)

            testDispatcher.scheduler.advanceUntilIdle()

            val finalState = expectMostRecentItem()
            assertTrue(finalState is LeaderboardUiState.Success)
            assertFalse((finalState as LeaderboardUiState.Success).isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should keep cached data when refresh fails`() = runTest(testDispatcher) {
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns sampleEntries
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns
            Result.failure(RuntimeException("Network error"))
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue("Expected Success (skeleton) initially", initial is LeaderboardUiState.Success)

            testDispatcher.scheduler.advanceUntilIdle()

            val staleState = expectMostRecentItem()
            assertTrue("Expected Success with stale data, got $staleState", staleState is LeaderboardUiState.Success)
            assertFalse((staleState as LeaderboardUiState.Success).isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Success state should have isRefreshing false by default`() = runTest(testDispatcher) {
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)

        viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem() // Skip skeleton
            testDispatcher.scheduler.advanceUntilIdle()
            val success = expectMostRecentItem() as LeaderboardUiState.Success
            assertFalse(success.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should show inline error when fetch fails with existing data`() = runTest(testDispatcher) {
        // First load succeeds
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.success(sampleEntries)
        coEvery { mockAuthService.authState } returns flowOf(AuthState.Guest)
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Second load fails
        coEvery { mockLeaderboardRepository.fetchLeaderboard(any()) } returns Result.failure(RuntimeException("Network"))
        every { mockLeaderboardRepository.getCachedLeaderboard() } returns sampleEntries

        viewModel.uiState.test {
            viewModel.loadLeaderboard()
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem() as LeaderboardUiState.Success
            assertNotNull(state.errorMessage)
            assertFalse(state.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
