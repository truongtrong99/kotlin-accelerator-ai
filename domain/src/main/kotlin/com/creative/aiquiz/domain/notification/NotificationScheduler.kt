package com.creative.aiquiz.domain.notification

interface NotificationScheduler {

    fun scheduleDaily(hour: Int = 20, minute: Int = 0)

    fun cancel()
}
