package com.gugugaga.app.domain.usecase

import com.gugugaga.app.domain.model.CalorieDayProgress
import com.gugugaga.app.domain.model.CaloriePlan
import com.gugugaga.app.domain.model.CalorieStatus
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.WeightGoal
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Pure domain UseCase computing BMR (Mifflin-St Jeor), TDEE, daily calorie target,
 * macro split, and daily weight-control progress for Lose / Maintain / Gain goals.
 */
class CalculateCaloriePlanUseCase @Inject constructor() {

    fun computePlan(profile: UserProfile): CaloriePlan {
        val safeWeight = profile.weightKg.coerceIn(30.0, 250.0)
        val safeHeight = profile.heightCm.coerceIn(100.0, 240.0)
        val safeAge = profile.age.coerceIn(13, 100)

        val genderOffset = if (profile.gender == Gender.MALE) 5.0 else -161.0
        val bmr = (10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge + genderOffset)
            .roundToInt()
            .coerceAtLeast(1000)

        val tdee = (bmr * profile.activityLevel.multiplier).roundToInt()
        val safeRate = profile.weeklyRateKg.coerceIn(0.25, 1.0)
        // ~7,700 kcal per kg of body weight change
        val dailyDelta = ((safeRate * 7700.0) / 7.0).roundToInt()

        val recommended = when (profile.weightGoal) {
            WeightGoal.LOSE -> (tdee - dailyDelta).coerceAtLeast(1200)
            WeightGoal.MAINTAIN -> tdee
            WeightGoal.GAIN -> (tdee + dailyDelta).coerceAtMost(4500)
        }

        val effectiveGoal = profile.customCalorieGoal?.coerceIn(1000, 5500) ?: recommended
        val actualDelta = effectiveGoal - tdee

        val (proteinRatio, carbsRatio, fatRatio) = when (profile.weightGoal) {
            WeightGoal.LOSE -> Triple(0.30, 0.40, 0.30)
            WeightGoal.MAINTAIN -> Triple(0.25, 0.45, 0.30)
            WeightGoal.GAIN -> Triple(0.25, 0.50, 0.25)
        }

        val proteinGoalG = ((effectiveGoal * proteinRatio) / 4.0).roundToInt()
        val carbsGoalG = ((effectiveGoal * carbsRatio) / 4.0).roundToInt()
        val fatGoalG = ((effectiveGoal * fatRatio) / 9.0).roundToInt()

        val estimatedWeeks = when (profile.weightGoal) {
            WeightGoal.MAINTAIN -> null
            WeightGoal.LOSE -> {
                val diff = safeWeight - profile.targetWeightKg
                if (diff > 0.1) ceil(diff / safeRate).toInt() else 0
            }
            WeightGoal.GAIN -> {
                val diff = profile.targetWeightKg - safeWeight
                if (diff > 0.1) ceil(diff / safeRate).toInt() else 0
            }
        }

        return CaloriePlan(
            bmr = bmr,
            tdee = tdee,
            dailyCalorieGoal = effectiveGoal,
            calorieDeltaFromTdee = actualDelta,
            proteinGoalG = proteinGoalG,
            carbsGoalG = carbsGoalG,
            fatGoalG = fatGoalG,
            estimatedWeeksToGoal = estimatedWeeks
        )
    }

    fun evaluateDay(
        summary: DailyHealthSummary,
        profile: UserProfile
    ): CalorieDayProgress {
        val plan = computePlan(profile)
        val consumed = summary.totalCaloriesLogged
        val burned = summary.totalCaloriesBurned
        val net = consumed - burned
        val remaining = plan.dailyCalorieGoal - net
        val progress = if (plan.dailyCalorieGoal > 0) {
            (net.toFloat() / plan.dailyCalorieGoal.toFloat()).coerceIn(0f, 1.5f)
        } else 0f

        val status = when (profile.weightGoal) {
            WeightGoal.LOSE -> when {
                net > plan.dailyCalorieGoal + 100 -> CalorieStatus.OVER_TARGET
                net >= plan.dailyCalorieGoal - 350 -> CalorieStatus.ON_TRACK
                else -> CalorieStatus.UNDER_TARGET
            }
            WeightGoal.GAIN -> when {
                net < plan.dailyCalorieGoal - 100 -> CalorieStatus.UNDER_TARGET
                net <= plan.dailyCalorieGoal + 350 -> CalorieStatus.ON_TRACK
                else -> CalorieStatus.OVER_TARGET
            }
            WeightGoal.MAINTAIN -> when {
                abs(net - plan.dailyCalorieGoal) <= 200 -> CalorieStatus.ON_TRACK
                net < plan.dailyCalorieGoal -> CalorieStatus.UNDER_TARGET
                else -> CalorieStatus.OVER_TARGET
            }
        }

        return CalorieDayProgress(
            plan = plan,
            consumedKcal = consumed,
            burnedKcal = burned,
            netKcal = net,
            remainingKcal = remaining,
            progressFraction = progress,
            status = status,
            proteinG = summary.totalProteinG,
            carbsG = summary.totalCarbsG,
            fatG = summary.totalFatG
        )
    }
}
