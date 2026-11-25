package com.vitalpulse.app.ui.home

import app.cash.turbine.test
import com.vitalpulse.app.MainDispatcherRule
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.model.VitalLog
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.domain.repository.HealthRepository
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import com.vitalpulse.app.domain.usecase.CalculateWellnessScoreUseCase
import com.vitalpulse.app.domain.usecase.GenerateHealthInsightUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val healthRepository = mockk<HealthRepository>(relaxed = true)
    private val preferencesRepository = mockk<UserPreferencesRepository>()
    private val analyticsTracker = mockk<AnalyticsTracker>(relaxed = true)

    @Test
    fun `uiState combines logs, summary, and user profile into wellness score`() = runTest {
        val logsFlow = MutableStateFlow(
            listOf(
                VitalLog(id = 1, type = VitalType.WATER, value = 500.0, epochDay = 20000L)
            )
        )
        val summaryFlow = MutableStateFlow(
            listOf(
                DailyHealthSummary(
                    epochDay = 20000L,
                    totalWaterMl = 2000,
                    latestHeartRateBpm = 70,
                    sleepHours = 8.0,
                    totalSteps = 8000
                )
            )
        )
        val profileFlow = MutableStateFlow(UserProfile(waterGoalMl = 2000, sleepGoalHours = 8.0, stepsGoal = 8000))

        every { healthRepository.observeLogsForDay(any()) } returns logsFlow
        every { healthRepository.observeDailySummaries(any(), any()) } returns summaryFlow
        every { preferencesRepository.userProfile } returns profileFlow

        val viewModel = HomeViewModel(
            healthRepository = healthRepository,
            userPreferencesRepository = preferencesRepository,
            calculateWellnessScore = CalculateWellnessScoreUseCase(),
            generateHealthInsight = GenerateHealthInsightUseCase(),
            analyticsTracker = analyticsTracker
        )

        viewModel.uiState.test {
            // Initial state
            awaitItem()
            val loaded = awaitItem()
            assertFalse(loaded.isLoading)
            assertEquals(100, loaded.wellnessScore.overall)
            assertEquals(1, loaded.todayLogs.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `quickAddWater inserts water log and tracks analytics event`() = runTest {
        every { healthRepository.observeLogsForDay(any()) } returns MutableStateFlow(emptyList())
        every { healthRepository.observeDailySummaries(any(), any()) } returns MutableStateFlow(emptyList())
        every { preferencesRepository.userProfile } returns MutableStateFlow(UserProfile())
        coEvery { healthRepository.addVitalLog(any()) } returns 42L

        val viewModel = HomeViewModel(
            healthRepository = healthRepository,
            userPreferencesRepository = preferencesRepository,
            calculateWellnessScore = CalculateWellnessScoreUseCase(),
            generateHealthInsight = GenerateHealthInsightUseCase(),
            analyticsTracker = analyticsTracker
        )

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

        val viewModel = HomeViewModel(
            healthRepository = healthRepository,
            userPreferencesRepository = preferencesRepository,
            calculateWellnessScore = CalculateWellnessScoreUseCase(),
            generateHealthInsight = GenerateHealthInsightUseCase(),
            analyticsTracker = analyticsTracker
        )

        val log = VitalLog(id = 7L, type = VitalType.HEART_RATE, value = 72.0, epochDay = 20000L)
        viewModel.deleteLog(log)
        advanceUntilIdle()

        coVerify(exactly = 1) { healthRepository.deleteVitalLog(7L) }

        viewModel.undoDelete()
        advanceUntilIdle()

        coVerify(exactly = 1) { healthRepository.restoreVitalLog(log) }
    }
}
