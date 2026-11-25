package com.vitalpulse.app.domain.usecase

import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.HealthInsight
import com.vitalpulse.app.domain.model.InsightCategory
import com.vitalpulse.app.domain.model.UserProfile
import javax.inject.Inject

/**
 * Generates contextual wellness guidance based on today's vitals and user targets.
 */
class GenerateHealthInsightUseCase @Inject constructor() {

    operator fun invoke(
        today: DailyHealthSummary,
        profile: UserProfile
    ): HealthInsight {
        val bpm = today.latestHeartRateBpm
        val waterRemaining = (profile.waterGoalMl - today.totalWaterMl).coerceAtLeast(0)
        val waterPct = if (profile.waterGoalMl > 0) {
            (today.totalWaterMl * 100) / profile.waterGoalMl
        } else 0

        return when {
            bpm != null && bpm > 95 -> HealthInsight(
                title = "Elevated Resting Heart Rate",
                message = "Your latest reading is $bpm bpm. Take 5 minutes for deep box-breathing (4-4-4-4) and hydrate.",
                category = InsightCategory.HEART_RATE
            )

            today.sleepHours in 0.1..5.9 -> HealthInsight(
                title = "Prioritize Recovery Tonight",
                message = "You logged ${"%.1f".format(today.sleepHours)} hrs of sleep vs your ${"%.1f".format(profile.sleepGoalHours)} hr goal. Aim to wind down 30 minutes earlier.",
                category = InsightCategory.SLEEP
            )

            waterPct < 50 -> HealthInsight(
                title = "Boost Your Hydration",
                message = "You're $waterRemaining ml away from today's ${profile.waterGoalMl} ml target. Drinking a 250 ml glass now helps sustain focus.",
                category = InsightCategory.HYDRATION
            )

            today.totalSteps < (profile.stepsGoal * 0.5).toInt() -> HealthInsight(
                title = "Time for a Quick Walk",
                message = "You're at ${today.totalSteps} / ${profile.stepsGoal} steps. A brisk 15-minute walk adds ~1,500 steps and lifts energy.",
                category = InsightCategory.ACTIVITY
            )

            else -> HealthInsight(
                title = "Strong Wellness Momentum",
                message = "Great balance across hydration ($waterPct%), sleep, and activity today. Keep up the consistent streak!",
                category = InsightCategory.POSITIVE
            )
        }
    }
}
