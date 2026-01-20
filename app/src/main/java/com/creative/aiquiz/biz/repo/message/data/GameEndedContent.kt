package com.creative.aiquiz.biz.repo.message.data

/**
 * Created by dan on 15/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class GameEndedContent(
    val title: String,
    val subtitle: String,
    val playAgainButtonText: String,
    val backToMenuButtonText: String,
)
