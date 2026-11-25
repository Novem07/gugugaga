package com.vitalpulse.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.core.analytics.AnalyticsEvent
import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val recentAnalyticsEvents: List<AnalyticsEvent> = emptyList()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _snackbarMessages = Channel<String>(Channel.BUFFERED)
    val snackbarMessages = _snackbarMessages.receiveAsFlow()

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.userProfile,
        analyticsTracker.recentEvents
    ) { profile, events ->
        ProfileUiState(profile = profile, recentAnalyticsEvents = events)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun onScreenVisible() {
        analyticsTracker.trackScreen("profile_goals")
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.updateThemeMode(mode)
            analyticsTracker.trackEvent("theme_changed", mapOf("mode" to mode.name))
        }
    }

    fun saveProfile(updated: UserProfile) {
        viewModelScope.launch {
            userPreferencesRepository.updateProfile(updated)
            analyticsTracker.trackEvent(
                "profile_updated",
                mapOf(
                    "water_goal" to updated.waterGoalMl.toString(),
                    "sleep_goal" to updated.sleepGoalHours.toString(),
                    "steps_goal" to updated.stepsGoal.toString()
                )
            )
            _snackbarMessages.send("Profile & health goals saved")
        }
    }
}
