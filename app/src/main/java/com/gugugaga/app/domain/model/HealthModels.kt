package com.gugugaga.app.domain.model

import androidx.compose.runtime.Immutable

enum class VitalType(val defaultUnit: String) {
    WATER("ml"),
    HEART_RATE("bpm"),
    SLEEP("giờ"),
    STEPS("bước"),
    MEAL("kcal"),
    EXERCISE("kcal"),
    WEIGHT("kg")
}

enum class MealSlot {
    BREAKFAST, LUNCH, DINNER, SNACK
}

@Immutable
data class VitalLog(
    val id: Long = 0L,
    val type: VitalType,
    val value: Double,
    val unit: String = type.defaultUnit,
    val note: String = "",
    val epochDay: Long,
    val timestampMillis: Long = System.currentTimeMillis(),
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val mealSlot: MealSlot? = null
)

@Immutable
data class DailyHealthSummary(
    val epochDay: Long,
    val totalWaterMl: Int = 0,
    val latestHeartRateBpm: Int? = null,
    val avgHeartRateBpm: Int? = null,
    val sleepHours: Double = 0.0,
    val totalSteps: Int = 0,
    val totalCaloriesLogged: Int = 0,
    val totalCaloriesBurned: Int = 0,
    val totalProteinG: Int = 0,
    val totalCarbsG: Int = 0,
    val totalFatG: Int = 0,
    val latestWeightKg: Double? = null
) {
    val netCalories: Int
        get() = totalCaloriesLogged - totalCaloriesBurned
}

enum class WellnessLevel {
    EXCELLENT, GOOD, MODERATE, NEEDS_ATTENTION
}

@Immutable
data class WellnessScore(
    val overall: Int,
    val hydrationScore: Int,
    val sleepScore: Int,
    val heartRateScore: Int,
    val activityScore: Int,
    val level: WellnessLevel
)

enum class InsightCategory {
    POSITIVE, HYDRATION, SLEEP, HEART_RATE, ACTIVITY, CALORIES
}

@Immutable
data class HealthInsight(
    val title: String,
    val message: String,
    val category: InsightCategory
)

enum class CalorieStatus {
    UNDER_TARGET, ON_TRACK, OVER_TARGET
}

@Immutable
data class CaloriePlan(
    val bmr: Int,
    val tdee: Int,
    val dailyCalorieGoal: Int,
    val calorieDeltaFromTdee: Int,
    val proteinGoalG: Int,
    val carbsGoalG: Int,
    val fatGoalG: Int,
    val estimatedWeeksToGoal: Int?
)

@Immutable
data class CalorieDayProgress(
    val plan: CaloriePlan,
    val consumedKcal: Int,
    val burnedKcal: Int,
    val netKcal: Int,
    val remainingKcal: Int,
    val progressFraction: Float,
    val status: CalorieStatus,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)
