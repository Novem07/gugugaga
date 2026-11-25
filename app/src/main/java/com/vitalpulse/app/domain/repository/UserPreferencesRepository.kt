package com.vitalpulse.app.domain.repository

import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userProfile: Flow<UserProfile>
    suspend fun updateProfile(profile: UserProfile)
    suspend fun updateThemeMode(themeMode: ThemeMode)
}
