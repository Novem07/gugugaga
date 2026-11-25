package com.vitalpulse.app.domain.usecase

import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.InsightCategory
import com.vitalpulse.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateHealthInsightUseCaseTest {

    private val useCase = GenerateHealthInsightUseCase()
    private val viProfile = UserProfile(
        waterGoalMl = 2000,
        sleepGoalHours = 8.0,
        stepsGoal = 8000,
        language = AppLanguage.VI
    )
    private val enProfile = viProfile.copy(language = AppLanguage.EN)

    @Test
    fun `elevated heart rate takes top priority in Vietnamese`() {
        val summary = DailyHealthSummary(
            epochDay = 20000L,
            totalWaterMl = 500,
            latestHeartRateBpm = 104,
            sleepHours = 5.0
        )

        val insight = useCase(summary, viProfile)

        assertEquals(InsightCategory.HEART_RATE, insight.category)
        assertTrue(insight.message.contains("104"))
        assertTrue(insight.title.contains("Nhịp tim"))
    }

    @Test
    fun `low hydration triggers localized insight in English and Vietnamese`() {
        val summary = DailyHealthSummary(
            epochDay = 20000L,
            totalWaterMl = 400,
            latestHeartRateBpm = 70,
            sleepHours = 7.5,
            totalSteps = 6000
        )

        val viInsight = useCase(summary, viProfile)
        val enInsight = useCase(summary, enProfile)

        assertEquals(InsightCategory.HYDRATION, viInsight.category)
        assertTrue(viInsight.message.contains("1600 ml"))
        assertTrue(enInsight.title.contains("hydrated", ignoreCase = true))
    }

    @Test
    fun `balanced metrics return positive rhythm insight`() {
        val summary = DailyHealthSummary(
            epochDay = 20000L,
            totalWaterMl = 1800,
            latestHeartRateBpm = 68,
            sleepHours = 7.8,
            totalSteps = 7200
        )

        val insight = useCase(summary, viProfile)

        assertEquals(InsightCategory.POSITIVE, insight.category)
    }
}
