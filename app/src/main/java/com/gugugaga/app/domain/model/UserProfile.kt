package com.gugugaga.app.domain.model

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

enum class Gender {
    MALE, FEMALE
}

enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHT(1.375),
    MODERATE(1.55),
    ACTIVE(1.725)
}

enum class WeightGoal {
    LOSE, MAINTAIN, GAIN
}

@Immutable
data class UserProfile(
    val displayName: String = "Bạn",
    val waterGoalMl: Int = 2200,
    val sleepGoalHours: Double = 8.0,
    val stepsGoal: Int = 8000,
    val heightCm: Double = 170.0,
    val weightKg: Double = 63.0,
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val weightGoal: WeightGoal = WeightGoal.MAINTAIN,
    val targetWeightKg: Double = 63.0,
    val weeklyRateKg: Double = 0.5,
    val customCalorieGoal: Int? = null,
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
