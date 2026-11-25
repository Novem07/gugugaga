package com.vitalpulse.app.ui.trends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.repository.HealthRepository
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import kotlin.math.roundToInt

enum class TrendRange(val days: Int, val label: String) {
    SEVEN_DAYS(7, "7D"),
    FOURTEEN_DAYS(14, "14D"),
    THIRTY_DAYS(30, "30D")
}

data class TrendsUiState(
    val selectedRange: TrendRange = TrendRange.SEVEN_DAYS,
    val summaries: List<DailyHealthSummary> = emptyList(),
    val waterGoalMl: Int = 2200,
    val avgHeartRateBpm: Int? = null,
    val avgWaterMl: Int = 0,
    val avgSleepHours: Double = 0.0,
    val hydrationStreakDays: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val healthRepository: HealthRepository,
    userPreferencesRepository: UserPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val selectedRange = MutableStateFlow(TrendRange.SEVEN_DAYS)

    val uiState: StateFlow<TrendsUiState> = selectedRange
        .flatMapLatest { range ->
            val end = DateUtils.todayEpochDay()
            val start = end - (range.days - 1).toLong()
            combine(
                healthRepository.observeDailySummaries(start, end),
                userPreferencesRepository.userProfile
            ) { summaries, profile ->
                val hrValues = summaries.mapNotNull { it.avgHeartRateBpm }
                val waterValues = summaries.filter { it.totalWaterMl > 0 }.map { it.totalWaterMl }
                val sleepValues = summaries.filter { it.sleepHours > 0.0 }.map { it.sleepHours }

                val streak = summaries.reversed().takeWhile {
                    it.totalWaterMl >= (profile.waterGoalMl * 0.8).roundToInt()
                }.size

                TrendsUiState(
                    selectedRange = range,
                    summaries = summaries,
                    waterGoalMl = profile.waterGoalMl,
                    avgHeartRateBpm = hrValues.takeIf { it.isNotEmpty() }?.average()?.roundToInt(),
                    avgWaterMl = waterValues.takeIf { it.isNotEmpty() }?.average()?.roundToInt() ?: 0,
                    avgSleepHours = sleepValues.takeIf { it.isNotEmpty() }?.average() ?: 0.0,
                    hydrationStreakDays = streak
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrendsUiState()
        )

    fun onScreenVisible() {
        analyticsTracker.trackScreen("trends_analytics")
    }

    fun selectRange(range: TrendRange) {
        selectedRange.value = range
        analyticsTracker.trackEvent("trend_range_changed", mapOf("range" to range.label))
    }
}
