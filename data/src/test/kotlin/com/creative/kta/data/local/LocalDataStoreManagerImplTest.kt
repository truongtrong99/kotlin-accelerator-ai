package com.creative.kta.data.local

import android.content.Context
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.local.LocalDataManager
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class LocalDataStoreManagerImplTest {

    private lateinit var mockContext: Context
    private lateinit var testDispatchers: QzDispatchers
    private lateinit var sut: LocalDataStoreManagerImpl

    @Before
    fun setup() {
        val testScheduler = TestCoroutineScheduler()
        mockContext = mockk(relaxed = true)
        testDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
            override val main: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
            override val mainImmediate: CoroutineDispatcher = StandardTestDispatcher(testScheduler)
        }
        sut = LocalDataStoreManagerImpl(mockContext, testDispatchers)
    }

    // region Instantiation Tests

    @Test
    fun `LocalDataStoreManagerImpl when instantiated then implements LocalDataManager`() {
        val manager: LocalDataManager = sut
        assertNotNull(manager)
    }

    @Test
    fun `constructor when given context and dispatchers then creates instance`() {
        val instance = LocalDataStoreManagerImpl(mockContext, testDispatchers)
        assertNotNull(instance)
    }

    // endregion

    // region Flow Property Access Tests

    @Test
    fun `userProfile when accessed then returns non-null Flow`() {
        assertNotNull(sut.userProfile)
    }

    @Test
    fun `userSetting when accessed then returns non-null Flow`() {
        assertNotNull(sut.userSetting)
    }

    // endregion

    // region Interface Contract Tests

    @Test
    fun `LocalDataManager interface declares all expected methods`() {
        val methods = LocalDataManager::class.java.declaredMethods.map { it.name }
        assertTrue("addGameStats should exist", methods.any { it.contains("addGameStats") })
        assertTrue("saveUserProfile should exist", methods.any { it.contains("saveUserProfile") })
        assertTrue("clearUserProfile should exist", methods.any { it.contains("clearUserProfile") })
        assertTrue("saveUserSetting should exist", methods.any { it.contains("saveUserSetting") })
    }

    @Test
    fun `TAG companion constant has expected value`() {
        assertEquals("LocalDataStoreManagerImpl", LocalDataStoreManagerImpl.TAG)
    }

    // endregion

    // Note: DataStore suspend operations (addGameStats, saveUserProfile, clearUserProfile,
    // saveUserSetting) require a real Android Context for the preferencesDataStore delegate.
    // The delegate creates a singleton DataStore using Context.applicationContext.filesDir,
    // which cannot be properly mocked on JVM. These operations should be tested via:
    // 1. Instrumented tests (androidTest) with real Context
    // 2. Integration tests through consumers of LocalDataManager interface (mocked with MockK)
    //
    // The level-up calculation logic in addGameStats is covered by LevelConfigTest.
}
