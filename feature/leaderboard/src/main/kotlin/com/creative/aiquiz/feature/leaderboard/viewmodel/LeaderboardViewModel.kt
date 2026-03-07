package com.creative.aiquiz.feature.leaderboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardEntry
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardRepository
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.feature.leaderboard.screen.LeaderBoardListUiState
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class LeaderboardViewModel(
    private val leaderboardRepository: LeaderboardRepository,
    private val authService: AuthService
) : ViewModel() {

    private val _uiState = MutableStateFlow<LeaderboardUiState>(
        LeaderboardUiState.Success(
            leaderboard = LeaderBoardListUiState(
                myProfile = null,
                topProfiles = List(SKELETON_COUNT) { null }.toImmutableList()
            ),
            isRefreshing = true
        )
    )
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<LeaderboardNavigationEvent>()
    val navigationEvents: SharedFlow<LeaderboardNavigationEvent> = _navigationEvents.asSharedFlow()

    private val _uiEvents = MutableSharedFlow<LeaderboardUiEvent>()
    val uiEvents: SharedFlow<LeaderboardUiEvent> = _uiEvents.asSharedFlow()

    private var loadJob: Job? = null
    private var isUserTriggered = false

    init {
        loadLeaderboard()
    }

    fun refreshLeaderboard() {
        isUserTriggered = true
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val cached = leaderboardRepository.getCachedLeaderboard()
            if (!cached.isNullOrEmpty()) {
                val currentUserId = getCurrentUserId()
                val cachedState = buildLeaderboardState(cached, currentUserId)
                _uiState.value = LeaderboardUiState.Success(
                    leaderboard = cachedState,
                    isRefreshing = true,
                    errorMessage = null
                )
            } else {
                _uiState.value = LeaderboardUiState.Success(
                    leaderboard = LeaderBoardListUiState(
                        myProfile = null,
                        topProfiles = List(SKELETON_COUNT) { null }.toImmutableList()
                    ),
                    isRefreshing = true
                )
            }

            leaderboardRepository.fetchLeaderboard()
                .onSuccess { entries ->
                    if (entries.isEmpty()) {
                        _uiState.value = LeaderboardUiState.Empty
                        return@launch
                    }
                    val currentUserId = getCurrentUserId()
                    val freshState = buildLeaderboardState(entries, currentUserId)
                    _uiState.value = LeaderboardUiState.Success(
                        leaderboard = freshState,
                        isRefreshing = false
                    )
                    if (isUserTriggered) {
                        isUserTriggered = false
                        _uiEvents.emit(LeaderboardUiEvent.RefreshSuccess)
                    }
                }
                .onFailure { error ->
                    isUserTriggered = false
                    val currentState = _uiState.value
                    val errorMsg = error.message ?: "Failed to load leaderboard"
                    if (currentState is LeaderboardUiState.Success &&
                        currentState.leaderboard.topProfiles.any { it != null }
                    ) {
                        _uiState.value = currentState.copy(
                            isRefreshing = false,
                            errorMessage = errorMsg
                        )
                    } else if (!cached.isNullOrEmpty()) {
                        _uiState.value = (currentState as? LeaderboardUiState.Success)
                            ?.copy(isRefreshing = false)
                            ?: currentState
                    } else {
                        _uiState.value = LeaderboardUiState.Error(message = errorMsg)
                    }
                }
        }
    }

    fun navigateBack() {
        viewModelScope.launch {
            _navigationEvents.emit(LeaderboardNavigationEvent.NavigateBack)
        }
    }

    private suspend fun getCurrentUserId(): String? {
        return when (val state = authService.authState.first()) {
            is AuthState.Authenticated -> state.user.uid
            is AuthState.Guest -> null
        }
    }

    private suspend fun buildLeaderboardState(
        entries: List<LeaderboardEntry>,
        currentUserId: String?
    ): LeaderBoardListUiState {
        val userRank = currentUserId?.let {
            leaderboardRepository.getUserRank(it).getOrNull()
        }
        val topProfiles = entries.mapIndexed { _, entry ->
            entry.toUserProfileUiState()
        }.toImmutableList()
        val myProfile = userRank?.toUserProfileUiState(isCurrentUser = true)
            ?: UserProfileUiState(
                name = "You",
                level = "Lv.1",
                tier = UserProfileTier.MY_PROFILE.displayName,
                totalMoney = formatMoney(0)
            )
        return LeaderBoardListUiState(myProfile = myProfile, topProfiles = topProfiles)
    }

    private fun LeaderboardEntry.toUserProfileUiState(
        isCurrentUser: Boolean = false
    ): UserProfileUiState {
        val tier = if (isCurrentUser) {
            UserProfileTier.MY_PROFILE
        } else {
            when (rank) {
                1L -> UserProfileTier.GOLD
                2L -> UserProfileTier.SILVER
                3L -> UserProfileTier.BRONZE
                else -> UserProfileTier.NORMAL
            }
        }
        return UserProfileUiState(
            name = name,
            level = "Lv.$level",
            avatarUrl = avatarUrl,
            tier = tier.displayName,
            totalMoney = formatMoney(totalMoneyWon)
        )
    }

    private fun formatMoney(amount: Long): String {
        return "$${NumberFormat.getNumberInstance(Locale.US).format(amount)}"
    }
}

sealed class LeaderboardUiState {
    data object Empty : LeaderboardUiState()
    data class Success(
        val leaderboard: LeaderBoardListUiState,
        val isRefreshing: Boolean = false,
        val errorMessage: String? = null
    ) : LeaderboardUiState()
    data class Error(val message: String) : LeaderboardUiState()
}

private const val SKELETON_COUNT = 6

sealed class LeaderboardUiEvent {
    data object RefreshSuccess : LeaderboardUiEvent()
}

sealed class LeaderboardNavigationEvent {
    data object NavigateBack : LeaderboardNavigationEvent()
}
