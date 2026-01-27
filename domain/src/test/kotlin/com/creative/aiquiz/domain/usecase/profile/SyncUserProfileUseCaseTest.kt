package com.creative.aiquiz.domain.usecase.profile

import com.creative.aiquiz.data.service.sync.SyncManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SyncUserProfileUseCase].
 * Verifies profile sync delegation to SyncManager.
 */
class SyncUserProfileUseCaseTest {

    private lateinit var syncManager: SyncManager
    private lateinit var useCase: SyncUserProfileUseCase

    @Before
    fun setUp() {
        syncManager = mockk(relaxed = true)
        useCase = SyncUserProfileUseCase(syncManager)
    }

    @Test
    fun `invoke calls syncManager syncUserProfile`() = runTest {
        useCase(Unit)

        coVerify(exactly = 1) { syncManager.syncUserProfile() }
    }

    @Test
    fun `invoke propagates syncManager exception`() = runTest {
        val expectedException = RuntimeException("Sync failed")
        coEvery { syncManager.syncUserProfile() } throws expectedException

        try {
            useCase(Unit)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assert(e.message == "Sync failed")
        }
    }

    @Test
    fun `invoke completes successfully when sync succeeds`() = runTest {
        coEvery { syncManager.syncUserProfile() } returns Unit

        useCase(Unit)

        coVerify { syncManager.syncUserProfile() }
    }
}
