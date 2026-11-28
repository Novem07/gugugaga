package com.gugugaga.app.ui.nutrition

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.common.AppResult
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.MealCategory
import com.gugugaga.app.domain.model.MealItem
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.NutritionRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

sealed interface MealsFeedState {
    data object Loading : MealsFeedState
    @Immutable
    data class Success(val meals: List<MealItem>) : MealsFeedState
    @Immutable
    data class Error(val message: String) : MealsFeedState
}

@Immutable
data class NutritionUiState(
    val query: String = "",
    val selectedCategory: MealCategory = MealCategory.ALL,
    val weightGoal: WeightGoal = WeightGoal.MAINTAIN,
    val feedState: MealsFeedState = MealsFeedState.Loading
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val nutritionRepository: NutritionRepository,
    private val healthRepository: HealthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(MealCategory.ALL)
    private val refreshTrigger = MutableStateFlow(0)

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private val remoteMealsFlow = refreshTrigger.flatMapLatest { count ->
        flow<MealsFeedState> {
            emit(MealsFeedState.Loading)
            when (val result = nutritionRepository.getAllMeals(forceRefresh = count > 0)) {
                is AppResult.Success -> emit(MealsFeedState.Success(result.data))
                is AppResult.Error -> emit(MealsFeedState.Error(result.message))
            }
        }
    }

    private val debouncedQuery = searchQuery.debounce(250).distinctUntilChanged()

    private val filteredFeedFlow = combine(
        remoteMealsFlow,
        nutritionRepository.observeSavedMeals(),
        nutritionRepository.observeSavedMealIds(),
        selectedCategory,
        debouncedQuery
    ) { remoteState, savedMeals, savedIds, category, query ->
        if (category == MealCategory.SAVED) {
            val filteredSaved = filterByQuery(savedMeals, query)
            MealsFeedState.Success(filteredSaved)
        } else {
            when (remoteState) {
                MealsFeedState.Loading -> MealsFeedState.Loading
                is MealsFeedState.Error -> remoteState
                is MealsFeedState.Success -> {
                    val synced = remoteState.meals.map { it.copy(isSaved = it.id in savedIds) }
                    val byCat = if (category == MealCategory.ALL) {
                        synced
                    } else {
                        synced.filter { it.category == category }
                    }
                    MealsFeedState.Success(filterByQuery(byCat, query))
                }
            }
        }
    }

    val uiState: StateFlow<NutritionUiState> = combine(
        searchQuery,
        selectedCategory,
        userPreferencesRepository.userProfile,
        filteredFeedFlow
    ) { query, category, profile, feed ->
        NutritionUiState(
            query = query,
            selectedCategory = category,
            weightGoal = profile.weightGoal,
            feedState = feed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NutritionUiState()
    )

    fun onScreenVisible() {
        analyticsTracker.trackScreen("nutrition_vietnamese")
    }

    fun onQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategorySelect(category: MealCategory) {
        selectedCategory.value = category
        analyticsTracker.trackEvent("nutrition_category_selected", mapOf("category" to category.name))
    }

    fun retry() {
        refreshTrigger.value += 1
        analyticsTracker.trackEvent("nutrition_retry")
    }

    fun toggleSaveMeal(meal: MealItem) {
        viewModelScope.launch {
            nutritionRepository.toggleSaveMeal(meal)
            analyticsTracker.trackEvent(
                if (meal.isSaved) "meal_unsaved" else "meal_saved",
                mapOf("meal_id" to meal.id)
            )
        }
    }

    fun quickLogMeal(meal: MealItem) {
        viewModelScope.launch {
            val lang = userPreferencesRepository.userProfile.first().language
            val defaultSlot = when (meal.category) {
                MealCategory.BREAKFAST -> MealSlot.BREAKFAST
                MealCategory.LIGHT, MealCategory.DRINK -> MealSlot.SNACK
                else -> MealSlot.LUNCH
            }
            val mealName = meal.name(lang)
            healthRepository.addVitalLog(
                VitalLog(
                    type = VitalType.MEAL,
                    value = meal.calories.toDouble(),
                    unit = "kcal",
                    note = mealName,
                    epochDay = DateUtils.todayEpochDay(),
                    proteinG = meal.proteinG,
                    carbsG = meal.carbsG,
                    fatG = meal.fatG,
                    mealSlot = defaultSlot
                )
            )
            analyticsTracker.trackEvent("meal_quick_logged", mapOf("meal_id" to meal.id))
            _messages.send(
                if (lang == AppLanguage.VI) "Đã ghi $mealName (+${meal.calories} kcal)"
                else "Logged $mealName (+${meal.calories} kcal)"
            )
        }
    }

    private fun filterByQuery(meals: List<MealItem>, rawQuery: String): List<MealItem> {
        val needle = normalizeText(rawQuery)
        if (needle.isBlank()) return meals
        return meals.filter { meal ->
            normalizeText(meal.nameVi).contains(needle) ||
                normalizeText(meal.nameEn).contains(needle) ||
                normalizeText(meal.tagVi).contains(needle) ||
                normalizeText(meal.tagEn).contains(needle) ||
                normalizeText(meal.regionVi).contains(needle)
        }
    }

    private fun normalizeText(input: String): String {
        val normalized = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return normalized
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("đ", "d")
    }
}
