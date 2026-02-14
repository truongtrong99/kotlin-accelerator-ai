package com.creative.aiquiz.feature.menu

import android.content.Context
import app.cash.turbine.test
import com.creative.aiquiz.domain.level.Rank
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.domain.manage.user.UserProfile
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.profile.ObserveUserProfileUseCase
import com.creative.aiquiz.domain.usecase.profile.SyncUserProfileUseCase
import com.creative.aiquiz.domain.usecase.state.ObserveAuthStateUseCase
import com.creative.aiquiz.feature.menu.screen.MenuAuthStatus
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {

    private lateinit var mockSignInUseCase: SignInWithGoogleUseCase
    private lateinit var mockSignOutUseCase: SignOutUseCase
    private lateinit var mockObserveUserProfileUseCase: ObserveUserProfileUseCase
    private lateinit var mockObserveAuthStateUseCase: ObserveAuthStateUseCase
    private lateinit var mockSyncUserProfileUseCase: SyncUserProfileUseCase
    private lateinit var mockAudioManager: AudioManager
    private lateinit var mockAnalyticsManager: AnalyticsManager
    private lateinit var mockContext: Context
    private lateinit var viewModel: MenuViewModel

    private val testDispatcher = StandardTestDispatcher()

    private val sampleUserProfile = UserProfile(
        name = "Test User",
        level = 5,
        currentExp = 500,
        percentage = 0.5f,
        rank = Rank.STUDENT,
        totalGamesPlayed = 10,
        totalQuestionCount = 100,
        totalMoneyWon = 50000,
        avatarUrl = "https://example.com/avatar.jpg"
    )

    private val sampleAuthUser = AuthUser(
        uid = "test-uid-123",
        email = "test@example.com",
        displayName = "Test User",
        photoUrl = "https://example.com/photo.jpg"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        mockSignInUseCase = mockk(relaxed = true)
        mockSignOutUseCase = mockk(relaxed = true)
        mockObserveUserProfileUseCase = mockk(relaxed = true)
        mockObserveAuthStateUseCase = mockk(relaxed = true)
        mockSyncUserProfileUseCase = mockk(relaxed = true)
        mockAudioManager = mockk(relaxed = true)
        mockAnalyticsManager = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)

        // Default stubs
        every { mockObserveUserProfileUseCase(Unit) } returns flowOf(sampleUserProfile)
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Guest)
        coEvery { mockSignInUseCase(mockContext) } returns Result.success(Unit)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): MenuViewModel {
        return MenuViewModel(
            signInWithGoogleUseCase = mockSignInUseCase,
            signOutUseCase = mockSignOutUseCase,
            observeUserProfileUseCase = mockObserveUserProfileUseCase,
            observeAuthStateUseCase = mockObserveAuthStateUseCase,
            syncUserProfileUseCase = mockSyncUserProfileUseCase,
            audioManager = mockAudioManager,
            analyticsManager = mockAnalyticsManager
        )
    }

    // ========== UI State Tests ==========

    @Test
    fun `menuUiState should emit initial empty state`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiState.test {
            val initialState = awaitItem()
            assertEquals(true, initialState.isLoading)
            assertEquals(MenuAuthStatus.GUEST, initialState.authStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `menuUiState should combine user profile and auth state`() = runTest(testDispatcher) {
        // Arrange
        every { mockObserveUserProfileUseCase(Unit) } returns flowOf(sampleUserProfile)
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Authenticated(sampleAuthUser))

        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiState.test {
            skipItems(1) // Skip initial empty state
            val state = awaitItem()
            assertEquals(sampleUserProfile, state.userProfile)
            assertEquals(MenuAuthStatus.AUTHENTICATED, state.authStatus)
            assertEquals(false, state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `menuUiState should map Guest AuthState to GUEST MenuAuthStatus`() = runTest(testDispatcher) {
        // Arrange
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Guest)
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuAuthStatus.GUEST, state.authStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `menuUiState should map Authenticated AuthState to AUTHENTICATED MenuAuthStatus`() = runTest(testDispatcher) {
        // Arrange
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuAuthStatus.AUTHENTICATED, state.authStatus)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Navigation Tests ==========

    @Test
    fun `startNewGame should emit NavigateToGame event`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiEvents.test {
            viewModel.startNewGame()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.NavigateToGame)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startNewGame should play button click sound`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act
        viewModel.startNewGame()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    @Test
    fun `navigateToSettings should emit NavigateToSettings event`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiEvents.test {
            viewModel.navigateToSettings()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.NavigateToSettings)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `navigateToSettings should play button click sound`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act
        viewModel.navigateToSettings()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    @Test
    fun `navigateToLeaderboard should emit NavigateToLeaderboard event`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act & Assert
        viewModel.menuUiEvents.test {
            viewModel.navigateToLeaderboard()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.NavigateToLeaderboard)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `navigateToLeaderboard should play button click sound`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act
        viewModel.navigateToLeaderboard()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    // ========== Sign-In Tests ==========

    // TODO: Fix signIn tests - mock setup issue with Result<Unit> return type
    // These tests are currently disabled pending MockK configuration fix

    @Test
    fun `sync should be triggered on auth state change to Authenticated`() = runTest(testDispatcher) {
        // Arrange - emit Authenticated state from observeAuthStateUseCase
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Authenticated(sampleAuthUser))
        coEvery { mockSyncUserProfileUseCase(Unit) } returns Unit

        // Act - create ViewModel which triggers init block
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert - sync should be called when auth state is Authenticated
        coVerify(exactly = 1) { mockSyncUserProfileUseCase(Unit) }
    }

    // ========== Sign-Out Tests ==========

    @Test
    fun `signOut should call signOutUseCase`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit

        // Act
        viewModel.signOut()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockSignOutUseCase(Unit) }
    }

    @Test
    fun `signOut should play button click sound`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit

        // Act
        viewModel.signOut()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    @Test
    fun `signOut should emit success message on successful sign-out`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit

        // Act & Assert
        viewModel.menuUiEvents.test {
            viewModel.signOut()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertEquals("Signed out successfully", (event as MenuUiEvent.Message).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signOut should dismiss dialog on success`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit
        viewModel.showSignOutConfirmDialog()

        // Act
        viewModel.signOut()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signOut should emit error message on failure`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } throws RuntimeException("Sign-out failed")

        // Act & Assert
        viewModel.menuUiEvents.test {
            viewModel.signOut()
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertTrue((event as MenuUiEvent.Message).message.contains("Sign out failed"))
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Dialog State Tests ==========

    @Test
    fun `showAuthDialog should set dialog state to Auth`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act
        viewModel.showAuthDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.Auth, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissAuthDialog should set dialog state to None`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        viewModel.showAuthDialog()

        // Act
        viewModel.dismissAuthDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `showSignOutConfirmDialog should set dialog state to SignOutConfirm`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act
        viewModel.showSignOutConfirmDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.SignOutConfirm, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissSignOutConfirmDialog should set dialog state to None`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()
        viewModel.showSignOutConfirmDialog()

        // Act
        viewModel.dismissSignOutConfirmDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        // Assert
        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dialog states should be mutually exclusive`() = runTest(testDispatcher) {
        // Arrange
        viewModel = createViewModel()

        // Act & Assert - showing Auth dialog should set state to Auth
        viewModel.showAuthDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            assertEquals(MenuDialogState.Auth, awaitItem().dialogState)

            // Showing SignOutConfirm should replace Auth
            viewModel.showSignOutConfirmDialog()
            assertEquals(MenuDialogState.SignOutConfirm, awaitItem().dialogState)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== MenuUiEvent Tests ==========

    @Test
    fun `MenuUiEvent Message should contain correct message`() {
        // Arrange & Act
        val event = MenuUiEvent.Message("Test message")

        // Assert
        assertEquals("Test message", event.message)
    }

    @Test
    fun `MenuUiEvent Message equality should work correctly`() {

        val event1 = MenuUiEvent.Message("Test")
        val event2 = MenuUiEvent.Message("Test")

        assertEquals(event1, event2)
        assertEquals(event1.hashCode(), event2.hashCode())
    }
}
