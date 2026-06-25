package com.creative.kta.feature.menu

import app.cash.turbine.test
import com.creative.kta.domain.service.audio.AudioManager
import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.manage.user.UserProfile
import com.creative.kta.domain.manage.user.UserProfileManager
import com.creative.kta.domain.usecase.auth.ResetPasswordUseCase
import com.creative.kta.domain.usecase.auth.SignInWithEmailUseCase
import com.creative.kta.domain.usecase.auth.SignUpWithEmailUseCase
import com.creative.kta.domain.usecase.auth.UpdatePasswordUseCase
import com.creative.kta.domain.usecase.auth.VerifyRecoveryOtpUseCase
import com.creative.kta.feature.menu.screen.MenuDialogState
import com.creative.kta.feature.menu.viewmodel.MenuReducer
import com.creative.kta.feature.menu.viewmodel.MenuViewModel
import io.mockk.coEvery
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelDialogQueueTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: MenuViewModel

    private val mockAuthService: AuthService = mockk()
    private val mockUserProfileManager: UserProfileManager = mockk()
    private val mockAudioManager: AudioManager = mockk(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        every { mockUserProfileManager.userProfile } returns MutableStateFlow(UserProfile.createDefault())
        every { mockAuthService.authState } returns MutableStateFlow<AuthState>(AuthState.Guest)

        coEvery { mockAuthService.signInWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.signUpWithEmail(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.resetPasswordForEmail(any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.verifyRecoveryOtp(any(), any()) } answers { Result.success(Unit) }
        coEvery { mockAuthService.updatePassword(any()) } answers { Result.success(Unit) }

        viewModel = createViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): MenuViewModel {
        return MenuViewModel(
            reducer = MenuReducer(),
            signInWithGoogleUseCase = mockk(relaxed = true),
            signInWithEmailUseCase = SignInWithEmailUseCase(mockAuthService, mockk(relaxed = true)),
            signUpWithEmailUseCase = SignUpWithEmailUseCase(mockAuthService),
            resetPasswordUseCase = ResetPasswordUseCase(mockAuthService),
            verifyRecoveryOtpUseCase = VerifyRecoveryOtpUseCase(mockAuthService),
            updatePasswordUseCase = UpdatePasswordUseCase(mockAuthService),
            signOutUseCase = mockk(relaxed = true),
            userProfileManager = mockUserProfileManager,
            authService = mockAuthService,
            audioManager = mockAudioManager,
            analyticsManager = mockk<AnalyticsManager>(relaxed = true),
        )
    }

    @Test
    fun `enqueue shows dialog as current`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())
            viewModel.navigateToSettings()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismiss removes head and next becomes current`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.navigateToSettings()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())

            viewModel.showAuthDialog()
            advanceUntilIdle()

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `FIFO order preserved - first enqueued shows first`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.navigateToSettings()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())

            viewModel.navigateToLeaderboard()
            advanceUntilIdle()

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Leaderboard, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `duplicate dialog not enqueued twice`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.navigateToSettings()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())

            viewModel.navigateToSettings() // duplicate
            advanceUntilIdle()

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismiss on empty queue is no-op`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())
            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `auth delegate enqueue integrates with same queue`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.showAuthDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `show email auth dialog replaces current auth dialog`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.showAuthDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())

            viewModel.showEmailAuthDialog()
            advanceUntilIdle()
            assertEquals(true, awaitItem() is MenuDialogState.EmailAuth)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `sequential flow - dismiss A reveals B`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.showAuthDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Auth, awaitItem())

            viewModel.navigateToSettings()
            advanceUntilIdle()

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.Settings, awaitItem())

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `auth email mode change updates current dialog without changing queue size`() = runTest(testDispatcher) {
        viewModel.dialogState.test {
            assertEquals(MenuDialogState.None, awaitItem())

            viewModel.showEmailAuthDialog()
            advanceUntilIdle()
            val emailAuth = awaitItem()
            assertEquals(true, emailAuth is MenuDialogState.EmailAuth)

            viewModel.changeEmailAuthMode(com.creative.kta.ui.component.auth.EmailAuthMode.SIGN_UP)
            advanceUntilIdle()
            val updated = awaitItem()
            assertEquals(true, updated is MenuDialogState.EmailAuth)
            assertEquals(
                com.creative.kta.ui.component.auth.EmailAuthMode.SIGN_UP,
                (updated as MenuDialogState.EmailAuth).mode
            )

            viewModel.dismissCurrentDialog()
            advanceUntilIdle()
            assertEquals(MenuDialogState.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
