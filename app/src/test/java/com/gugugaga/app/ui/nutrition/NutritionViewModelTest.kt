package com.gugugaga.app.ui.nutrition

import app.cash.turbine.test
import com.gugugaga.app.MainDispatcherRule
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.common.AppResult
import com.gugugaga.app.domain.model.MealCategory
import com.gugugaga.app.domain.model.MealItem
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.NutritionRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val nutritionRepository = mockk<NutritionRepository>(relaxed = true)
    private val healthRepository = mockk<HealthRepository>(relaxed = true)
    private val userPreferencesRepository = mockk<UserPreferencesRepository>(relaxed = true)
    private val analyticsTracker = mockk<AnalyticsTracker>(relaxed = true)

    private val phoMeal = MealItem(
        id = "vn-01",
        category = MealCategory.BREAKFAST,
        nameVi = "Phở gà ta ít béo",
        nameEn = "Lean Chicken Pho",
        regionVi = "Miền Bắc",
        regionEn = "Northern Vietnam",
        tagVi = "Giàu đạm",
        tagEn = "High Protein",
        calories = 380,
        proteinG = 32,
        carbsG = 46,
        fatG = 7,
        imageUrl = "https://example.com/pho.jpg",
        ingredientsVi = listOf("Ức gà"),
        ingredientsEn = listOf("Chicken breast"),
        stepsVi = "Nấu phở",
        stepsEn = "Cook pho"
    )

    private val canhChuaMeal = phoMeal.copy(
        id = "vn-04",
        category = MealCategory.SOUP,
        nameVi = "Canh chua cá lóc đồng",
        nameEn = "Mekong Sour Fish Soup"
    )

    @Before
    fun setup() {
        every { userPreferencesRepository.userProfile } returns MutableStateFlow(UserProfile())
    }

    private fun createViewModel() = NutritionViewModel(
        nutritionRepository = nutritionRepository,
        healthRepository = healthRepository,
        userPreferencesRepository = userPreferencesRepository,
        analyticsTracker = analyticsTracker
    )

    @Test
    fun `Vietnamese diacritic-insensitive search matches Pho and syncs saved bookmark`() = runTest {
        every { nutritionRepository.observeSavedMealIds() } returns MutableStateFlow(setOf("vn-01"))
        every { nutritionRepository.observeSavedMeals() } returns MutableStateFlow(emptyList())
        coEvery { nutritionRepository.getAllMeals(any()) } returns AppResult.Success(listOf(phoMeal, canhChuaMeal))

        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onQueryChange("pho ga")
            advanceTimeBy(300)
            advanceUntilIdle()

            val latest = expectMostRecentItem()
            val feed = latest.feedState as MealsFeedState.Success
            assertEquals(1, feed.meals.size)
            assertEquals("vn-01", feed.meals.first().id)
            assertTrue(feed.meals.first().isSaved)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `network failure emits Error state and retry recovers`() = runTest {
        every { nutritionRepository.observeSavedMealIds() } returns MutableStateFlow(emptySet())
        every { nutritionRepository.observeSavedMeals() } returns MutableStateFlow(emptyList())
        coEvery { nutritionRepository.getAllMeals(any()) } returnsMany listOf(
            AppResult.Error("No internet connection"),
            AppResult.Success(listOf(phoMeal))
        )

        val viewModel = createViewModel()

        viewModel.uiState.test {
            advanceTimeBy(300)
            advanceUntilIdle()
            val errorState = expectMostRecentItem()
            assertTrue(errorState.feedState is MealsFeedState.Error)

            viewModel.retry()
            advanceUntilIdle()
            val recovered = expectMostRecentItem()
            assertTrue(recovered.feedState is MealsFeedState.Success)
            assertEquals(1, (recovered.feedState as MealsFeedState.Success).meals.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
