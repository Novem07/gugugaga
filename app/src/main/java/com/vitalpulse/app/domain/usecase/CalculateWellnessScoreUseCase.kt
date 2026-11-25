package com.vitalpulse.app.domain.usecase

import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.model.WellnessLevel
import com.vitalpulse.app.domain.model.WellnessScore
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Pure domain UseCase computing a 0..100 Wellness Readiness Score
 * weighted across hydration (30%), sleep (30%), heart rate (20%), and activity (20%).
 */
class CalculateWellnessScoreUseCase @Inject constructor() {

    operator fun invoke(
        summary: DailyHealthSummary,
        profile: UserProfile
    ): WellnessScore {
        val hydrationRatio = if (profile.waterGoalMl > 0) {
            (summary.totalWaterMl.toDouble() / profile.waterGoalMl).coerceIn(0.0, 1.0)
        } else 0.0
        val hydrationScore = (hydrationRatio * 100).roundToInt()

        val sleepRatio = if (profile.sleepGoalHours > 0.0) {
            (summary.sleepHours / profile.sleepGoalHours).coerceIn(0.0, 1.0)
        } else 0.0
        val sleepScore = (sleepRatio * 100).roundToInt()

        val heartRateScore = when (val bpm = summary.latestHeartRateBpm) {
            null -> 70 // Neutral baseline when not measured yet today
            in 55..75 -> 100
            in 50..85 -> 85
            in 45..95 -> 70
            else -> 45
        }

        val stepsRatio = if (profile.stepsGoal > 0) {
            (summary.totalSteps.toDouble() / profile.stepsGoal).coerceIn(0.0, 1.0)
        } else 0.0
        val activityScore = (stepsRatio * 100).roundToInt()

        val overall = (
            hydrationScore * 0.30 +
                sleepScore * 0.30 +
                heartRateScore * 0.20 +
                activityScore * 0.20
            ).roundToInt().coerceIn(0, 100)

        val level = when {
            overall >= 85 -> WellnessLevel.EXCELLENT
            overall >= 65 -> WellnessLevel.GOOD
            overall >= 45 -> WellnessLevel.MODERATE
            else -> WellnessLevel.NEEDS_ATTENTION
        }

        return WellnessScore(
            overall = overall,
            hydrationScore = hydrationScore,
            sleepScore = sleepScore,
            heartRateScore = heartRateScore,
            activityScore = activityScore,
            level = level
        )
    }
}
