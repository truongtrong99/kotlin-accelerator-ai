package com.creative.aiquiz.data.local

import android.content.Context
import io.mockk.mockk
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [LocalDataStoreManagerImpl].
 * Verifies DataStore manager instantiation and interface compliance.
 *
 * Note: Full DataStore testing requires instrumented tests due to Android framework dependencies.
 * These tests verify the class can be instantiated and implements the correct interface.
 */
@RunWith(JUnit4::class)
class LocalDataStoreManagerImplTest {

    private lateinit var mockContext: Context
    private lateinit var sut: LocalDataStoreManagerImpl

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        sut = LocalDataStoreManagerImpl(mockContext)
    }

    // region Instantiation Tests

    @Test
    fun `LocalDataStoreManagerImpl when instantiated then implements LocalDataManager`() {
        val manager: LocalDataManager = sut
        assertNotNull(manager)
    }

    @Test
    fun `userProfile when accessed then returns Flow`() {
        assertNotNull(sut.userProfile)
    }

    @Test
    fun `userSetting when accessed then returns Flow`() {
        assertNotNull(sut.userSetting)
    }

    // endregion

    // Note: DataStore operations (saveUserProfile, addGameStats, etc.) require
    // instrumented tests with actual Context. Unit testing DataStore without
    // instrumentation is complex due to Android framework dependencies.
}
