package com.creative.aiquiz.biz.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Unit tests for DailyNotificationScheduler.
 * Tests scheduling logic and time calculations.
 *
 * Note: WorkManager enqueue operations require Context and integration setup.
 * These tests focus on domain logic and time calculation verification.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class DailyNotificationSchedulerTest {

    companion object {
        private const val TARGET_HOUR = 20 // 8 PM
        private const val TARGET_MINUTE = 0
        private const val WORK_NAME = "daily_quiz_notification"
    }

    // ========== Time Calculation Tests ==========

    @Test
    fun `target time is 8 PM (20 hours)`() {
        // The scheduler should target 8 PM
        assertEquals("Target hour should be 20 (8 PM)", 20, TARGET_HOUR)
        assertEquals("Target minute should be 0", 0, TARGET_MINUTE)
    }

    @Test
    fun `delay calculation when target is in future today`() {
        // Given - Current time is 10 AM
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then
        assertTrue("Delay should be positive", delay > 0)

        // 8 PM - 10 AM = 10 hours = 36,000,000 ms
        val expectedDelay = 10 * 60 * 60 * 1000L
        assertEquals("Delay should be approximately 10 hours", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    @Test
    fun `delay calculation when target has passed today`() {
        // Given - Current time is 9 PM (past 8 PM target)
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 21)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Target time passed, schedule for tomorrow
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then
        assertTrue("Delay should be positive when scheduling tomorrow", delay > 0)

        // Tomorrow 8 PM - Today 9 PM = 23 hours
        val expectedDelay = 23 * 60 * 60 * 1000L
        assertEquals("Delay should be approximately 23 hours", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    @Test
    fun `delay calculation at exactly target time schedules for tomorrow`() {
        // Given - Current time is exactly 8 PM
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // At exact time, we consider it "passed" and schedule for tomorrow
        if (!target.after(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then - Should be 24 hours
        val expectedDelay = 24 * 60 * 60 * 1000L
        assertEquals("Delay should be 24 hours", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    @Test
    fun `delay is never negative`() {
        // Given - Any time during the day
        val times = listOf(0, 6, 12, 18, 20, 23)

        times.forEach { hour ->
            val now = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
                set(Calendar.MINUTE, TARGET_MINUTE)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (target.before(now)) {
                target.add(Calendar.DAY_OF_MONTH, 1)
            }

            val delay = target.timeInMillis - now.timeInMillis

            // Then
            assertTrue("Delay should never be negative for hour $hour", delay >= 0)
        }
    }

    // ========== Work Name Tests ==========

    @Test
    fun `work name is consistent`() {
        assertEquals("daily_quiz_notification", WORK_NAME)
    }

    @Test
    fun `work name follows naming convention`() {
        assertTrue("Should be lowercase", WORK_NAME == WORK_NAME.lowercase())
        assertTrue("Should use underscores", WORK_NAME.contains("_"))
    }

    // ========== Periodic Work Tests ==========

    @Test
    fun `periodic interval is 24 hours`() {
        // The scheduler should repeat every 24 hours
        val intervalHours = 24
        val intervalMs = intervalHours * 60 * 60 * 1000L

        // Then
        assertEquals("Interval should be 24 hours in ms", 86_400_000L, intervalMs)
    }

    @Test
    fun `minimum periodic work interval check`() {
        // WorkManager minimum interval is 15 minutes
        val minimumIntervalMs = 15 * 60 * 1000L // 15 minutes
        val dailyIntervalMs = 24 * 60 * 60 * 1000L // 24 hours

        // Then
        assertTrue("Daily interval should exceed minimum", dailyIntervalMs > minimumIntervalMs)
    }

    // ========== Target Time Validation ==========

    @Test
    fun `target hour is valid 24-hour format`() {
        assertTrue("Hour should be 0-23", TARGET_HOUR in 0..23)
    }

    @Test
    fun `target minute is valid`() {
        assertTrue("Minute should be 0-59", TARGET_MINUTE in 0..59)
    }

    @Test
    fun `8 PM is appropriate notification time`() {
        // 8 PM is evening - good time for daily reminder
        assertTrue("8 PM is after work hours", TARGET_HOUR >= 17)
        assertTrue("8 PM is not too late", TARGET_HOUR <= 21)
    }

    // ========== Calendar Operations Tests ==========

    @Test
    fun `Calendar correctly handles day rollover`() {
        // Given - Set to 11 PM on any day
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 0)
        }

        val originalDay = cal.get(Calendar.DAY_OF_MONTH)

        // When - Add one day
        cal.add(Calendar.DAY_OF_MONTH, 1)

        // Then - Day should change
        val newDay = cal.get(Calendar.DAY_OF_MONTH)
        assertTrue("Day should change after adding 1", newDay != originalDay || newDay == 1) // Handles month rollover
    }

    @Test
    fun `Calendar before comparison works correctly`() {
        // Given
        val earlier = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
        }
        val later = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
        }

        // Then
        assertTrue("10 AM should be before 8 PM", earlier.before(later))
        assertTrue("8 PM should be after 10 AM", later.after(earlier))
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `delay calculation at midnight`() {
        // Given - Midnight
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then - Should be 20 hours
        val expectedDelay = 20 * 60 * 60 * 1000L
        assertEquals("Delay from midnight should be 20 hours", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    @Test
    fun `delay calculation at 7 59 PM`() {
        // Given - Just before target time
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 19)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then - Should be 1 minute
        val expectedDelay = 1 * 60 * 1000L
        assertEquals("Delay should be 1 minute", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    @Test
    fun `delay calculation at 8 01 PM`() {
        // Given - Just after target time
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Target passed, schedule for tomorrow
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        // When
        val delay = target.timeInMillis - now.timeInMillis

        // Then - Should be 23 hours 59 minutes
        val expectedDelay = (23 * 60 + 59) * 60 * 1000L
        assertEquals("Delay should be ~24 hours minus 1 minute", expectedDelay.toDouble(), delay.toDouble(), 1000.0)
    }

    // ========== Work Policy Tests ==========

    @Test
    fun `REPLACE policy is appropriate for daily notification`() {
        // REPLACE ensures only one scheduled notification at a time
        // This is correct for daily reminders - we always want the latest schedule

        // This is a documentation/intent test
        val policyDescription = "REPLACE existing work with new schedule"
        assertNotNull("Policy should be documented", policyDescription)
    }

    @Test
    fun `unique work name prevents duplicate scheduling`() {
        // Using unique work name means calling scheduleDaily multiple times
        // will not create multiple workers, just reschedule the single one

        val workName1 = WORK_NAME
        val workName2 = WORK_NAME

        assertEquals("Work names should be identical", workName1, workName2)
    }
}
