package com.vitalpulse.app.ui.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.domain.model.MealSummary
import com.vitalpulse.app.domain.repository.NutritionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NutritionCategory(val label: String, val apiValue: String?) {
    SEAFOOD("Seafood", "Seafood"),
    CHICKEN("High Protein", "Chicken"),
    VEGETARIAN("Vegetarian", "Vegetarian"),
    BREAKFAST("Breakfast", "Breakfast"),
    VEGAN("Vegan", "Vegan"),
    SAVED("Saved", null)
}

sealed interface MealsFeedState {
    data object Loading : MealsFeedState
    data class Success(val meals: List<MealSummary>) : MealsFeedState
    data class Error(val message: String) : MealsFeedState
}

data class NutritionUiState(
    val query: String = "",
    val selectedCategory: NutritionCategory = NutritionCategory.SEAFOOD,
    val feedState: MealsFeedState = MealsFeedState.Loading
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val nutritionRepository: NutritionRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(NutritionCategory.SEAFOOD)
    private val retryCounter = MutableStateFlow(0)

    private val rawFeedFlow = combine(
        searchQuery.debounce(350).distinctUntilChanged(),
        selectedCategory,
        retryCounter
    ) { query, category, _ ->
        Triple(query.trim(), category, Unit)
    }.flatMapLatest { (query, category, _) ->
        if (category == NutritionCategory.SAVED && query.isBlank()) {
            nutritionRepository.observeSavedMeals().map<List<MealSummary>, MealsFeedState> { saved ->
                MealsFeedState.Success(saved)
            }
        } else {
            flow<MealsFeedState> {
                emit(MealsFeedState.Loading)
                val result = if (query.isNotBlank()) {
                    nutritionRepository.searchMeals(query)
                } else {
                    nutritionRepository.getMealsByCategory(category.apiValue ?: "Seafood")
                }
                when (result) {
                    is AppResult.Success -> emit(MealsFeedState.Success(result.data))
                    is AppResult.Error -> emit(MealsFeedState.Error(result.message))
                }
            }
        }
    }

    val uiState: StateFlow<NutritionUiState> = combine(
        searchQuery,
        selectedCategory,
        rawFeedFlow,
        nutritionRepository.observeSavedMealIds()
    ) { query, category, feed, savedIds ->
        val syncedFeed = when (feed) {
            is MealsFeedState.Success -> MealsFeedState.Success(
                feed.meals.map { it.copy(isSaved = it.id in savedIds) }
            )
            else -> feed
        }
        NutritionUiState(
            query = query,
            selectedCategory = category,
            feedState = syncedFeed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NutritionUiState()
    )

    fun onScreenVisible() {
        analyticsTracker.trackScreen("nutrition_discover")
    }

    fun onQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategorySelect(category: NutritionCategory) {
        selectedCategory.value = category
        analyticsTracker.trackEvent("nutrition_category_selected", mapOf("category" to category.label))
    }

    fun retry() {
        retryCounter.value += 1
        analyticsTracker.trackEvent("nutrition_retry")
    }

    fun toggleSaveMeal(meal: MealSummary) {
        viewModelScope.launch {
            nutritionRepository.toggleSaveMeal(meal)
            analyticsTracker.trackEvent(
                if (meal.isSaved) "meal_unsaved" else "meal_saved",
                mapOf("meal_id" to meal.id, "meal_name" to meal.name)
            )
        }
    }
}
