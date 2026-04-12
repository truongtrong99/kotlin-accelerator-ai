package com.creative.aiquiz.feature.menu.screen

import androidx.compose.runtime.Stable
import com.creative.aiquiz.data.repo.history.GameHistoryEntry
import com.creative.aiquiz.ui.component.auth.EmailAuthMode
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Stable
sealed class MenuDialogState {

    @Stable
    data object None : MenuDialogState()

    @Stable
    data object Auth : MenuDialogState()

    @Stable
    data class EmailAuth(
        val mode: EmailAuthMode = EmailAuthMode.SIGN_IN,
        val errorMessage: String? = null,
        val successMessage: String? = null
    ) : MenuDialogState()

    @Stable
    data class SignOutConfirm(val isAuthEmailProvider: Boolean) : MenuDialogState()

    @Stable
    data class UpdatePassword(
        val errorMessage: String? = null,
        val successMessage: String? = null
    ) : MenuDialogState()

    @Stable
    data class GameHistory(
        val entries: ImmutableList<GameHistoryEntry> = persistentListOf()
    ) : MenuDialogState()

    @Stable
    data class CategoryPicker(
        val categories: ImmutableList<String> = persistentListOf()
    ) : MenuDialogState()

    @Stable
    data object Settings : MenuDialogState()

    @Stable
    data object Leaderboard : MenuDialogState()

    @Stable
    data class DailyChallenge(
        val isCompletedToday: Boolean = false,
        val todayScore: Long = 0L,
        val totalCompleted: Int = 0,
    ) : MenuDialogState()

    @Stable
    data class Achievements(
        val badges: ImmutableList<BadgeUiState> = persistentListOf()
    ) : MenuDialogState()
}
