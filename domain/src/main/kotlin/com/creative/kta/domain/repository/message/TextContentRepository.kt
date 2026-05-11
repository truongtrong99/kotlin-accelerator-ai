package com.creative.kta.domain.repository.message

import com.creative.kta.domain.repository.message.data.ConfirmExitGameContent
import com.creative.kta.domain.repository.message.data.ConfirmWalkAwayContent
import com.creative.kta.domain.repository.message.data.GameEndedContent
import com.creative.kta.domain.repository.message.data.WatchAdContent

interface TextContentRepository {
    suspend fun getAffirmationMessage(): String
    suspend fun getWatchAdContent(): WatchAdContent
    suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent
    suspend fun getConfirmExitGameContent(): ConfirmExitGameContent
    suspend fun getGameEndedContent(): GameEndedContent
}
