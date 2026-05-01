package com.creative.kta.domain.notification

interface NotificationPermissionChecker {

    fun hasPermission(): Boolean
}
