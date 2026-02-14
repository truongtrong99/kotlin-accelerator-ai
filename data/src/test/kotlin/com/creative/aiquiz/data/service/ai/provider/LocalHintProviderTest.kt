package com.creative.aiquiz.data.service.ai.provider

import com.creative.aiquiz.data.service.ai.AIHintConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalHintProviderTest {

    @Test
    fun `isAvailable always returns true`() = runTest {
        val sut = LocalHintProvider()
        assertTrue(sut.isAvailable())
    }

    @Test
    fun `generateHint returns success with fallback hint`() = runTest {
        val fallbackHint = "Consider the year of this event."
        val sut = LocalHintProvider()

        val result = sut.generateHint("Any prompt", AIHintConfig(fallbackHint = fallbackHint))

        assertTrue(result.isSuccess)
        assertEquals(fallbackHint, result.getOrNull()?.hint)
    }

    @Test
    fun `generateHint returns default when fallback blank`() = runTest {
        val sut = LocalHintProvider()

        val result = sut.generateHint("Any prompt", AIHintConfig(fallbackHint = ""))

        assertTrue(result.isSuccess)
        assertNotNull(result.getOrNull()?.hint)
        assertTrue(result.getOrNull()!!.hint.isNotBlank())
    }

    @Test
    fun `generateHint returns confidence in 50 to 70 range`() = runTest {
        val sut = LocalHintProvider()

        val result = sut.generateHint("Any prompt", AIHintConfig(fallbackHint = "hint"))

        val confidence = result.getOrNull()?.confidence ?: 0
        assertTrue("Confidence should be >= 50", confidence >= 50)
        assertTrue("Confidence should be <= 70", confidence <= 70)
    }

}
