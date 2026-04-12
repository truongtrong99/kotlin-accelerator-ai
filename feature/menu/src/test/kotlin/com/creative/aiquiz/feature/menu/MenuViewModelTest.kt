package com.creative.aiquiz.feature.menu

import android.content.Context
import app.cash.turbine.test
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.domain.manage.user.UserProfile
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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

    private val testDispatcher = StandardTestDispatcher()

    private val mockAuthService: AuthService = mockk()
    private val mockUserProfileManager: UserProfileManager = mockk()
    private val mockAudioManager: AudioManager = mockk(relaxed = true)
    private val mockAnalyticsManager: AnalyticsManager = mockk(relaxed = true)
    private val mockSignInUseCase: SignInWithGoogleUseCase = mockk(relaxed = true)
    private val mockSignOutUseCase: SignOutUseCase = mockk(relaxed = true)

    private lateinit var realSignInWithEmailUseCase: SignInWithEmailUseCase
    private lateinit var realSignUpWithEmailUseCase: SignUpWithEmailUseCase
    private lateinit var realResetPasswordUseCase: ResetPasswordUseCase
    private lateinit var realVerifyRecoveryOtpUseCase: VerifyRecoveryOtpUseCase
    private lateinit var realUpdatePasswordUseCase: UpdatePasswordUseCase

    private val userProfileFlow = MutableStateFlow(UserProfile.createDefault())
    private val authStateFlow = MutableStateFlow<AuthState>(AuthState.Guest)

    private val sampleUserProfile = UserProfile(
        name = "Test User",
        level = 5,
        currentExp = 500,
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

        every { mockUserProfileManager.userProfile } returns userProfileFlow
        every { mockAuthService.authState } returns authStateFlow

        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.signUpWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.resetPasswordForEmail(any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.verifyRecoveryOtp(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.updatePassword(any()) } answers { Result.success(Unit) }

        realSignInWithEmailUseCase = SignInWithEmailUseCase(mockAuthService, mockk(relaxed = true))
        realSignUpWithEmailUseCase = SignUpWithEmailUseCase(mockAuthService)
        realResetPasswordUseCase = ResetPasswordUseCase(mockAuthService)
        realVerifyRecoveryOtpUseCase = VerifyRecoveryOtpUseCase(mockAuthService)
        realUpdatePasswordUseCase = UpdatePasswordUseCase(mockAuthService)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): MenuViewModel {
        return MenuViewModel(
            signInWithGoogleUseCase = mockSignInUseCase,
            signInWithEmailUseCase = realSignInWithEmailUseCase,
            signUpWithEmailUseCase = realSignUpWithEmailUseCase,
            resetPasswordUseCase = realResetPasswordUseCase,
            verifyRecoveryOtpUseCase = realVerifyRecoveryOtpUseCase,
            updatePasswordUseCase = realUpdatePasswordUseCase,
            signOutUseCase = mockSignOutUseCase,
            userProfileManager = mockUserProfileManager,
            authService = mockAuthService,
            audioManager = mockAudioManager,
            analyticsManager = mockAnalyticsManager,
        )
    }

    // ========== ContentState Mapping Tests ==========

    @Test
    fun `contentState emits initial empty state`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.contentState.test {
            val initial = awaitItem()
            assertEquals(true, initial.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `contentState reflects profile changes`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.contentState.test {
            awaitItem() // initial

            userProfileFlow.value = sampleUserProfile
            advanceUntilIdle()

            val updated = expectMostRecentItem()
            assertEquals("Test User", updated.userPanelUiState.userProfile.name)
            assertEquals(5L, updated.userPanelUiState.userProfile.level)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `contentState combines profile and auth state`() = runTest(testDispatcher) {
        userProfileFlow.value = sampleUserProfile
        authStateFlow.value = AuthState.Authenticated(sampleAuthUser)
        val viewModel = createViewModel()

        viewModel.contentState.test {
            advanceUntilIdle()
            val state = expectMostRecentItem()
            assertEquals("Test User", state.userPanelUiState.userProfile.name)
            assertEquals(false, state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Navigation Tests ==========

    @Test
    fun `startNewGame plays button click and emits NavigateToGame`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.menuUiEvents.test {
            viewModel.startNewGame()
            advanceUntilIdle()

            viewModel.startGameWithCategory(null)
            advanceUntilIdle()

            val event = awaitItem()
            assertTrue(event is MenuUiEvent.NavigateToGame)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    @Test
    fun `navigateToSettings shows Settings dialog`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.navigateToSettings()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    @Test
    fun `navigateToLeaderboard shows Leaderboard dialog`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.navigateToLeaderboard()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Leaderboard, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
    }

    // ========== Auth Tests ==========

    @Test
    fun `signOut calls signOutUseCase and emits success`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit

        viewModel.menuUiEvents.test {
            viewModel.signOut()
            advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertEquals("Signed out successfully", (event as MenuUiEvent.Message).message)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { mockSignOutUseCase(Unit) }
    }

    @Test
    fun `signOut emits error on failure`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } throws RuntimeException("Sign-out failed")

        viewModel.menuUiEvents.test {
            viewModel.signOut()
            advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertTrue((event as MenuUiEvent.Message).message.contains("Sign out failed"))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signOut dismisses dialog on success`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        coEvery { mockSignOutUseCase(Unit) } returns Unit
        viewModel.showSignOutConfirmDialog()

        viewModel.signOut()
        advanceUntilIdle()

        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Dialog State Tests ==========

    @Test
    fun `showAuthDialog sets dialog to Auth`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.showAuthDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrentDialog sets dialog to None`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.showAuthDialog()
            advanceUntilIdle()
            awaitItem() // Auth

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `showSignOutConfirmDialog sets dialog to SignOutConfirm`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.showSignOutConfirmDialog()
            advanceUntilIdle()
            val item = awaitItem()
            assertTrue(item is MenuDialogState.SignOutConfirm)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onAuthAction shows Auth dialog for guest`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.dialogState.test {
            awaitItem() // initial None
            viewModel.onAuthAction()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onAuthAction shows SignOutConfirm for authenticated user`() = runTest(testDispatcher) {
        authStateFlow.value = AuthState.Authenticated(sampleAuthUser)
        val viewModel = createViewModel()

        viewModel.contentState.test {
            advanceUntilIdle()
            val state = expectMostRecentItem()
            viewModel.dialogState.test {
                awaitItem() // current dialog
                viewModel.onAuthAction()
                advanceUntilIdle()
                val item = awaitItem()
                assertTrue(item is MenuDialogState.SignOutConfirm)
                cancelAndIgnoreRemainingEvents()
            }
            cancelAndIgnoreRemainingEvents()
        }
    }
}
