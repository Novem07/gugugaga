package com.vitalpulse.app.domain.model

import kotlin.math.pow
import kotlin.math.roundToInt

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class BmiCategory(val label: String) {
    UNDERWEIGHT("Underweight"),
    NORMAL("Healthy"),
    OVERWEIGHT("Overweight"),
    OBESE("Obese")
}

data class UserProfile(
    val displayName: String = "Alex",
    val waterGoalMl: Int = 2200,
    val sleepGoalHours: Double = 8.0,
    val stepsGoal: Int = 8000,
    val heightCm: Double = 172.0,
    val weightKg: Double = 65.0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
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
