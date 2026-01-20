package com.creative.aiquiz.biz.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import timber.log.Timber

/**
 * Handles Android 13+ (API 33) POST_NOTIFICATIONS runtime permission.
 *
 * Android 13 introduced [Manifest.permission.POST_NOTIFICATIONS] as a runtime permission.
 * This file provides:
 * - [RequestNotificationPermission]: Composable to request permission with callback
 * - [hasNotificationPermission]: Utility to check current permission status
 *
 * ## Pre-Android 13
 * On API < 33, notification permission is granted at install time.
 * Both functions handle this automatically.
 *
 * @see NotificationChannelManager
 * @see DailyNotificationScheduler
 *
 * @author dan
 * @since 1.0.0
 */

/**
 * Composable that requests POST_NOTIFICATIONS permission on Android 13+.
 *
 * Automatically triggers the system permission dialog on first composition.
 * On pre-Android 13 devices, immediately calls [onPermissionResult] with `true`.
 *
 * ## Usage
 * ```kotlin
 * var showPermissionRequest by remember { mutableStateOf(true) }
 *
 * if (showPermissionRequest) {
 *     RequestNotificationPermission { granted ->
 *         showPermissionRequest = false
 *         if (granted) scheduler.scheduleDaily()
 *     }
 * }
 * ```
 *
 * @param onPermissionResult Callback invoked with `true` if granted, `false` if denied
 */
@Composable
fun RequestNotificationPermission(
    onPermissionResult: (Boolean) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Timber.d("Notification permission result: $granted")
        onPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Pre-Android 13: permission auto-granted
            onPermissionResult(true)
        }
    }
}

/**
 * Checks if the app has notification permission.
 *
 * On Android 13+ (API 33), checks [Manifest.permission.POST_NOTIFICATIONS].
 * On earlier versions, returns `true` (permission granted at install).
 *
 * @param context Application or Activity context
 * @return `true` if notifications can be posted, `false` otherwise
 */
fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}
