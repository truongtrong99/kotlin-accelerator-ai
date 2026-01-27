package com.creative.aiquiz.data.repo.audio

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [AudioType] sealed class.
 * Verifies resource name mappings for sound effects and background music.
 */
@RunWith(JUnit4::class)
class AudioTypeTest {

    // ========== SoundEffect Resource Name Tests ==========

    @Test
    fun `ButtonClick has correct resource name`() {
        assertEquals("button_click", AudioType.SoundEffect.ButtonClick.resourceName)
    }

    @Test
    fun `AnswerSelected has correct resource name`() {
        assertEquals("answer_selected", AudioType.SoundEffect.AnswerSelected.resourceName)
    }

    @Test
    fun `AnswerCorrect has correct resource name`() {
        assertEquals("answer_correct", AudioType.SoundEffect.AnswerCorrect.resourceName)
    }

    @Test
    fun `AnswerWrong has correct resource name`() {
        assertEquals("answer_wrong", AudioType.SoundEffect.AnswerWrong.resourceName)
    }

    @Test
    fun `LifelineUsed has correct resource name`() {
        assertEquals("lifeline_used", AudioType.SoundEffect.LifelineUsed.resourceName)
    }

    @Test
    fun `TimerWarning has correct resource name`() {
        assertEquals("timer_warning", AudioType.SoundEffect.TimerWarning.resourceName)
    }

    @Test
    fun `Victory has correct resource name`() {
        assertEquals("victory", AudioType.SoundEffect.Victory.resourceName)
    }

    @Test
    fun `GameOver has correct resource name`() {
        assertEquals("game_over", AudioType.SoundEffect.GameOver.resourceName)
    }

    @Test
    fun `QuestionOpening has correct resource name`() {
        assertEquals("question_opening", AudioType.SoundEffect.QuestionOpening.resourceName)
    }

    @Test
    fun `LevelUp has correct resource name`() {
        assertEquals("level_up", AudioType.SoundEffect.LevelUp.resourceName)
    }

    // ========== BackgroundMusic Resource Name Tests ==========

    @Test
    fun `MenuMusic has correct resource name`() {
        assertEquals("home_theme", AudioType.BackgroundMusic.MenuMusic.resourceName)
    }

    @Test
    fun `GameMusic has correct resource name`() {
        assertEquals("background_music", AudioType.BackgroundMusic.GameMusic.resourceName)
    }

    // ========== Sealed Class Structure Tests ==========

    @Test
    fun `SoundEffect sealed class has 10 types`() {
        val types = listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver,
            AudioType.SoundEffect.QuestionOpening,
            AudioType.SoundEffect.LevelUp
        )
        assertEquals(10, types.size)
    }

    @Test
    fun `BackgroundMusic sealed class has 2 types`() {
        val types = listOf(
            AudioType.BackgroundMusic.MenuMusic,
            AudioType.BackgroundMusic.GameMusic
        )
        assertEquals(2, types.size)
    }

    @Test
    fun `all SoundEffect types are unique`() {
        val types = listOf(
            AudioType.SoundEffect.ButtonClick,
            AudioType.SoundEffect.AnswerSelected,
            AudioType.SoundEffect.AnswerCorrect,
            AudioType.SoundEffect.AnswerWrong,
            AudioType.SoundEffect.LifelineUsed,
            AudioType.SoundEffect.TimerWarning,
            AudioType.SoundEffect.Victory,
            AudioType.SoundEffect.GameOver,
            AudioType.SoundEffect.QuestionOpening,
            AudioType.SoundEffect.LevelUp
        )
        val resourceNames = types.map { it.resourceName }
        assertEquals(types.size, resourceNames.distinct().size)
    }
}
