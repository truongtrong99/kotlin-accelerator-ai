package com.creative.aiquiz.biz.repo.message

import com.creative.aiquiz.biz.repo.message.data.ConfirmExitGameContent
import com.creative.aiquiz.biz.repo.message.data.ConfirmWalkAwayContent
import com.creative.aiquiz.biz.repo.message.data.GameEndedContent
import com.creative.aiquiz.biz.repo.message.data.WatchAdContent

/**
 * Created by dan on 15/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface TextContentRepository {
    suspend fun getAffirmationMessage(): String
    suspend fun getWatchAdContent(): WatchAdContent
    suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent
    suspend fun getConfirmExitGameContent(): ConfirmExitGameContent
    suspend fun getGameEndedContent(): GameEndedContent
}
