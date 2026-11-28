package com.gugugaga.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.domain.model.ActivityLevel
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.repository.UserPreferencesRepository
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

    private val safeData: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    override val userProfile: Flow<UserProfile> = safeData.map { prefs ->
        val weightKg = prefs[KEY_WEIGHT_KG] ?: 63.0
        val customCal = prefs[KEY_CUSTOM_CALORIE_GOAL]?.takeIf { it > 0 }
        UserProfile(
            displayName = prefs[KEY_DISPLAY_NAME] ?: "Bạn",
            waterGoalMl = prefs[KEY_WATER_GOAL] ?: 2200,
            sleepGoalHours = prefs[KEY_SLEEP_GOAL] ?: 8.0,
            stepsGoal = prefs[KEY_STEPS_GOAL] ?: 8000,
            heightCm = prefs[KEY_HEIGHT_CM] ?: 170.0,
            weightKg = weightKg,
            age = prefs[KEY_AGE] ?: 25,
            gender = prefs[KEY_GENDER]
                ?.let { runCatching { Gender.valueOf(it) }.getOrNull() }
                ?: Gender.MALE,
            activityLevel = prefs[KEY_ACTIVITY_LEVEL]
                ?.let { runCatching { ActivityLevel.valueOf(it) }.getOrNull() }
                ?: ActivityLevel.MODERATE,
            weightGoal = prefs[KEY_WEIGHT_GOAL]
                ?.let { runCatching { WeightGoal.valueOf(it) }.getOrNull() }
                ?: WeightGoal.MAINTAIN,
            targetWeightKg = prefs[KEY_TARGET_WEIGHT_KG] ?: weightKg,
            weeklyRateKg = prefs[KEY_WEEKLY_RATE_KG] ?: 0.5,
            customCalorieGoal = customCal,
            themeMode = prefs[KEY_THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            language = prefs[KEY_LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.VI
        )
    }

    override val activeSleepStartMillis: Flow<Long?> = safeData.map { prefs ->
        val raw = prefs[KEY_SLEEP_START_MILLIS] ?: 0L
        if (raw > 0L) raw else null
    }

    override val todaySensorSteps: Flow<Int> = safeData.map { prefs ->
        val storedDay = prefs[KEY_STEP_EPOCH_DAY] ?: -1L
        if (storedDay == DateUtils.todayEpochDay()) {
            prefs[KEY_TODAY_SENSOR_STEPS] ?: 0
        } else {
            0
        }
    }

    override suspend fun updateProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_DISPLAY_NAME] = profile.displayName.trim().ifBlank { "Bạn" }
            prefs[KEY_WATER_GOAL] = profile.waterGoalMl.coerceIn(500, 6000)
            prefs[KEY_SLEEP_GOAL] = profile.sleepGoalHours.coerceIn(4.0, 12.0)
            prefs[KEY_STEPS_GOAL] = profile.stepsGoal.coerceIn(1000, 30000)
            prefs[KEY_HEIGHT_CM] = profile.heightCm.coerceIn(100.0, 240.0)
            prefs[KEY_WEIGHT_KG] = profile.weightKg.coerceIn(30.0, 250.0)
            prefs[KEY_AGE] = profile.age.coerceIn(13, 100)
            prefs[KEY_GENDER] = profile.gender.name
            prefs[KEY_ACTIVITY_LEVEL] = profile.activityLevel.name
            prefs[KEY_WEIGHT_GOAL] = profile.weightGoal.name
            prefs[KEY_TARGET_WEIGHT_KG] = profile.targetWeightKg.coerceIn(30.0, 250.0)
            prefs[KEY_WEEKLY_RATE_KG] = profile.weeklyRateKg.coerceIn(0.25, 1.0)
            val customCal = profile.customCalorieGoal
            if (customCal != null && customCal in 1000..5500) {
                prefs[KEY_CUSTOM_CALORIE_GOAL] = customCal
            } else {
                prefs.remove(KEY_CUSTOM_CALORIE_GOAL)
            }
            prefs[KEY_THEME_MODE] = profile.themeMode.name
            prefs[KEY_LANGUAGE] = profile.language.name
        }
    }

    override suspend fun updateWeightGoal(goal: WeightGoal) {
        dataStore.edit { prefs -> prefs[KEY_WEIGHT_GOAL] = goal.name }
    }

    override suspend fun updateCurrentWeight(weightKg: Double) {
        dataStore.edit { prefs -> prefs[KEY_WEIGHT_KG] = weightKg.coerceIn(30.0, 250.0) }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs -> prefs[KEY_THEME_MODE] = themeMode.name }
    }

    override suspend fun updateLanguage(language: AppLanguage) {
        dataStore.edit { prefs -> prefs[KEY_LANGUAGE] = language.name }
    }

    override suspend fun startSleepSession(startMillis: Long) {
        dataStore.edit { prefs -> prefs[KEY_SLEEP_START_MILLIS] = startMillis }
    }

    override suspend fun clearSleepSession() {
        dataStore.edit { prefs -> prefs.remove(KEY_SLEEP_START_MILLIS) }
    }

    override suspend fun recordHardwareStepCounter(totalSinceBoot: Int, todayEpochDay: Long) {
        dataStore.edit { prefs ->
            val storedDay = prefs[KEY_STEP_EPOCH_DAY] ?: -1L
            val baseline = prefs[KEY_STEP_BASELINE] ?: -1
            val currentToday = if (storedDay == todayEpochDay) (prefs[KEY_TODAY_SENSOR_STEPS] ?: 0) else 0

            when {
                storedDay != todayEpochDay || baseline < 0 -> {
                    prefs[KEY_STEP_EPOCH_DAY] = todayEpochDay
                    prefs[KEY_STEP_BASELINE] = totalSinceBoot
                    prefs[KEY_TODAY_SENSOR_STEPS] = 0
                }
                totalSinceBoot < baseline -> {
                    prefs[KEY_STEP_BASELINE] = 0
                    prefs[KEY_TODAY_SENSOR_STEPS] = currentToday + totalSinceBoot
                }
                else -> {
                    val delta = (totalSinceBoot - baseline).coerceAtLeast(0)
                    prefs[KEY_TODAY_SENSOR_STEPS] = maxOf(currentToday, delta)
                }
            }
        }
    }

    override suspend fun incrementHardwareStepDetector(delta: Int, todayEpochDay: Long) {
        if (delta <= 0) return
        dataStore.edit { prefs ->
            val storedDay = prefs[KEY_STEP_EPOCH_DAY] ?: -1L
            val current = if (storedDay == todayEpochDay) (prefs[KEY_TODAY_SENSOR_STEPS] ?: 0) else 0
            prefs[KEY_STEP_EPOCH_DAY] = todayEpochDay
            prefs[KEY_TODAY_SENSOR_STEPS] = current + delta
        }
    }

    private companion object {
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_WATER_GOAL = intPreferencesKey("water_goal_ml")
        val KEY_SLEEP_GOAL = doublePreferencesKey("sleep_goal_hours")
        val KEY_STEPS_GOAL = intPreferencesKey("steps_goal")
        val KEY_HEIGHT_CM = doublePreferencesKey("height_cm")
        val KEY_WEIGHT_KG = doublePreferencesKey("weight_kg")
        val KEY_AGE = intPreferencesKey("age")
        val KEY_GENDER = stringPreferencesKey("gender")
        val KEY_ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
        val KEY_WEIGHT_GOAL = stringPreferencesKey("weight_goal")
        val KEY_TARGET_WEIGHT_KG = doublePreferencesKey("target_weight_kg")
        val KEY_WEEKLY_RATE_KG = doublePreferencesKey("weekly_rate_kg")
        val KEY_CUSTOM_CALORIE_GOAL = intPreferencesKey("custom_calorie_goal")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_LANGUAGE = stringPreferencesKey("app_language")
        val KEY_SLEEP_START_MILLIS = longPreferencesKey("sleep_start_millis")
        val KEY_STEP_EPOCH_DAY = longPreferencesKey("step_epoch_day")
        val KEY_STEP_BASELINE = intPreferencesKey("step_baseline_sensor")
        val KEY_TODAY_SENSOR_STEPS = intPreferencesKey("today_sensor_steps")
    }
}
