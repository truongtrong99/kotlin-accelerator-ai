package com.creative.aiquiz.sync

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.creative.aiquiz.data.service.sync.SyncManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import java.util.UUID

@RunWith(JUnit4::class)
class ChargingSyncWorkerTest {

    private lateinit var mockSyncManager: SyncManager
    private lateinit var mockContext: Context
    private lateinit var mockParams: WorkerParameters
    private lateinit var sut: ChargingSyncWorker

    @Before
    fun setup() {
        mockSyncManager = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)
        mockParams = mockk(relaxed = true)

        every { mockParams.id } returns UUID.randomUUID()

        sut = ChargingSyncWorker(
            syncManager = mockSyncManager,
            context = mockContext,
            params = mockParams,
        )
    }

    @Test
    fun `doWork when sync succeeds then returns success`() = runTest {
        coEvery { mockSyncManager.syncUserProfile() } returns Unit

        val result = sut.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        coVerify(exactly = 1) { mockSyncManager.syncUserProfile() }
    }

    @Test
    fun `doWork when sync throws exception then returns retry`() = runTest {
        coEvery { mockSyncManager.syncUserProfile() } throws RuntimeException("Network error")

        val result = sut.doWork()

        assertEquals(ListenableWorker.Result.retry(), result)
        coVerify(exactly = 1) { mockSyncManager.syncUserProfile() }
    }
}
