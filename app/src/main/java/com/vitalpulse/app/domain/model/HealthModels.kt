package com.vitalpulse.app.domain.model

import androidx.compose.runtime.Immutable

enum class VitalType(val defaultUnit: String) {
    WATER("ml"),
    HEART_RATE("bpm"),
    SLEEP("giờ"),
    STEPS("bước"),
    MEAL("kcal")
}

@Immutable
data class VitalLog(
    val id: Long = 0L,
    val type: VitalType,
    val value: Double,
    val unit: String = type.defaultUnit,
    val note: String = "",
    val epochDay: Long,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Immutable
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
    POSITIVE, HYDRATION, SLEEP, HEART_RATE, ACTIVITY
}

@Immutable
data class HealthInsight(
    val title: String,
    val message: String,
    val category: InsightCategory
)
