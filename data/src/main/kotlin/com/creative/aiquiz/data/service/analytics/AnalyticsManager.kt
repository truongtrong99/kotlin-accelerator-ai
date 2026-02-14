package com.creative.aiquiz.data.service.analytics

interface AnalyticsManager {
    fun logEvent(event: String, params: Map<String, Any> = emptyMap())
    fun setUserProperty(name: String, value: String?)
    fun setUserId(userId: String?)
    fun logScreenView(screenName: String, screenClass: String)
}
