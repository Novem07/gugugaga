package com.vitalpulse.app.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.core.sensor.HardwareStepEvent
import com.vitalpulse.app.core.sensor.StepCounterManager
import com.vitalpulse.app.domain.model.AppLanguage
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@Immutable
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
        title = "",
        message = "",
        category = InsightCategory.POSITIVE
    ),
    val todayLogs: List<VitalLog> = emptyList(),
    val activeSleepStartMillis: Long? = null,
    val hasHardwareStepSensor: Boolean = false,
    val isStepSensorAuthorized: Boolean = false
)

sealed interface HomeUiEvent {
    data class ShowMessage(val message: String, val canUndo: Boolean = false) : HomeUiEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val healthRepository: HealthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val calculateWellnessScore: CalculateWellnessScoreUseCase,
    private val generateHealthInsight: GenerateHealthInsightUseCase,
    private val stepCounterManager: StepCounterManager,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val today = DateUtils.todayEpochDay()
    private var lastDeletedLog: VitalLog? = null

    private val sensorPermissionGranted = MutableStateFlow(stepCounterManager.hasActivityRecognitionPermission())

    private val _events = Channel<HomeUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            sensorPermissionGranted
                .flatMapLatest { granted ->
                    if (granted && stepCounterManager.hasHardwareStepSensor) {
                        stepCounterManager.observeSteps()
                    } else {
                        flowOf()
                    }
                }
                .collect { event ->
                    val currentDay = DateUtils.todayEpochDay()
                    when (event) {
                        is HardwareStepEvent.CumulativeCounter ->
                            userPreferencesRepository.recordHardwareStepCounter(event.totalSinceBoot, currentDay)
                        is HardwareStepEvent.StepDetected ->
                            userPreferencesRepository.incrementHardwareStepDetector(event.delta, currentDay)
                    }
                }
        }
    }

    private val baseDataFlow = combine(
        healthRepository.observeLogsForDay(today),
        healthRepository.observeDailySummaries(today, today),
        userPreferencesRepository.userProfile
    ) { logs, summaries, profile ->
        Triple(logs, summaries, profile)
    }

    private val sessionFlow = combine(
        userPreferencesRepository.activeSleepStartMillis,
        userPreferencesRepository.todaySensorSteps,
        sensorPermissionGranted
    ) { sleepStart, sensorSteps, permissionGranted ->
        Triple(sleepStart, sensorSteps, permissionGranted)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        baseDataFlow,
        sessionFlow
    ) { (logs, summaries, profile), (sleepStart, sensorSteps, permissionGranted) ->
        val rawSummary = summaries.firstOrNull() ?: DailyHealthSummary(epochDay = today)
        val mergedSummary = rawSummary.copy(
            totalSteps = rawSummary.totalSteps + sensorSteps
        )
        val score = calculateWellnessScore(mergedSummary, profile)
        val insight = generateHealthInsight(mergedSummary, profile)

        HomeUiState(
            isLoading = false,
            todayDateLabel = DateUtils.formatFullDate(today, profile.language),
            profile = profile,
            summary = mergedSummary,
            wellnessScore = score,
            insight = insight,
            todayLogs = logs,
            activeSleepStartMillis = sleepStart,
            hasHardwareStepSensor = stepCounterManager.hasHardwareStepSensor,
            isStepSensorAuthorized = permissionGranted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            todayDateLabel = DateUtils.formatFullDate(today, AppLanguage.VI),
            hasHardwareStepSensor = stepCounterManager.hasHardwareStepSensor,
            isStepSensorAuthorized = sensorPermissionGranted.value
        )
    )

    fun onScreenVisible() {
        sensorPermissionGranted.value = stepCounterManager.hasActivityRecognitionPermission()
        analyticsTracker.trackScreen("home_dashboard")
    }

    fun onStepPermissionResult(granted: Boolean) {
        sensorPermissionGranted.value = granted
        analyticsTracker.trackEvent("step_sensor_permission", mapOf("granted" to granted.toString()))
        if (granted) {
            val isVi = uiState.value.profile.language == AppLanguage.VI
            viewModelScope.launch {
                _events.send(
                    HomeUiEvent.ShowMessage(
                        if (isVi) "Đã bật cảm biến đếm bước chân tự động"
                        else "Live hardware step counter enabled"
                    )
                )
            }
        }
    }

    fun startSleep() {
        val now = System.currentTimeMillis()
        val isVi = uiState.value.profile.language == AppLanguage.VI
        viewModelScope.launch {
            userPreferencesRepository.startSleepSession(now)
            analyticsTracker.trackEvent("sleep_session_started")
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Bắt đầu theo dõi giấc ngủ lúc ${DateUtils.formatTime(now)}"
                    else "Sleep tracking started at ${DateUtils.formatTime(now)}"
                )
            )
        }
    }

    fun finishSleep() {
        val startMillis = uiState.value.activeSleepStartMillis ?: return
        val now = System.currentTimeMillis()
        val elapsedMillis = (now - startMillis).coerceAtLeast(0L)
        val rawHours = elapsedMillis / 3_600_000.0
        val roundedHours = ((rawHours * 10.0).roundToInt() / 10.0).coerceAtLeast(0.1)
        val isVi = uiState.value.profile.language == AppLanguage.VI

        val startLabel = DateUtils.formatTime(startMillis)
        val endLabel = DateUtils.formatTime(now)
        val note = if (isVi) "Ngủ từ $startLabel đến $endLabel" else "Slept $startLabel – $endLabel"

        viewModelScope.launch {
            healthRepository.addVitalLog(
                VitalLog(
                    type = VitalType.SLEEP,
                    value = roundedHours,
                    unit = if (isVi) "giờ" else "hrs",
                    note = note,
                    epochDay = DateUtils.todayEpochDay()
                )
            )
            userPreferencesRepository.clearSleepSession()
            analyticsTracker.trackEvent("sleep_session_finished", mapOf("hours" to roundedHours.toString()))
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Chào buổi sáng! Đã lưu ${"%.1f".format(roundedHours)} giờ ngủ"
                    else "Good morning! Logged ${"%.1f".format(roundedHours)} hrs of sleep"
                )
            )
        }
    }

    fun cancelSleep() {
        val isVi = uiState.value.profile.language == AppLanguage.VI
        viewModelScope.launch {
            userPreferencesRepository.clearSleepSession()
            analyticsTracker.trackEvent("sleep_session_cancelled")
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Đã hủy phiên theo dõi giấc ngủ" else "Sleep session cancelled"
                )
            )
        }
    }

    fun quickAddWater(amountMl: Int) {
        if (amountMl <= 0) return
        val isVi = uiState.value.profile.language == AppLanguage.VI
        viewModelScope.launch {
            healthRepository.addVitalLog(
                VitalLog(
                    type = VitalType.WATER,
                    value = amountMl.toDouble(),
                    unit = "ml",
                    note = if (isVi) "Uống nước nhanh" else "Quick hydration",
                    epochDay = today
                )
            )
            analyticsTracker.trackEvent("water_quick_add", mapOf("ml" to amountMl.toString()))
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Đã thêm +$amountMl ml nước" else "Added +$amountMl ml water"
                )
            )
        }
    }

    fun logVital(type: VitalType, value: Double, note: String) {
        if (value <= 0.0) return
        val isVi = uiState.value.profile.language == AppLanguage.VI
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
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Đã lưu bản ghi sức khỏe" else "Saved vital entry"
                )
            )
        }
    }

    fun deleteLog(log: VitalLog) {
        val isVi = uiState.value.profile.language == AppLanguage.VI
        viewModelScope.launch {
            lastDeletedLog = log
            healthRepository.deleteVitalLog(log.id)
            analyticsTracker.trackEvent("vital_deleted", mapOf("type" to log.type.name))
            _events.send(
                HomeUiEvent.ShowMessage(
                    message = if (isVi) "Đã xóa bản ghi" else "Entry removed",
                    canUndo = true
                )
            )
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
