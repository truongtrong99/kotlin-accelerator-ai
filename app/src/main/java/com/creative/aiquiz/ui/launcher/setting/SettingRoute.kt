package com.creative.aiquiz.ui.launcher.setting

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.ui.viewmodel.SettingNavigationEvent
import com.creative.aiquiz.ui.viewmodel.SettingViewModel
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber


/**
 * Created by dan on 4/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Setting Route - Isolated composable for settings screen with navigation logic
 *
 * Responsibilities:
 * - Creates and manages SettingViewModel
 * - Displays SettingScreen UI
 * - Handles navigation gameEvents (back navigation)
 * - Manages snackbar messages for settings save notifications
 *
 * @param onNavigateBack Callback for navigating back
 * @param modifier Modifier for the screen
 */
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
    SettingScreen(
        modifier = modifier,
        uiState = uiState,
        onSettingToggle = { item ->
            viewModel.toggleSetting(item)
        },
        onSaveSettings = {
            viewModel.saveSettings()
        }
    )

    // Handle navigation gameEvents - Use collectLatest for efficient event collection
    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is SettingNavigationEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    // Optional: Handle snackbar messages if needed
     LaunchedEffect(Unit) {
         viewModel.snackBarMessage.collectLatest { message ->
             // Show snackbar with message
             snackbarHostState.showSnackbar(message)
         }
     }
}

