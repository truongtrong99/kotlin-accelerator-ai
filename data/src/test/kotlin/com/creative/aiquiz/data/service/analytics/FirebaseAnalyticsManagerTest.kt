package com.creative.aiquiz.data.service.analytics

import com.google.firebase.analytics.FirebaseAnalytics
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class FirebaseAnalyticsManagerTest {

    private val firebaseAnalytics: FirebaseAnalytics = mockk(relaxed = true)
    private val sut = FirebaseAnalyticsManager(firebaseAnalytics)

    // Note: logEvent and logScreenView use Firebase Kotlin extension that creates Bundle,
    // which requires Android framework. These are tested via integration/instrumented tests.

    @Test
    fun `setUserId delegates to FirebaseAnalytics`() {
        sut.setUserId("user_123")
        verify { firebaseAnalytics.setUserId("user_123") }
    }

    @Test
    fun `setUserId with null delegates to FirebaseAnalytics`() {
        sut.setUserId(null)
        verify { firebaseAnalytics.setUserId(null) }
    }

    @Test
    fun `setUserProperty delegates to FirebaseAnalytics`() {
        sut.setUserProperty("level", "5")
        verify { firebaseAnalytics.setUserProperty("level", "5") }
    }

    @Test
    fun `setUserProperty with null value delegates to FirebaseAnalytics`() {
        sut.setUserProperty("level", null)
        verify { firebaseAnalytics.setUserProperty("level", null) }
    }
}
