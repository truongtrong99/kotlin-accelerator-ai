package com.creative.aiquiz.data.repo.audio

sealed class AudioType {

    sealed class SoundEffect(val resourceName: String) : AudioType() {
        // UI Sounds
        data object ButtonClick : SoundEffect("button_click")

        // Answer Sounds
        data object AnswerSelected : SoundEffect("answer_selected")
        data object AnswerCorrect : SoundEffect("answer_correct")
        data object AnswerWrong : SoundEffect("answer_wrong")

        // Lifeline Sounds
        data object LifelineUsed : SoundEffect("lifeline_used")

        // Timer Sounds
        data object TimerWarning : SoundEffect("timer_warning")

        // Game Result Sounds
        data object Victory : SoundEffect("victory")
        data object GameOver : SoundEffect("game_over")

        // Question Flow Sounds
        data object QuestionOpening : SoundEffect("question_opening")
        data object LevelUp : SoundEffect("level_up")
    }

    sealed class BackgroundMusic(val resourceName: String) : AudioType() {
        data object MenuMusic : BackgroundMusic("home_theme")
        data object GameMusic : BackgroundMusic("background_music")
    }
}
