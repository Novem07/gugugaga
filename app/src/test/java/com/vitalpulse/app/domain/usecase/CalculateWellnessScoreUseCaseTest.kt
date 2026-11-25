package com.vitalpulse.app.domain.usecase

import com.vitalpulse.app.domain.model.BmiCategory
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.UserProfile
import com.vitalpulse.app.domain.model.WellnessLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateWellnessScoreUseCaseTest {

    private val useCase = CalculateWellnessScoreUseCase()

    @Test
    fun `perfect daily vitals yield 100 and EXCELLENT level`() {
        val profile = UserProfile(waterGoalMl = 2000, sleepGoalHours = 8.0, stepsGoal = 8000)
        val summary = DailyHealthSummary(
            epochDay = 20000L,
            totalWaterMl = 2200,
            latestHeartRateBpm = 68,
            sleepHours = 8.0,
            totalSteps = 9000
        )

        val score = useCase(summary, profile)

        assertEquals(100, score.overall)
        assertEquals(100, score.hydrationScore)
        assertEquals(100, score.sleepScore)
        assertEquals(100, score.heartRateScore)
        assertEquals(100, score.activityScore)
        assertEquals(WellnessLevel.EXCELLENT, score.level)
    }

    @Test
    fun `empty daily summary returns baseline score and NEEDS_ATTENTION`() {
        val profile = UserProfile(waterGoalMl = 2000, sleepGoalHours = 8.0, stepsGoal = 8000)
        val summary = DailyHealthSummary(epochDay = 20000L)

        val score = useCase(summary, profile)

        assertEquals(14, score.overall)
        assertEquals(70, score.heartRateScore)
        assertEquals(WellnessLevel.NEEDS_ATTENTION, score.level)
    }

    @Test
    fun `elevated heart rate reduces heart rate component score`() {
        val profile = UserProfile(waterGoalMl = 2000, sleepGoalHours = 8.0, stepsGoal = 8000)
        val summary = DailyHealthSummary(
            epochDay = 20000L,
            totalWaterMl = 2000,
            latestHeartRateBpm = 110,
            sleepHours = 8.0,
            totalSteps = 8000
        )

        val score = useCase(summary, profile)

        assertEquals(45, score.heartRateScore)
        assertEquals(89, score.overall)
    }

    @Test
    fun `user profile calculates BMI and category accurately`() {
        val healthy = UserProfile(heightCm = 175.0, weightKg = 68.0)
        assertEquals(22.2, healthy.bmi, 0.05)
        assertEquals(BmiCategory.NORMAL, healthy.bmiCategory)

        val overweight = UserProfile(heightCm = 170.0, weightKg = 80.0)
        assertEquals(27.7, overweight.bmi, 0.05)
        assertEquals(BmiCategory.OVERWEIGHT, overweight.bmiCategory)
    }
}
