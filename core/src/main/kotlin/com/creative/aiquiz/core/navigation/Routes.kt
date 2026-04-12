package com.creative.aiquiz.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object MenuRouteData

@Serializable
data class GameRouteData(
    val category: String? = null,
    val isPractice: Boolean = false,
    val isDailyChallenge: Boolean = false,
)

@Serializable
data object PaywallRouteData
