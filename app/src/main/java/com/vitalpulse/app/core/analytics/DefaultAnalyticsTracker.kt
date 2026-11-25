package com.vitalpulse.app.core.analytics

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultAnalyticsTracker @Inject constructor() : AnalyticsTracker {

    private val _recentEvents = MutableStateFlow<List<AnalyticsEvent>>(emptyList())
    override val recentEvents: StateFlow<List<AnalyticsEvent>> = _recentEvents.asStateFlow()

    override fun trackEvent(name: String, params: Map<String, String>) {
        val event = AnalyticsEvent(name = name, params = params)
        runCatching { Log.d(TAG, "Event=$name params=$params") }
        _recentEvents.update { current ->
            (listOf(event) + current).take(MAX_STORED_EVENTS)
        }
    }

    override fun trackScreen(screenName: String) {
        trackEvent("screen_view", mapOf("screen_name" to screenName))
    }

    private companion object {
        const val TAG = "VitalPulseAnalytics"
        const val MAX_STORED_EVENTS = 30
    }
}
