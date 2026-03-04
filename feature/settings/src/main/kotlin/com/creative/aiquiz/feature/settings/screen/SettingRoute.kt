package com.creative.aiquiz.feature.settings.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.settings.viewmodel.SettingNavigationEvent
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@Composable
fun SettingRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: SettingViewModel = koinViewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    // Collect UI state with lifecycle awareness
    val uiState by viewModel.settingUiState.collectAsStateWithLifecycle()

    // Permission launcher for notification permission (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Timber.d("Notification permission result: $granted")
        viewModel.onNotificationPermissionResult(granted)
    }

    // Handle permission request events from ViewModel
    LaunchedEffect(Unit) {
        viewModel.requestPermissionEvent.collectLatest {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Pre-Android 13: permission auto-granted
                viewModel.onNotificationPermissionResult(true)
            }
        }
    }

    // Display settings screen
    Box(modifier) {
        SettingScreen(
            modifier = Modifier.fillMaxSize(),
            uiState = uiState,
            onSettingToggle = { item ->
                viewModel.toggleSetting(item)
            },
            onSaveSettings = {
                viewModel.saveSettings()
            }
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeContentPadding()
        )
    }

    // Handle navigation gameEvents - Use collectLatest for efficient event collection
    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is SettingNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackBarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
}
