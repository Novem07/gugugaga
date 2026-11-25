package com.vitalpulse.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    override val userProfile: Flow<UserProfile> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserProfile(
                displayName = prefs[KEY_DISPLAY_NAME] ?: "Alex",
                waterGoalMl = prefs[KEY_WATER_GOAL] ?: 2200,
                sleepGoalHours = prefs[KEY_SLEEP_GOAL] ?: 8.0,
                stepsGoal = prefs[KEY_STEPS_GOAL] ?: 8000,
                heightCm = prefs[KEY_HEIGHT_CM] ?: 172.0,
                weightKg = prefs[KEY_WEIGHT_KG] ?: 65.0,
                themeMode = prefs[KEY_THEME_MODE]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM
            )
        }

    override suspend fun updateProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_DISPLAY_NAME] = profile.displayName.trim().ifBlank { "Alex" }
            prefs[KEY_WATER_GOAL] = profile.waterGoalMl.coerceIn(500, 6000)
            prefs[KEY_SLEEP_GOAL] = profile.sleepGoalHours.coerceIn(4.0, 12.0)
            prefs[KEY_STEPS_GOAL] = profile.stepsGoal.coerceIn(1000, 30000)
            prefs[KEY_HEIGHT_CM] = profile.heightCm.coerceIn(100.0, 240.0)
            prefs[KEY_WEIGHT_KG] = profile.weightKg.coerceIn(30.0, 250.0)
            prefs[KEY_THEME_MODE] = profile.themeMode.name
        }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = themeMode.name
        }
    }

    private companion object {
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_WATER_GOAL = intPreferencesKey("water_goal_ml")
        val KEY_SLEEP_GOAL = doublePreferencesKey("sleep_goal_hours")
        val KEY_STEPS_GOAL = intPreferencesKey("steps_goal")
        val KEY_HEIGHT_CM = doublePreferencesKey("height_cm")
        val KEY_WEIGHT_KG = doublePreferencesKey("weight_kg")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
