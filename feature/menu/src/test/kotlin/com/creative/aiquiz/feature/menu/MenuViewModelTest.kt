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
import com.creative.aiquiz.domain.usecase.auth.EmailCredentials
import com.creative.aiquiz.domain.usecase.auth.ResetPasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.SignInWithGoogleUseCase
import com.creative.aiquiz.domain.usecase.auth.SignOutUseCase
import com.creative.aiquiz.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.aiquiz.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.aiquiz.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.aiquiz.domain.usecase.profile.ObserveUserProfileUseCase
import com.creative.aiquiz.domain.usecase.profile.SyncUserProfileUseCase
import com.creative.aiquiz.domain.usecase.state.ObserveAuthStateUseCase
import com.creative.aiquiz.feature.menu.screen.MenuAuthStatus
import com.creative.aiquiz.feature.menu.screen.MenuDialogState
import com.creative.aiquiz.feature.menu.viewmodel.MenuUiEvent
import com.creative.aiquiz.feature.menu.viewmodel.MenuViewModel
import com.creative.aiquiz.data.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    // Real use cases backed by mocked AuthService to avoid MockK inline class (Result) issues
    private lateinit var mockAuthService: AuthService
    private lateinit var realSignInWithEmailUseCase: SignInWithEmailUseCase
    private lateinit var realSignUpWithEmailUseCase: SignUpWithEmailUseCase
    private lateinit var realResetPasswordUseCase: ResetPasswordUseCase
    private lateinit var realVerifyRecoveryOtpUseCase: VerifyRecoveryOtpUseCase
    private lateinit var realUpdatePasswordUseCase: UpdatePasswordUseCase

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

        // Non-relaxed AuthService mock with answers{} to handle Result inline class
        mockAuthService = mockk()
        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.signUpWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.resetPasswordForEmail(any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.verifyRecoveryOtp(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.updatePassword(any()) } answers { Result.success(Unit) }
        realSignInWithEmailUseCase = SignInWithEmailUseCase(mockAuthService)
        realSignUpWithEmailUseCase = SignUpWithEmailUseCase(mockAuthService)
        realResetPasswordUseCase = ResetPasswordUseCase(mockAuthService)
        realVerifyRecoveryOtpUseCase = VerifyRecoveryOtpUseCase(mockAuthService)
        realUpdatePasswordUseCase = UpdatePasswordUseCase(mockAuthService)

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
            signInWithEmailUseCase = realSignInWithEmailUseCase,
            signUpWithEmailUseCase = realSignUpWithEmailUseCase,
            resetPasswordUseCase = realResetPasswordUseCase,
            verifyRecoveryOtpUseCase = realVerifyRecoveryOtpUseCase,
            updatePasswordUseCase = realUpdatePasswordUseCase,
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

    // ========== Email Auth Tests ==========

    @Test
    fun `showEmailAuthDialog sets EmailAuth dialog state`() = runTest(testDispatcher) {
        viewModel = createViewModel()

        viewModel.showEmailAuthDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertTrue(state.dialogState is MenuDialogState.EmailAuth)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissEmailAuthDialog clears dialog state`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.dismissEmailAuthDialog()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `changeEmailAuthMode updates mode and clears messages`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.changeEmailAuthMode(com.creative.aiquiz.ui.component.auth.EmailAuthMode.SIGN_UP)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            val dialogState = state.dialogState as MenuDialogState.EmailAuth
            assertEquals(com.creative.aiquiz.ui.component.auth.EmailAuthMode.SIGN_UP, dialogState.mode)
            assertNull(dialogState.errorMessage)
            assertNull(dialogState.successMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signInWithEmail with blank fields shows validation error`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.signInWithEmail("", "")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            val dialogState = state.dialogState as MenuDialogState.EmailAuth
            assertEquals("Please fill in all fields", dialogState.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signInWithEmail with invalid email shows validation error`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.signInWithEmail("invalidemail", "password123")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            val dialogState = state.dialogState as MenuDialogState.EmailAuth
            assertEquals("Please enter a valid email", dialogState.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signInWithEmail success dismisses dialog and shows snackbar`() = runTest(testDispatcher) {
        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.menuUiEvents.test {
            viewModel.showEmailAuthDialog()
            viewModel.signInWithEmail("test@email.com", "password123")
            testDispatcher.scheduler.advanceUntilIdle()
            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertEquals("Signed in successfully", (event as MenuUiEvent.Message).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signInWithEmail failure shows mapped error in dialog`() = runTest(testDispatcher) {
        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers {
            Result.failure(RuntimeException("invalid credentials for user"))
        }
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.showEmailAuthDialog()
            viewModel.signInWithEmail("test@email.com", "wrongpass")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.EmailAuth
            assertEquals("Invalid email or password", dialog.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signUpWithEmail with mismatched passwords shows error`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.signUpWithEmail("test@email.com", "password1", "password2")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            val dialogState = state.dialogState as MenuDialogState.EmailAuth
            assertEquals("Passwords do not match", dialogState.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signUpWithEmail success switches to sign-in mode with success message`() = runTest(testDispatcher) {
        coEvery { mockAuthService.signUpWithEmail(any(), any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.showEmailAuthDialog()
            viewModel.signUpWithEmail("new@email.com", "password123", "password123")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.EmailAuth
            assertTrue("Expected success message with check your email",
                dialog.successMessage?.contains("check your email") == true)
            assertEquals(com.creative.aiquiz.ui.component.auth.EmailAuthMode.SIGN_IN, dialog.mode)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signUpWithEmail logs SIGN_UP analytics event`() = runTest(testDispatcher) {
        coEvery { mockAuthService.signUpWithEmail(any(), any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.signUpWithEmail("new@email.com", "password123", "password123")
        testDispatcher.scheduler.advanceUntilIdle()

        verify {
            mockAnalyticsManager.logEvent(
                com.creative.aiquiz.data.service.analytics.AnalyticsEvent.SIGN_UP,
                mapOf(com.creative.aiquiz.data.service.analytics.AnalyticsEvent.Param.AUTH_PROVIDER to "email")
            )
        }
    }

    @Test
    fun `resetPassword with blank email shows validation error`() = runTest(testDispatcher) {
        viewModel = createViewModel()
        viewModel.showEmailAuthDialog()

        viewModel.resetPassword("")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.menuUiState.test {
            skipItems(1)
            val state = awaitItem()
            val dialogState = state.dialogState as MenuDialogState.EmailAuth
            assertEquals("Please enter your email", dialogState.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetPassword success transitions to VERIFY_OTP mode`() = runTest(testDispatcher) {
        coEvery { mockAuthService.resetPasswordForEmail(any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.resetPassword("test@email.com")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.EmailAuth
            assertEquals(com.creative.aiquiz.ui.component.auth.EmailAuthMode.VERIFY_OTP, dialog.mode)
            assertTrue("Expected verification code success message",
                dialog.successMessage?.contains("Verification code") == true)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `signInWithEmail completes and resets loading`() = runTest(testDispatcher) {
        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        // Subscribe first, then trigger action
        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.signInWithEmail("test@email.com", "pass123")
            testDispatcher.scheduler.advanceUntilIdle()

            // Consume remaining emissions and check final state
            val finalState = expectMostRecentItem()
            assertFalse(finalState.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== isEmailAuthenticated Tests ==========

    @Test
    fun `isEmailAuthenticated true when email provider`() = runTest(testDispatcher) {
        val emailUser = AuthUser(
            uid = "uid", email = "test@test.com",
            displayName = "Test", photoUrl = "",
            hasEmailProvider = true
        )
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Authenticated(emailUser))

        viewModel = createViewModel()

        viewModel.menuUiState.test {
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem()
            assertTrue(state.isEmailAuthenticated)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isEmailAuthenticated false when Google provider`() = runTest(testDispatcher) {
        val googleUser = AuthUser(
            uid = "uid", email = "test@gmail.com",
            displayName = "Test", photoUrl = "",
            hasEmailProvider = false
        )
        every { mockObserveAuthStateUseCase(Unit) } returns flowOf(AuthState.Authenticated(googleUser))

        viewModel = createViewModel()

        viewModel.menuUiState.test {
            testDispatcher.scheduler.advanceUntilIdle()
            val state = expectMostRecentItem()
            assertFalse(state.isEmailAuthenticated)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Update Password Tests ==========

    @Test
    fun `showUpdatePasswordDialog sets UpdatePassword dialog state`() = runTest(testDispatcher) {
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.showUpdatePasswordDialog()
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            assertTrue(state.dialogState is MenuDialogState.UpdatePassword)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissUpdatePasswordDialog resets to None`() = runTest(testDispatcher) {
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.showUpdatePasswordDialog()
            awaitItem()

            viewModel.dismissUpdatePasswordDialog()
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updatePassword with mismatched passwords shows error`() = runTest(testDispatcher) {
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.updatePassword("password1", "password2")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.UpdatePassword
            assertEquals("Passwords do not match", dialog.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updatePassword with short password shows error`() = runTest(testDispatcher) {
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.updatePassword("12345", "12345")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.UpdatePassword
            assertEquals("Password must be at least 6 characters", dialog.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updatePassword success dismisses dialog and shows snackbar`() = runTest(testDispatcher) {
        coEvery { mockAuthService.updatePassword(any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.menuUiEvents.test {
            viewModel.updatePassword("newPass123", "newPass123")
            testDispatcher.scheduler.advanceUntilIdle()

            val event = awaitItem()
            assertTrue(event is MenuUiEvent.Message)
            assertEquals("Password updated successfully", (event as MenuUiEvent.Message).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updatePassword success dismisses dialog immediately`() = runTest(testDispatcher) {
        coEvery { mockAuthService.updatePassword(any()) } answers { Result.success(Unit) }
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.updatePassword("newPass123", "newPass123")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(MenuDialogState.None, state.dialogState)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updatePassword failure shows mapped error message`() = runTest(testDispatcher) {
        coEvery { mockAuthService.updatePassword(any()) } answers {
            Result.failure(RuntimeException("invalid credentials"))
        }
        viewModel = createViewModel()

        viewModel.menuUiState.test {
            awaitItem() // initial

            viewModel.updatePassword("newPass123", "newPass123")
            testDispatcher.scheduler.advanceUntilIdle()

            val state = expectMostRecentItem()
            val dialog = state.dialogState as MenuDialogState.UpdatePassword
            assertEquals("Invalid email or password", dialog.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
