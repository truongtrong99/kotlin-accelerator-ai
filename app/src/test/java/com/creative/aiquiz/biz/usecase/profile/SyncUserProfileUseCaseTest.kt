package com.creative.aiquiz.biz.usecase.profile

import com.creative.aiquiz.biz.service.sync.SyncManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SyncUserProfileUseCase].
 *
 * Tests cover:
 * - Happy path: successful sync delegation
 * - Error propagation from SyncManager
 */
class SyncUserProfileUseCaseTest {

    private lateinit var mockSyncManager: SyncManager
    private lateinit var useCase: SyncUserProfileUseCase

    @Before
    fun setUp() {
        mockSyncManager = mockk(relaxed = true)
        useCase = SyncUserProfileUseCase(mockSyncManager)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `invoke should delegate to syncManager syncUserProfile`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } returns Unit

        // Act
        useCase(Unit)

        // Assert
        coVerify(exactly = 1) { mockSyncManager.syncUserProfile() }
    }

    @Test
    fun `invoke should complete successfully when syncManager succeeds`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } returns Unit

        // Act - should not throw
        useCase(Unit)

        // Assert
        coVerify { mockSyncManager.syncUserProfile() }
    }

    // ========== Error Handling Tests ==========

    @Test
    fun `invoke should propagate exception when syncManager throws`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } throws RuntimeException("Sync failed")

        // Act & Assert
        val thrown = assertThrows(RuntimeException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(Unit)
            }
        }
        assert(thrown.message == "Sync failed")
    }

    @Test
    fun `invoke should propagate network exception from syncManager`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } throws java.io.IOException("Network unavailable")

        // Act & Assert
        val thrown = assertThrows(java.io.IOException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(Unit)
            }
        }
        assert(thrown.message == "Network unavailable")
    }

    @Test
    fun `invoke should propagate IllegalStateException when not authenticated`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } throws IllegalStateException("User not authenticated")

        // Act & Assert
        val thrown = assertThrows(IllegalStateException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(Unit)
            }
        }
        assert(thrown.message == "User not authenticated")
    }

    // ========== Multiple Invocation Tests ==========

    @Test
    fun `invoke should allow multiple sequential calls`() = runTest {
        // Arrange
        coEvery { mockSyncManager.syncUserProfile() } returns Unit

        // Act
        useCase(Unit)
        useCase(Unit)
        useCase(Unit)

        // Assert
        coVerify(exactly = 3) { mockSyncManager.syncUserProfile() }
    }
}
