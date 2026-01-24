package com.creative.aiquiz.domain.notification

interface NotificationPermissionChecker {

    fun hasPermission(): Boolean
}
