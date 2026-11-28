package com.gugugaga.app.ui.profile

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gugugaga.app.core.analytics.AnalyticsEvent
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.CaloriePlan
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import com.gugugaga.app.domain.usecase.CalculateCaloriePlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val activeRemindersCount: Int = 0,
    val recentAnalyticsEvents: List<AnalyticsEvent> = emptyList()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val reminderRepository: ReminderRepository,
    private val calculateCaloriePlan: CalculateCaloriePlanUseCase,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _snackbarMessages = Channel<String>(Channel.BUFFERED)
    val snackbarMessages = _snackbarMessages.receiveAsFlow()

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.userProfile,
        reminderRepository.observeReminders(),
        analyticsTracker.recentEvents
    ) { profile, reminders, events ->
        ProfileUiState(
            profile = profile,
            activeRemindersCount = reminders.count { it.isEnabled },
            recentAnalyticsEvents = events
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun previewCaloriePlan(profile: UserProfile): CaloriePlan =
        calculateCaloriePlan.computePlan(profile)

    fun onScreenVisible() {
        analyticsTracker.trackScreen("profile_settings")
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.updateThemeMode(mode)
            analyticsTracker.trackEvent("theme_changed", mapOf("mode" to mode.name))
        }
    }

    fun updateLanguage(language: AppLanguage) {
        val currentGoal = uiState.value.profile.weightGoal
        viewModelScope.launch {
            userPreferencesRepository.updateLanguage(language)
            reminderRepository.rescheduleAllEnabled(currentGoal, language)
            analyticsTracker.trackEvent("language_changed", mapOf("lang" to language.code))
        }
    }

    fun saveProfile(updated: UserProfile) {
        viewModelScope.launch {
            userPreferencesRepository.updateProfile(updated)
            reminderRepository.rescheduleAllEnabled(updated.weightGoal, updated.language)
            analyticsTracker.trackEvent(
                "profile_updated",
                mapOf(
                    "weight_goal" to updated.weightGoal.name,
                    "target_weight" to updated.targetWeightKg.toString(),
                    "water_goal" to updated.waterGoalMl.toString(),
                    "sleep_goal" to updated.sleepGoalHours.toString(),
                    "steps_goal" to updated.stepsGoal.toString()
                )
            )
            _snackbarMessages.send(
                if (updated.language == AppLanguage.VI) "Đã lưu hồ sơ & kế hoạch cân nặng"
                else "Profile & weight plan saved"
            )
        }
    }
}
