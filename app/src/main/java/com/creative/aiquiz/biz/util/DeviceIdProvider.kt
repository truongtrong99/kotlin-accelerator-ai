package com.creative.aiquiz.biz.util

import android.content.Context
import android.provider.Settings

/**
 * Get unique device ID for sync tracking.
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
object DeviceIdProvider {
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown_device"
    }
}
