package com.gugugaga.app.domain.repository

import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.WeightGoal
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userProfile: Flow<UserProfile>
    val activeSleepStartMillis: Flow<Long?>
    val todaySensorSteps: Flow<Int>

    suspend fun updateProfile(profile: UserProfile)
    suspend fun updateWeightGoal(goal: WeightGoal)
    suspend fun updateCurrentWeight(weightKg: Double)
    suspend fun updateThemeMode(themeMode: ThemeMode)
    suspend fun updateLanguage(language: AppLanguage)

    suspend fun startSleepSession(startMillis: Long)
    suspend fun clearSleepSession()

    suspend fun recordHardwareStepCounter(totalSinceBoot: Int, todayEpochDay: Long)
    suspend fun incrementHardwareStepDetector(delta: Int, todayEpochDay: Long)
}
