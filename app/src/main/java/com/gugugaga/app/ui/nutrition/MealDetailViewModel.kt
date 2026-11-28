package com.gugugaga.app.ui.nutrition

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.common.AppResult
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.MealItem
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.NutritionRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import com.gugugaga.app.ui.navigation.MealDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

sealed interface MealDetailUiState {
    data object Loading : MealDetailUiState
    @Immutable
    data class Success(val meal: MealItem) : MealDetailUiState
    @Immutable
    data class Error(val message: String) : MealDetailUiState
}

@HiltViewModel
class MealDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val nutritionRepository: NutritionRepository,
    private val healthRepository: HealthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val mealId: String = savedStateHandle.toRoute<MealDetailRoute>().mealId
    private val rawState = MutableStateFlow<MealDetailUiState>(MealDetailUiState.Loading)

    private val _snackbarMessages = Channel<String>(Channel.BUFFERED)
    val snackbarMessages = _snackbarMessages.receiveAsFlow()

    val uiState: StateFlow<MealDetailUiState> = combine(
        rawState,
        nutritionRepository.observeSavedMealIds()
    ) { state, savedIds ->
        when (state) {
            is MealDetailUiState.Success -> MealDetailUiState.Success(
                state.meal.copy(isSaved = state.meal.id in savedIds)
            )
            else -> state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MealDetailUiState.Loading
    )

    init {
        analyticsTracker.trackScreen("meal_detail")
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            rawState.value = MealDetailUiState.Loading
            when (val result = nutritionRepository.getMealById(mealId)) {
                is AppResult.Success -> rawState.value = MealDetailUiState.Success(result.data)
                is AppResult.Error -> rawState.value = MealDetailUiState.Error(result.message)
            }
        }
    }

    fun toggleBookmark() {
        val meal = (uiState.value as? MealDetailUiState.Success)?.meal ?: return
        viewModelScope.launch {
            val lang = userPreferencesRepository.userProfile.first().language
            nutritionRepository.toggleSaveMeal(meal)
            _snackbarMessages.send(
                if (lang == AppLanguage.VI) {
                    if (meal.isSaved) "Đã bỏ khỏi danh sách lưu" else "Đã lưu món ăn để xem ngoại tuyến"
                } else {
                    if (meal.isSaved) "Removed from saved dishes" else "Saved for offline reference"
                }
            )
        }
    }

    fun logMealToToday(
        mealSlot: MealSlot = MealSlot.LUNCH,
        servings: Double = 1.0
    ) {
        val meal = (uiState.value as? MealDetailUiState.Success)?.meal ?: return
        val factor = servings.coerceIn(0.5, 3.0)
        val totalCalories = (meal.calories * factor).roundToInt()
        val totalProtein = (meal.proteinG * factor).roundToInt()
        val totalCarbs = (meal.carbsG * factor).roundToInt()
        val totalFat = (meal.fatG * factor).roundToInt()

        viewModelScope.launch {
            val lang = userPreferencesRepository.userProfile.first().language
            val mealName = meal.name(lang)
            val servingTag = if (factor != 1.0) " (${factor}x)" else ""
            healthRepository.addVitalLog(
                VitalLog(
                    type = VitalType.MEAL,
                    value = totalCalories.toDouble(),
                    unit = "kcal",
                    note = "$mealName$servingTag",
                    epochDay = DateUtils.todayEpochDay(),
                    proteinG = totalProtein,
                    carbsG = totalCarbs,
                    fatG = totalFat,
                    mealSlot = mealSlot
                )
            )
            analyticsTracker.trackEvent(
                "meal_logged_to_vitals",
                mapOf("meal_id" to meal.id, "slot" to mealSlot.name, "servings" to factor.toString())
            )
            _snackbarMessages.send(
                if (lang == AppLanguage.VI) {
                    "Đã ghi $mealName$servingTag ($totalCalories kcal) vào nhật ký hôm nay"
                } else {
                    "Logged $mealName$servingTag ($totalCalories kcal) to Today"
                }
            )
        }
    }
}
