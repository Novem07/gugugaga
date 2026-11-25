package com.vitalpulse.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.HealthInsight
import com.vitalpulse.app.domain.model.InsightCategory
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.model.VitalLog
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.domain.model.WellnessLevel
import com.vitalpulse.app.domain.model.WellnessScore
import com.vitalpulse.app.domain.repository.HealthRepository
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import com.vitalpulse.app.domain.usecase.CalculateWellnessScoreUseCase
import com.vitalpulse.app.domain.usecase.GenerateHealthInsightUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val todayDateLabel: String = "",
    val profile: UserProfile = UserProfile(),
    val summary: DailyHealthSummary = DailyHealthSummary(epochDay = DateUtils.todayEpochDay()),
    val wellnessScore: WellnessScore = WellnessScore(
        overall = 0,
        hydrationScore = 0,
        sleepScore = 0,
        heartRateScore = 70,
        activityScore = 0,
        level = WellnessLevel.MODERATE
    ),
    val insight: HealthInsight = HealthInsight(
        title = "Welcome to VitalPulse",
        message = "Log your water, heart rate, sleep, and steps to unlock daily insights.",
        category = InsightCategory.POSITIVE
    ),
    val todayLogs: List<VitalLog> = emptyList()
)

sealed interface HomeUiEvent {
    data class ShowMessage(val message: String, val canUndo: Boolean = false) : HomeUiEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val healthRepository: HealthRepository,
    userPreferencesRepository: UserPreferencesRepository,
    private val calculateWellnessScore: CalculateWellnessScoreUseCase,
    private val generateHealthInsight: GenerateHealthInsightUseCase,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val today = DateUtils.todayEpochDay()
    private var lastDeletedLog: VitalLog? = null

    private val _events = Channel<HomeUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        healthRepository.observeLogsForDay(today),
        healthRepository.observeDailySummaries(today, today),
        userPreferencesRepository.userProfile
    ) { logs, summaries, profile ->
        val summary = summaries.firstOrNull() ?: DailyHealthSummary(epochDay = today)
        val score = calculateWellnessScore(summary, profile)
        val insight = generateHealthInsight(summary, profile)
        HomeUiState(
            isLoading = false,
            todayDateLabel = DateUtils.formatFullDate(today),
            profile = profile,
            summary = summary,
            wellnessScore = score,
            insight = insight,
            todayLogs = logs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(todayDateLabel = DateUtils.formatFullDate(today))
    )

    fun onScreenVisible() {
        analyticsTracker.trackScreen("home_dashboard")
    }

    fun quickAddWater(amountMl: Int) {
        if (amountMl <= 0) return
        viewModelScope.launch {
            healthRepository.addVitalLog(
                VitalLog(
                    type = VitalType.WATER,
                    value = amountMl.toDouble(),
                    unit = "ml",
                    note = "Quick hydration",
                    epochDay = today
                )
            )
            analyticsTracker.trackEvent("water_quick_add", mapOf("ml" to amountMl.toString()))
            _events.send(HomeUiEvent.ShowMessage("Added +$amountMl ml water"))
        }
    }

    fun logVital(type: VitalType, value: Double, note: String) {
        if (value <= 0.0) return
        viewModelScope.launch {
            healthRepository.addVitalLog(
                VitalLog(
                    type = type,
                    value = value,
                    unit = type.defaultUnit,
                    note = note.trim(),
                    epochDay = today
                )
            )
            analyticsTracker.trackEvent(
                "vital_logged",
                mapOf("type" to type.name, "value" to value.toString())
            )
            _events.send(HomeUiEvent.ShowMessage("Saved ${type.name.lowercase().replace('_', ' ')} entry"))
        }
    }

    fun deleteLog(log: VitalLog) {
        viewModelScope.launch {
            lastDeletedLog = log
            healthRepository.deleteVitalLog(log.id)
            analyticsTracker.trackEvent("vital_deleted", mapOf("type" to log.type.name))
            _events.send(HomeUiEvent.ShowMessage("Entry removed", canUndo = true))
        }
    }

    fun undoDelete() {
        val log = lastDeletedLog ?: return
        lastDeletedLog = null
        viewModelScope.launch {
            healthRepository.restoreVitalLog(log)
            analyticsTracker.trackEvent("vital_delete_undone", mapOf("type" to log.type.name))
        }
    }
}
