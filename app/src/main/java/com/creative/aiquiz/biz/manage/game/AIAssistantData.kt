package com.creative.aiquiz.biz.manage.game

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class AIAssistantData(
    val selectedAnswer: String,
    val hint: String,
    val confidence: Int // 0 to 100
)
