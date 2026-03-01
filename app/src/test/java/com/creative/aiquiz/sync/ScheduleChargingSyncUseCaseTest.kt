package com.creative.aiquiz.sync

import androidx.work.OneTimeWorkRequest
import androidx.work.Operation
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class ScheduleChargingSyncUseCaseTest {

    private lateinit var mockWorkManager: WorkManager
    private lateinit var mockOperation: Operation

    @Before
    fun setup() {
        mockWorkManager = mockk(relaxed = true)
        mockOperation = mockk(relaxed = true)
    }

    @Test
    fun `invoke in debug mode enqueues one-time work request`() {
        val sut = ScheduleChargingSyncUseCase(
            workManager = mockWorkManager,
            isDebug = true,
        )

        sut()

        verify(exactly = 1) { mockWorkManager.enqueue(any<OneTimeWorkRequest>()) }
        verify(exactly = 0) {
            mockWorkManager.enqueueUniquePeriodicWork(any(), any(), any())
        }
    }

    @Test
    fun `invoke in release mode enqueues periodic work request`() {
        val sut = ScheduleChargingSyncUseCase(
            workManager = mockWorkManager,
            isDebug = false,
        )
        val nameSlot = slot<String>()

        every {
            mockWorkManager.enqueueUniquePeriodicWork(
                capture(nameSlot), any(), any<PeriodicWorkRequest>()
            )
        } returns mockOperation

        sut()

        verify(exactly = 0) { mockWorkManager.enqueue(any<OneTimeWorkRequest>()) }
        verify(exactly = 1) {
            mockWorkManager.enqueueUniquePeriodicWork(any(), any(), any<PeriodicWorkRequest>())
        }
        assertEquals("charging_sync_user_profile", nameSlot.captured)
    }

    @Test
    fun `invoke in debug mode handles WorkManager exception gracefully`() {
        every { mockWorkManager.enqueue(any<OneTimeWorkRequest>()) } throws
            IllegalStateException("WorkManager not initialized")

        val sut = ScheduleChargingSyncUseCase(
            workManager = mockWorkManager,
            isDebug = true,
        )

        // Should not throw
        sut()

        verify(exactly = 1) { mockWorkManager.enqueue(any<OneTimeWorkRequest>()) }
    }

    @Test
    fun `invoke in release mode handles WorkManager exception gracefully`() {
        every {
            mockWorkManager.enqueueUniquePeriodicWork(any(), any(), any<PeriodicWorkRequest>())
        } throws IllegalStateException("WorkManager not initialized")

        val sut = ScheduleChargingSyncUseCase(
            workManager = mockWorkManager,
            isDebug = false,
        )

        // Should not throw
        sut()

        verify(exactly = 1) {
            mockWorkManager.enqueueUniquePeriodicWork(any(), any(), any<PeriodicWorkRequest>())
        }
    }
}
