package com.creative.aiquiz.biz.repo.leaderboard

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Remote user profile data model (matches Supabase users table).
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Serializable
data class LeaderboardEntry(
    @SerialName("rank")
    val rank: Long,
    
    @SerialName("id")
    val id: String,
    
    @SerialName("name")
    val name: String,
    
    @SerialName("avatar_url")
    val avatarUrl: String?,
    
    @SerialName("level")
    val level: Int,
    
    @SerialName("total_money_won")
    val totalMoneyWon: Long,
    
    @SerialName("total_games_played")
    val totalGamesPlayed: Int
)
