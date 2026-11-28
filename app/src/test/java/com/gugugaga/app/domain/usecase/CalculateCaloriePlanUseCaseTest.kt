package com.gugugaga.app.domain.usecase

import com.gugugaga.app.domain.model.ActivityLevel
import com.gugugaga.app.domain.model.CalorieStatus
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.WeightGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateCaloriePlanUseCaseTest {

    private val useCase = CalculateCaloriePlanUseCase()

    private val baseProfile = UserProfile(
        heightCm = 170.0,
        weightKg = 70.0,
        age = 25,
        gender = Gender.MALE,
        activityLevel = ActivityLevel.MODERATE,
        weightGoal = WeightGoal.MAINTAIN,
        targetWeightKg = 70.0,
        weeklyRateKg = 0.5
    )

    @Test
    fun `weight loss goal reduces daily calories below TDEE and estimates weeks`() {
        val loseProfile = baseProfile.copy(
            weightGoal = WeightGoal.LOSE,
            targetWeightKg = 65.0,
            weeklyRateKg = 0.5
        )
        val plan = useCase.computePlan(loseProfile)

        assertTrue(plan.dailyCalorieGoal < plan.tdee)
        assertEquals(plan.dailyCalorieGoal - plan.tdee, plan.calorieDeltaFromTdee)
        assertEquals(10, plan.estimatedWeeksToGoal)
        assertTrue(plan.proteinGoalG > 0 && plan.carbsGoalG > 0 && plan.fatGoalG > 0)
    }

    @Test
    fun `weight gain goal increases daily calories above TDEE and estimates weeks`() {
        val gainProfile = baseProfile.copy(
            weightKg = 58.0,
            weightGoal = WeightGoal.GAIN,
            targetWeightKg = 63.0,
            weeklyRateKg = 0.5
        )
        val plan = useCase.computePlan(gainProfile)

        assertTrue(plan.dailyCalorieGoal > plan.tdee)
        assertTrue(plan.calorieDeltaFromTdee > 0)
        assertEquals(10, plan.estimatedWeeksToGoal)
    }

    @Test
    fun `custom calorie override takes precedence over TDEE formula`() {
        val customProfile = baseProfile.copy(customCalorieGoal = 2100)
        val plan = useCase.computePlan(customProfile)

        assertEquals(2100, plan.dailyCalorieGoal)
    }

    @Test
    fun `evaluateDay computes net calories and goal-specific status`() {
        val loseProfile = baseProfile.copy(
            weightGoal = WeightGoal.LOSE,
            customCalorieGoal = 1800
        )
        val overSummary = DailyHealthSummary(
            epochDay = 20000L,
            totalCaloriesLogged = 2300,
            totalCaloriesBurned = 200
        )
        val progress = useCase.evaluateDay(overSummary, loseProfile)

        assertEquals(2100, progress.netKcal)
        assertEquals(-300, progress.remainingKcal)
        assertEquals(CalorieStatus.OVER_TARGET, progress.status)
    }
}
