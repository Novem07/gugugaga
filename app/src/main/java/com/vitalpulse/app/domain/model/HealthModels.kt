package com.vitalpulse.app.domain.model

enum class VitalType(val defaultUnit: String) {
    WATER("ml"),
    HEART_RATE("bpm"),
    SLEEP("hrs"),
    STEPS("steps"),
    MEAL("kcal")
}

data class VitalLog(
    val id: Long = 0L,
    val type: VitalType,
    val value: Double,
    val unit: String = type.defaultUnit,
    val note: String = "",
    val epochDay: Long,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class DailyHealthSummary(
    val epochDay: Long,
    val totalWaterMl: Int = 0,
    val latestHeartRateBpm: Int? = null,
    val avgHeartRateBpm: Int? = null,
    val sleepHours: Double = 0.0,
    val totalSteps: Int = 0,
    val totalCaloriesLogged: Int = 0
)

enum class WellnessLevel {
    EXCELLENT, GOOD, MODERATE, NEEDS_ATTENTION
}

data class WellnessScore(
    val overall: Int,
    val hydrationScore: Int,
    val sleepScore: Int,
    val heartRateScore: Int,
    val activityScore: Int,
    val level: WellnessLevel
)

enum class InsightCategory {
    POSITIVE, HYDRATION, SLEEP, HEART_RATE, ACTIVITY
}

data class HealthInsight(
    val title: String,
    val message: String,
    val category: InsightCategory
)
