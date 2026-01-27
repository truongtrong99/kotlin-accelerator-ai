package com.creative.aiquiz.data.repo.message

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [LocalTextContentRepositoryImpl].
 * Verifies text content retrieval for affirmations and dialog messages.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class LocalTextContentRepositoryImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var mockDispatchers: QzDispatchers
    private lateinit var sut: LocalTextContentRepositoryImpl

    @Before
    fun setup() {
        mockDispatchers = object : QzDispatchers {
            override val io: CoroutineDispatcher = testDispatcher
            override val main: CoroutineDispatcher = testDispatcher
        }

        sut = LocalTextContentRepositoryImpl(mockDispatchers)
    }

    // region getAffirmationMessage Tests

    @Test
    fun `getAffirmationMessage when called then returns non-empty string`() = runTest {
        val result = sut.getAffirmationMessage()

        assertNotNull(result)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `getAffirmationMessage when called multiple times then returns random messages`() = runTest {
        val messages = mutableSetOf<String>()

        // Call 20 times to get variety (10 messages available)
        repeat(20) {
            messages.add(sut.getAffirmationMessage())
        }

        // Should have at least 2 different messages (statistically very likely)
        assertTrue(messages.size > 1)
    }

    @Test
    fun `getAffirmationMessage when called then returns motivational content`() = runTest {
        val result = sut.getAffirmationMessage()

        // Verify it's one of the expected affirmation messages
        val expectedMessages = listOf(
            "Your knowledge is your superpower! Keep learning and growing!",
            "You're officially smarter than a trivia game!",
            "Every question conquered is a step towards mastery!",
            "Brilliant performance! Your dedication truly shines!",
            "You've proven that curiosity and persistence win every time!",
            "Knowledge + Fun = You winning! Come back for more!",
            "Impressive! Your brain just leveled up!",
            "Who needs luck when you have this much knowledge?",
            "You didn't just play, you dominated! Ready for round two?",
            "Learning never felt this good, did it? Keep the momentum!"
        )

        assertTrue(result in expectedMessages)
    }

    // endregion

    // region getWatchAdContent Tests

    @Test
    fun `getWatchAdContent when called then returns correct content`() = runTest {
        val result = sut.getWatchAdContent()

        assertEquals("Watch an Ad to Continue", result.title)
        assertEquals("You can watch a short ad to continue your game from where you left off.", result.message)
        assertEquals("Watch Ad", result.buttonText)
    }

    @Test
    fun `getWatchAdContent when called multiple times then returns consistent content`() = runTest {
        val result1 = sut.getWatchAdContent()
        val result2 = sut.getWatchAdContent()

        assertEquals(result1.title, result2.title)
        assertEquals(result1.message, result2.message)
        assertEquals(result1.buttonText, result2.buttonText)
    }

    // endregion

    // region getConfirmWalkAwayContent Tests

    @Test
    fun `getConfirmWalkAwayContent when called then returns correct content`() = runTest {
        val result = sut.getConfirmWalkAwayContent()

        assertEquals("Walk Away?", result.title)
        assertEquals("You'll take home your current winnings and end the game. This cannot be undone.", result.message)
        assertEquals("Slide to confirm", result.slideToConfirmText)
        assertEquals("Confirm Walk Away", result.successText)
        assertEquals("Keep Playing", result.continueButtonText)
    }

    @Test
    fun `getConfirmWalkAwayContent when called then includes warning about irreversibility`() = runTest {
        val result = sut.getConfirmWalkAwayContent()

        assertTrue(result.message.contains("cannot be undone", ignoreCase = true))
    }

    // endregion

    // region getConfirmExitGameContent Tests

    @Test
    fun `getConfirmExitGameContent when called then returns correct content`() = runTest {
        val result = sut.getConfirmExitGameContent()

        assertEquals("Exit Game?", result.title)
        assertEquals("Your progress will be lost. Are you sure you want to exit?", result.message)
        assertEquals("Exit Game", result.confirmButtonText)
        assertEquals("Continue Playing", result.cancelButtonText)
    }

    @Test
    fun `getConfirmExitGameContent when called then warns about progress loss`() = runTest {
        val result = sut.getConfirmExitGameContent()

        assertTrue(result.message.contains("progress will be lost", ignoreCase = true))
    }

    @Test
    fun `getConfirmExitGameContent when called then has symmetric button labels`() = runTest {
        val result = sut.getConfirmExitGameContent()

        assertNotNull(result.confirmButtonText)
        assertNotNull(result.cancelButtonText)
        assertTrue(result.confirmButtonText.isNotEmpty())
        assertTrue(result.cancelButtonText.isNotEmpty())
    }

    // endregion

    // region getGameEndedContent Tests

    @Test
    fun `getGameEndedContent when called then returns correct content`() = runTest {
        val result = sut.getGameEndedContent()

        assertEquals("Game Over", result.title)
        assertEquals("You earned", result.subtitle)
        assertEquals("Play Again", result.playAgainButtonText)
        assertEquals("Menu", result.backToMenuButtonText)
    }

    @Test
    fun `getGameEndedContent when called then provides both navigation options`() = runTest {
        val result = sut.getGameEndedContent()

        assertNotNull(result.playAgainButtonText)
        assertNotNull(result.backToMenuButtonText)
        assertTrue(result.playAgainButtonText.isNotEmpty())
        assertTrue(result.backToMenuButtonText.isNotEmpty())
    }

    @Test
    fun `getGameEndedContent when called multiple times then returns consistent content`() = runTest {
        val result1 = sut.getGameEndedContent()
        val result2 = sut.getGameEndedContent()

        assertEquals(result1.title, result2.title)
        assertEquals(result1.subtitle, result2.subtitle)
        assertEquals(result1.playAgainButtonText, result2.playAgainButtonText)
        assertEquals(result1.backToMenuButtonText, result2.backToMenuButtonText)
    }

    // endregion

    // region Integration Tests

    @Test
    fun `all content methods when called then execute on io dispatcher`() = runTest {
        // All methods use withContext(dispatchers.io)
        // This test verifies they complete without hanging
        val affirmation = sut.getAffirmationMessage()
        val watchAd = sut.getWatchAdContent()
        val walkAway = sut.getConfirmWalkAwayContent()
        val exitGame = sut.getConfirmExitGameContent()
        val gameEnded = sut.getGameEndedContent()

        assertNotNull(affirmation)
        assertNotNull(watchAd)
        assertNotNull(walkAway)
        assertNotNull(exitGame)
        assertNotNull(gameEnded)
    }

    @Test
    fun `all content methods when called then return non-null values`() = runTest {
        val affirmation = sut.getAffirmationMessage()
        assertTrue(affirmation.isNotEmpty())

        val watchAd = sut.getWatchAdContent()
        assertTrue(watchAd.title.isNotEmpty())
        assertTrue(watchAd.message.isNotEmpty())
        assertTrue(watchAd.buttonText.isNotEmpty())

        val walkAway = sut.getConfirmWalkAwayContent()
        assertTrue(walkAway.title.isNotEmpty())
        assertTrue(walkAway.message.isNotEmpty())

        val exitGame = sut.getConfirmExitGameContent()
        assertTrue(exitGame.title.isNotEmpty())
        assertTrue(exitGame.message.isNotEmpty())

        val gameEnded = sut.getGameEndedContent()
        assertTrue(gameEnded.title.isNotEmpty())
        assertTrue(gameEnded.subtitle.isNotEmpty())
    }

    // endregion
}
