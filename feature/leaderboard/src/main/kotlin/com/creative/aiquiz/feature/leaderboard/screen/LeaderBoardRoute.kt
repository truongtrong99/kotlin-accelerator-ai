package com.creative.aiquiz.feature.leaderboard.screen

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardNavigationEvent
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardUiEvent
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun LeaderBoardRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: LeaderboardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LeaderBoardScreen(
        modifier = modifier,
        uiState = uiState,
        onNavigateBack = viewModel::navigateBack,
        onRetry = viewModel::refreshLeaderboard
    )

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is LeaderboardNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is LeaderboardUiEvent.RefreshSuccess -> {
                    Toast.makeText(context, "Leaderboard updated", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
