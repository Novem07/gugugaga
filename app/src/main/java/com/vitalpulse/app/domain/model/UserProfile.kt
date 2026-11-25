package com.vitalpulse.app.domain.model

import androidx.compose.runtime.Immutable
import kotlin.math.pow
import kotlin.math.roundToInt

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AppLanguage(val code: String) {
    VI("vi"),
    EN("en")
}

enum class BmiCategory {
    UNDERWEIGHT, NORMAL, OVERWEIGHT, OBESE
}

@Immutable
data class UserProfile(
    val displayName: String = "Bạn",
    val waterGoalMl: Int = 2200,
    val sleepGoalHours: Double = 8.0,
    val stepsGoal: Int = 8000,
    val heightCm: Double = 170.0,
    val weightKg: Double = 63.0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.VI
) {
    val bmi: Double
        get() {
            if (heightCm <= 0.0 || weightKg <= 0.0) return 0.0
            val meters = heightCm / 100.0
            return ((weightKg / meters.pow(2)) * 10.0).roundToInt() / 10.0
        }

    val bmiCategory: BmiCategory
        get() = when {
            bmi < 18.5 -> BmiCategory.UNDERWEIGHT
            bmi < 25.0 -> BmiCategory.NORMAL
            bmi < 30.0 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }
}
