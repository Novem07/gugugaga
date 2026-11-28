package com.gugugaga.app.ui.home

import app.cash.turbine.test
import com.gugugaga.app.MainDispatcherRule
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.sensor.StepCounterManager
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import com.gugugaga.app.domain.usecase.CalculateCaloriePlanUseCase
import com.gugugaga.app.domain.usecase.CalculateWellnessScoreUseCase
import com.gugugaga.app.domain.usecase.GenerateHealthInsightUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val healthRepository = mockk<HealthRepository>(relaxed = true)
    private val preferencesRepository = mockk<UserPreferencesRepository>(relaxed = true)
    private val reminderRepository = mockk<ReminderRepository>(relaxed = true)
    private val stepCounterManager = mockk<StepCounterManager>(relaxed = true)
    private val analyticsTracker = mockk<AnalyticsTracker>(relaxed = true)

    @Before
    fun setup() {
        every { stepCounterManager.hasHardwareStepSensor } returns true
        every { stepCounterManager.hasActivityRecognitionPermission() } returns false
        every { stepCounterManager.observeSteps() } returns emptyFlow()
        every { preferencesRepository.activeSleepStartMillis } returns MutableStateFlow(null)
        every { preferencesRepository.todaySensorSteps } returns MutableStateFlow(0)
        every { reminderRepository.observeReminders() } returns MutableStateFlow(emptyList())
    }

    private fun createViewModel(): HomeViewModel {
        val caloriePlanUseCase = CalculateCaloriePlanUseCase()
        return HomeViewModel(
            healthRepository = healthRepository,
            userPreferencesRepository = preferencesRepository,
            reminderRepository = reminderRepository,
            calculateWellnessScore = CalculateWellnessScoreUseCase(),
            calculateCaloriePlan = caloriePlanUseCase,
            generateHealthInsight = GenerateHealthInsightUseCase(caloriePlanUseCase),
            stepCounterManager = stepCounterManager,
            analyticsTracker = analyticsTracker
        )
    }

    @Test
    fun `uiState merges hardware sensor steps with daily logs and computes wellness score`() = runTest {
        val logsFlow = MutableStateFlow(
            listOf(VitalLog(id = 1, type = VitalType.WATER, value = 500.0, epochDay = 20000L))
        )
        val summaryFlow = MutableStateFlow(
            listOf(
                DailyHealthSummary(
                    epochDay = 20000L,
                    totalWaterMl = 2000,
                    latestHeartRateBpm = 70,
                    sleepHours = 8.0,
                    totalSteps = 3000,
                    totalCaloriesLogged = 1600,
                    totalCaloriesBurned = 200
                )
            )
        )
        every { healthRepository.observeLogsForDay(any()) } returns logsFlow
        every { healthRepository.observeDailySummaries(any(), any()) } returns summaryFlow
        every { preferencesRepository.userProfile } returns MutableStateFlow(
            UserProfile(waterGoalMl = 2000, sleepGoalHours = 8.0, stepsGoal = 8000)
        )
        every { preferencesRepository.todaySensorSteps } returns MutableStateFlow(5000)

        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(8000, loaded.summary.totalSteps)
            assertEquals(100, loaded.wellnessScore.overall)
            assertEquals(1400, loaded.calorieProgress.netKcal)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `logging weight also syncs current weight in preferences`() = runTest {
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile())
        coEvery { healthRepository.addVitalLog(any()) } returns 99L

        val viewModel = createViewModel()
        viewModel.logVital(VitalType.WEIGHT, 65.5, "Cân sáng")
        advanceUntilIdle()

        coVerify(exactly = 1) {
            healthRepository.addVitalLog(match { it.type == VitalType.WEIGHT && it.value == 65.5 })
        }
        coVerify(exactly = 1) {
            preferencesRepository.updateCurrentWeight(65.5)
        }
    }

    @Test
    fun `selecting weight goal updates preferences and reschedules reminders`() = runTest {
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile(weightGoal = WeightGoal.MAINTAIN))

        val viewModel = createViewModel()
        viewModel.selectWeightGoal(WeightGoal.GAIN)
        advanceUntilIdle()

        coVerify(exactly = 1) { preferencesRepository.updateWeightGoal(WeightGoal.GAIN) }
        coVerify(exactly = 1) { reminderRepository.rescheduleAllEnabled(WeightGoal.GAIN, any()) }
    }

    @Test
    fun `startSleep and finishSleep persist sleep log and clear session`() = runTest {
        val startMillis = System.currentTimeMillis() - 7_200_000L
        val sleepStartFlow = MutableStateFlow<Long?>(startMillis)
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile())
        every { preferencesRepository.activeSleepStartMillis } returns sleepStartFlow
        coEvery { healthRepository.addVitalLog(any()) } returns 10L

        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitItem()
            awaitItem()

            viewModel.finishSleep()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                healthRepository.addVitalLog(match { it.type == VitalType.SLEEP && it.value >= 1.9 })
            }
            coVerify(exactly = 1) { preferencesRepository.clearSleepSession() }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `quickAddWater inserts water log and tracks analytics event`() = runTest {
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile())
        coEvery { healthRepository.addVitalLog(any()) } returns 42L

        val viewModel = createViewModel()

        viewModel.quickAddWater(250)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            healthRepository.addVitalLog(match { it.type == VitalType.WATER && it.value == 250.0 })
        }
        verify(exactly = 1) {
            analyticsTracker.trackEvent("water_quick_add", mapOf("ml" to "250"))
        }
    }

    @Test
    fun `deleteLog followed by undoDelete restores removed entry`() = runTest {
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile())

        val viewModel = createViewModel()

        val log = VitalLog(id = 7L, type = VitalType.HEART_RATE, value = 72.0, epochDay = 20000L)
        viewModel.deleteLog(log)
        advanceUntilIdle()

        coVerify(exactly = 1) { healthRepository.deleteVitalLog(7L) }

        viewModel.undoDelete()
        advanceUntilIdle()

        coVerify(exactly = 1) { healthRepository.restoreVitalLog(log) }
    }
}
