package com.creative.aiquiz.ui.launcher.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

/**
 * Created by dan on 11/10/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
internal fun SplashRoute(
    onNavigateToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: ISplashViewModel = koinViewModel<SplashViewModel>()
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest { event ->
            when (event) {
                is SplashNavigationEvent.NavigateToMenu -> onNavigateToMenu()
            }
        }
    }
    SplashScreen(modifier, viewModel.loadingProgress.collectAsStateWithLifecycle().value)
}

