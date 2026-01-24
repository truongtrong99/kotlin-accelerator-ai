package com.creative.aiquiz.data.repo.message

import com.creative.aiquiz.data.repo.message.data.ConfirmExitGameContent
import com.creative.aiquiz.data.repo.message.data.ConfirmWalkAwayContent
import com.creative.aiquiz.data.repo.message.data.GameEndedContent
import com.creative.aiquiz.data.repo.message.data.WatchAdContent

interface TextContentRepository {
    suspend fun getAffirmationMessage(): String
    suspend fun getWatchAdContent(): WatchAdContent
    suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent
    suspend fun getConfirmExitGameContent(): ConfirmExitGameContent
    suspend fun getGameEndedContent(): GameEndedContent
}
