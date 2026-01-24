package com.creative.aiquiz.domain.notification

interface NotificationScheduler {

    fun scheduleDaily()

    fun cancel()
}
