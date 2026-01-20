package com.creative.aiquiz.biz.repo.message

import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.repo.message.data.ConfirmExitGameContent
import com.creative.aiquiz.biz.repo.message.data.ConfirmWalkAwayContent
import com.creative.aiquiz.biz.repo.message.data.GameEndedContent
import com.creative.aiquiz.biz.repo.message.data.WatchAdContent
import kotlinx.coroutines.withContext

/**
 * Created by dan on 15/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

private val AFFIRMATION_MESSAGES = listOf(
    "Your knowledge is your superpower! Keep learning and growing!",
    "You're officially smarter than a trivia game! 🧠",
    "Every question conquered is a step towards mastery!",
    "Brilliant performance! Your dedication truly shines!",
    "You've proven that curiosity and persistence win every time!",
    "Knowledge + Fun = You winning! Come back for more!",
    "Impressive! Your brain just leveled up! 🎮",
    "Who needs luck when you have this much knowledge? 🌟",
    "You didn't just play, you dominated! Ready for round two?",
    "Learning never felt this good, did it? Keep the momentum!"
)

class LocalTextContentRepositoryImpl(
    private val dispatchers: QzDispatchers
) : TextContentRepository {

    override suspend fun getAffirmationMessage(): String = withContext(dispatchers.io) {
        AFFIRMATION_MESSAGES.random()
    }

    override suspend fun getWatchAdContent(): WatchAdContent = withContext(dispatchers.io) {
        WatchAdContent(
            title = "Watch an Ad to Continue",
            message = "You can watch a short ad to continue your game from where you left off.",
            buttonText = "Watch Ad"
        )
    }

    override suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent = withContext(dispatchers.io) {
        ConfirmWalkAwayContent(
            title = "Walk Away?",
            message = "You'll take home your current winnings and end the game. This cannot be undone.",
            slideToConfirmText = "Slide to confirm",
            successText = "Confirm Walk Away",
            continueButtonText = "Keep Playing"
        )
    }

    override suspend fun getConfirmExitGameContent(): ConfirmExitGameContent = withContext(dispatchers.io) {
        ConfirmExitGameContent(
            title = "Exit Game?",
            message = "Your progress will be lost. Are you sure you want to exit?",
            confirmButtonText = "Exit Game",
            cancelButtonText = "Continue Playing"
        )
    }

    override suspend fun getGameEndedContent(): GameEndedContent = withContext(dispatchers.io) {
        GameEndedContent(
            title = "Game Over",
            subtitle = "You earned",
            playAgainButtonText = "Play Again",
            backToMenuButtonText = "Menu"
        )
    }
}
