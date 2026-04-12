package com.creative.aiquiz.feature.settings.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.feature.settings.dialog.NotificationTimePickerDialog
import com.creative.aiquiz.feature.settings.viewmodel.ISettingViewModel
import com.creative.aiquiz.feature.settings.viewmodel.SettingUiEvent
import com.creative.aiquiz.feature.settings.viewmodel.SettingViewModel
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@Composable
fun SettingsPopup(
    hazeState: HazeState,
    onDismiss: () -> Unit,
) {
    val viewModel: ISettingViewModel = koinViewModel<SettingViewModel>()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.settingUiState.collectAsStateWithLifecycle()
    val timePickerState by viewModel.timePickerDialogState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Timber.d("Notification permission result: $granted")
        viewModel.onNotificationPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is SettingUiEvent.NavigateBack -> onDismiss()
                is SettingUiEvent.ShowSnackBar -> snackbarHostState.showSnackbar(event.message)
                is SettingUiEvent.RequestNotificationPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.onNotificationPermissionResult(true)
                    }
                }
            }
        }
    }

    val onTimePickerClick = remember {
        { item: SettingItem.SettingItemTimePickerUiState ->
            viewModel.showTimePicker(item.hour, item.minute)
        }
    }
    val onActionClick = remember {
        { item: SettingItem.SettingItemActionUiState ->
            when (item.settingType) {
                SettingType.RESTORE_PURCHASES -> viewModel.restorePurchases()
                else -> {}
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = QzdsPrimitiveSpacing.Md)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { /* consume clicks on card */ }
        ) {
            SettingsCard(
                uiState = uiState,
                onSettingToggle = viewModel::toggleSetting,
                onTimePickerClick = onTimePickerClick,
                onActionClick = onActionClick,
                onSaveSettings = viewModel::saveSettings
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeContentPadding()
        )
    }

    NotificationTimePickerDialog(
        visible = timePickerState.visible,
        currentHour = timePickerState.hour,
        currentMinute = timePickerState.minute,
        hazeState = hazeState,
        onConfirm = viewModel::onNotificationTimeSelected,
        onDismiss = viewModel::dismissTimePicker
    )
}
