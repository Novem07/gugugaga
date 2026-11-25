package com.vitalpulse.app.core.analytics

import kotlinx.coroutines.flow.StateFlow

data class AnalyticsEvent(
    val name: String,
    val params: Map<String, String> = emptyMap(),
    val timestampMillis: Long = System.currentTimeMillis()
)

/**
 * Production-ready analytics abstraction.
 * Allows swapping the implementation to FirebaseAnalytics / Mixpanel without touching ViewModels or UI.
 */
interface AnalyticsTracker {
    val recentEvents: StateFlow<List<AnalyticsEvent>>
    fun trackEvent(name: String, params: Map<String, String> = emptyMap())
    fun trackScreen(screenName: String)
}
