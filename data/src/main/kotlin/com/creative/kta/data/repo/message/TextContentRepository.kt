package com.creative.kta.data.repo.message

import com.creative.kta.data.repo.message.data.ConfirmExitGameContent
import com.creative.kta.data.repo.message.data.ConfirmWalkAwayContent
import com.creative.kta.data.repo.message.data.GameEndedContent
import com.creative.kta.data.repo.message.data.WatchAdContent

interface TextContentRepository {
    suspend fun getAffirmationMessage(): String
    suspend fun getWatchAdContent(): WatchAdContent
    suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent
    suspend fun getConfirmExitGameContent(): ConfirmExitGameContent
    suspend fun getGameEndedContent(): GameEndedContent
}
