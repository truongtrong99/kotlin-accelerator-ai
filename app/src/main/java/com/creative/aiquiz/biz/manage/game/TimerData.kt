package com.creative.aiquiz.biz.manage.game

/**
 * Timer state data.
 *
 * Created by dan on 11/10/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
data class TimerData(
    val timeRemaining: Long, // in milliseconds
    val totalTime: Long // in milliseconds
) {
    companion object {
        /** Empty timer state - use instead of null */
        fun empty() = TimerData(timeRemaining = 0L, totalTime = 0L)
    }

    /** Check if timer is initialized with valid time */
    fun isInitialized() = totalTime > 0L
}
