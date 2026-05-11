package com.creative.kta.data.service.analytics

import com.creative.kta.domain.service.analytics.AnalyticsManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import timber.log.Timber

class FirebaseAnalyticsManager(
    private val firebaseAnalytics: FirebaseAnalytics
) : AnalyticsManager {

    companion object {
        private const val TAG = "FirebaseAnalytics"
    }

    override fun logEvent(event: String, params: Map<String, Any>) {
        try {
            firebaseAnalytics.logEvent(event) {
                params.forEach { (key, value) ->
                    when (value) {
                        is String -> param(key, value)
                        is Long -> param(key, value)
                        is Double -> param(key, value)
                        is Int -> param(key, value.toLong())
                        is Boolean -> param(key, if (value) 1L else 0L)
                        else -> param(key, value.toString())
                    }
                }
            }
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to log event: $event")
        }
    }

    override fun setUserProperty(name: String, value: String?) {
        try {
            firebaseAnalytics.setUserProperty(name, value)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to set user property: $name")
        }
    }

    override fun setUserId(userId: String?) {
        try {
            firebaseAnalytics.setUserId(userId)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to set user id")
        }
    }

    override fun logScreenView(screenName: String, screenClass: String) {
        try {
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
                param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                param(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to log screen view: $screenName")
        }
    }
}
