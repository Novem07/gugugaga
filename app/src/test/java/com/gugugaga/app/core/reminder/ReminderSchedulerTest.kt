package com.gugugaga.app.core.reminder

import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.ReminderType
import com.gugugaga.app.domain.model.WeightGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

class ReminderSchedulerTest {

    @Test
    fun `computeNextTriggerMillis schedules same day when time is in future`() {
        val now = LocalDateTime.of(2026, 5, 10, 9, 0)
        val triggerMillis = ReminderScheduler.computeNextTriggerMillis(
            hour = 12,
            minute = 30,
            now = now,
            zone = ZoneOffset.UTC
        )
        val expected = LocalDateTime.of(2026, 5, 10, 12, 30)
            .atZone(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        assertEquals(expected, triggerMillis)
    }

    @Test
    fun `computeNextTriggerMillis schedules next day when time has already passed`() {
        val now = LocalDateTime.of(2026, 5, 10, 19, 0)
        val triggerMillis = ReminderScheduler.computeNextTriggerMillis(
            hour = 7,
            minute = 30,
            now = now,
            zone = ZoneOffset.UTC
        )
        val actual = Instant.ofEpochMilli(triggerMillis).atZone(ZoneOffset.UTC).toLocalDateTime()
        assertEquals(LocalDateTime.of(2026, 5, 11, 7, 30), actual)
    }

    @Test
    fun `reminder copy adapts to weight gain vs weight loss goals`() {
        val snack = HealthReminder(
            id = 1L,
            type = ReminderType.SNACK,
            titleVi = "Bữa phụ",
            titleEn = "Snack",
            hour = 15,
            minute = 30
        )

        val gainMsg = snack.message(WeightGoal.GAIN, AppLanguage.VI)
        val loseMsg = snack.message(WeightGoal.LOSE, AppLanguage.VI)

        assertTrue(gainMsg.contains("tăng cân", ignoreCase = true))
        assertTrue(loseMsg.contains("150 kcal", ignoreCase = true))
    }
}
