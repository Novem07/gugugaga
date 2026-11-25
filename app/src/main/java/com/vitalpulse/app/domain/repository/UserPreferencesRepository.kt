package com.vitalpulse.app.domain.repository

import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userProfile: Flow<UserProfile>
    val activeSleepStartMillis: Flow<Long?>
    val todaySensorSteps: Flow<Int>

    suspend fun updateProfile(profile: UserProfile)
    suspend fun updateThemeMode(themeMode: ThemeMode)
    suspend fun updateLanguage(language: AppLanguage)

    suspend fun startSleepSession(startMillis: Long)
    suspend fun clearSleepSession()

    suspend fun recordHardwareStepCounter(totalSinceBoot: Int, todayEpochDay: Long)
    suspend fun incrementHardwareStepDetector(delta: Int, todayEpochDay: Long)
}
