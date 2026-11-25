package com.vitalpulse.app.ui.nutrition

import app.cash.turbine.test
import com.vitalpulse.app.MainDispatcherRule
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.domain.model.MealSummary
import com.vitalpulse.app.domain.repository.NutritionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nutritionRepository = mockk<NutritionRepository>(relaxed = true)
    private val analyticsTracker = mockk<AnalyticsTracker>(relaxed = true)

    private val sampleMeal = MealSummary(
        id = "52959",
        name = "Baked Salmon with Fennel",
        category = "Seafood",
        area = "British",
        thumbnailUrl = "https://example.com/salmon.jpg",
        wellnessTag = "Omega-3 Rich",
        estimatedCalories = 420
    )

    @Test
    fun `debounced search fetches matching meals and syncs saved bookmark state`() = runTest {
        val savedIdsFlow = MutableStateFlow(setOf("52959"))
        every { nutritionRepository.observeSavedMealIds() } returns savedIdsFlow
        every { nutritionRepository.observeSavedMeals() } returns MutableStateFlow(emptyList())
        coEvery { nutritionRepository.getMealsByCategory(any()) } returns AppResult.Success(emptyList())
        coEvery { nutritionRepository.searchMeals("salmon") } returns AppResult.Success(listOf(sampleMeal))

        val viewModel = NutritionViewModel(nutritionRepository, analyticsTracker)

        viewModel.uiState.test {
            // Trigger debounced query
            viewModel.onQueryChange("salmon")
            advanceTimeBy(400)
            advanceUntilIdle()

            val latest = expectMostRecentItem()
            assertEquals("salmon", latest.query)
            val feed = latest.feedState as MealsFeedState.Success
            assertEquals(1, feed.meals.size)
            assertTrue(feed.meals.first().isSaved)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { nutritionRepository.searchMeals("salmon") }
    }

    @Test
    fun `network failure emits Error state and retry recovers`() = runTest {
        every { nutritionRepository.observeSavedMealIds() } returns MutableStateFlow(emptySet())
        every { nutritionRepository.observeSavedMeals() } returns MutableStateFlow(emptyList())
        coEvery { nutritionRepository.getMealsByCategory("Seafood") } returnsMany listOf(
            AppResult.Error("No internet connection"),
            AppResult.Success(listOf(sampleMeal))
        )

        val viewModel = NutritionViewModel(nutritionRepository, analyticsTracker)

        viewModel.uiState.test {
            advanceTimeBy(400)
            advanceUntilIdle()
            val errorState = expectMostRecentItem()
            assertTrue(errorState.feedState is MealsFeedState.Error)

            viewModel.retry()
            advanceUntilIdle()
            val recoveredState = expectMostRecentItem()
            assertTrue(recoveredState.feedState is MealsFeedState.Success)
            assertEquals(1, (recoveredState.feedState as MealsFeedState.Success).meals.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
