package com.vitalpulse.app.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.repository.HealthRepository
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class AppConfigState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.VI
)

@HiltViewModel
class MainViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
    private val healthRepository: HealthRepository
) : ViewModel() {

    val appConfig: StateFlow<AppConfigState> = userPreferencesRepository.userProfile
        .map { AppConfigState(themeMode = it.themeMode, language = it.language) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppConfigState()
        )

    init {
        viewModelScope.launch {
            healthRepository.ensureSeedDataIfEmpty()
        }
    }
}
