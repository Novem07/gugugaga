package com.gugugaga.app.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.core.sensor.HardwareStepEvent
import com.gugugaga.app.core.sensor.StepCounterManager
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.CalorieDayProgress
import com.gugugaga.app.domain.model.CaloriePlan
import com.gugugaga.app.domain.model.CalorieStatus
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.HealthInsight
import com.gugugaga.app.domain.model.InsightCategory
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.model.WellnessLevel
import com.gugugaga.app.domain.model.WellnessScore
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import com.gugugaga.app.domain.usecase.CalculateCaloriePlanUseCase
import com.gugugaga.app.domain.usecase.CalculateWellnessScoreUseCase
import com.gugugaga.app.domain.usecase.GenerateHealthInsightUseCase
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
    val calorieProgress: CalorieDayProgress = CalorieDayProgress(
        plan = CaloriePlan(
            bmr = 1600,
            tdee = 2200,
            dailyCalorieGoal = 2200,
            calorieDeltaFromTdee = 0,
            proteinGoalG = 138,
            carbsGoalG = 248,
            fatGoalG = 73,
            estimatedWeeksToGoal = null
        ),
        consumedKcal = 0,
        burnedKcal = 0,
        netKcal = 0,
        remainingKcal = 2200,
        progressFraction = 0f,
        status = CalorieStatus.UNDER_TARGET,
        proteinG = 0,
        carbsG = 0,
        fatG = 0
    ),
    val insight: HealthInsight = HealthInsight(
        title = "",
        message = "",
        category = InsightCategory.POSITIVE
    ),
    val todayLogs: List<VitalLog> = emptyList(),
    val activeSleepStartMillis: Long? = null,
    val activeRemindersCount: Int = 0,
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
    private val reminderRepository: ReminderRepository,
    private val calculateWellnessScore: CalculateWellnessScoreUseCase,
    private val calculateCaloriePlan: CalculateCaloriePlanUseCase,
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
        sensorPermissionGranted,
        reminderRepository.observeReminders()
    ) { sleepStart, sensorSteps, permissionGranted, reminders ->
        SessionBundle(
            sleepStart = sleepStart,
            sensorSteps = sensorSteps,
            permissionGranted = permissionGranted,
            activeRemindersCount = reminders.count { it.isEnabled }
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        baseDataFlow,
        sessionFlow
    ) { (logs, summaries, profile), session ->
        val rawSummary = summaries.firstOrNull() ?: DailyHealthSummary(epochDay = today)
        val mergedSummary = rawSummary.copy(
            totalSteps = rawSummary.totalSteps + session.sensorSteps
        )
        val score = calculateWellnessScore(mergedSummary, profile)
        val calorieProgress = calculateCaloriePlan.evaluateDay(mergedSummary, profile)
        val insight = generateHealthInsight(mergedSummary, profile)

        HomeUiState(
            isLoading = false,
            todayDateLabel = DateUtils.formatFullDate(today, profile.language),
            profile = profile,
            summary = mergedSummary,
            wellnessScore = score,
            calorieProgress = calorieProgress,
            insight = insight,
            todayLogs = logs,
            activeSleepStartMillis = session.sleepStart,
            activeRemindersCount = session.activeRemindersCount,
            hasHardwareStepSensor = stepCounterManager.hasHardwareStepSensor,
            isStepSensorAuthorized = session.permissionGranted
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

    fun selectWeightGoal(goal: WeightGoal) {
        val currentProfile = uiState.value.profile
        if (currentProfile.weightGoal == goal) return
        val isVi = currentProfile.language == AppLanguage.VI
        viewModelScope.launch {
            userPreferencesRepository.updateWeightGoal(goal)
            reminderRepository.rescheduleAllEnabled(goal, currentProfile.language)
            analyticsTracker.trackEvent("weight_goal_changed", mapOf("goal" to goal.name))
            val label = when (goal) {
                WeightGoal.LOSE -> if (isVi) "Giảm cân" else "Lose Weight"
                WeightGoal.MAINTAIN -> if (isVi) "Giữ cân" else "Maintain Weight"
                WeightGoal.GAIN -> if (isVi) "Tăng cân" else "Gain Weight"
            }
            _events.send(
                HomeUiEvent.ShowMessage(
                    if (isVi) "Đã chuyển mục tiêu sang: $label" else "Weight goal switched to: $label"
                )
            )
        }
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

    fun logVital(
        type: VitalType,
        value: Double,
        note: String,
        proteinG: Int = 0,
        carbsG: Int = 0,
        fatG: Int = 0,
        mealSlot: MealSlot? = null
    ) {
        if (value <= 0.0) return
        val isVi = uiState.value.profile.language == AppLanguage.VI
        viewModelScope.launch {
            healthRepository.addVitalLog(
                VitalLog(
                    type = type,
                    value = value,
                    unit = type.defaultUnit,
                    note = note.trim(),
                    epochDay = today,
                    proteinG = proteinG.coerceAtLeast(0),
                    carbsG = carbsG.coerceAtLeast(0),
                    fatG = fatG.coerceAtLeast(0),
                    mealSlot = if (type == VitalType.MEAL) mealSlot else null
                )
            )
            if (type == VitalType.WEIGHT) {
                userPreferencesRepository.updateCurrentWeight(value)
            }
            analyticsTracker.trackEvent(
                "vital_logged",
                mapOf("type" to type.name, "value" to value.toString())
            )
            val msg = when (type) {
                VitalType.MEAL -> if (isVi) "Đã ghi +${value.roundToInt()} kcal vào nhật ký" else "Logged +${value.roundToInt()} kcal meal"
                VitalType.EXERCISE -> if (isVi) "Đã ghi đốt cháy ${value.roundToInt()} kcal" else "Logged ${value.roundToInt()} kcal burned"
                VitalType.WEIGHT -> if (isVi) "Đã cập nhật cân nặng ${"%.1f".format(value)} kg" else "Updated weight to ${"%.1f".format(value)} kg"
                else -> if (isVi) "Đã lưu bản ghi sức khỏe" else "Saved vital entry"
            }
            _events.send(HomeUiEvent.ShowMessage(msg))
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

    private data class SessionBundle(
        val sleepStart: Long?,
        val sensorSteps: Int,
        val permissionGranted: Boolean,
        val activeRemindersCount: Int
    )
}
