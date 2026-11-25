package com.vitalpulse.app.domain.usecase

import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.HealthInsight
import com.vitalpulse.app.domain.model.InsightCategory
import com.vitalpulse.app.domain.model.UserProfile
import javax.inject.Inject

/**
 * Generates concise, calm health guidance localized in Vietnamese or English.
 */
class GenerateHealthInsightUseCase @Inject constructor() {

    operator fun invoke(
        today: DailyHealthSummary,
        profile: UserProfile
    ): HealthInsight {
        val isVi = profile.language == AppLanguage.VI
        val bpm = today.latestHeartRateBpm
        val waterRemaining = (profile.waterGoalMl - today.totalWaterMl).coerceAtLeast(0)
        val waterPct = if (profile.waterGoalMl > 0) {
            (today.totalWaterMl * 100) / profile.waterGoalMl
        } else 0

        return when {
            bpm != null && bpm > 95 -> HealthInsight(
                title = if (isVi) "Nhịp tim nghỉ đang cao" else "Elevated resting heart rate",
                message = if (isVi) {
                    "Lần đo gần nhất là $bpm bpm. Hãy nghỉ ngơi vài phút, hít thở sâu và bổ sung nước."
                } else {
                    "Latest reading is $bpm bpm. Take a few minutes for slow breathing and hydrate."
                },
                category = InsightCategory.HEART_RATE
            )

            today.sleepHours in 0.1..5.9 -> HealthInsight(
                title = if (isVi) "Cần ưu tiên giấc ngủ tối nay" else "Prioritize sleep tonight",
                message = if (isVi) {
                    "Bạn ngủ ${"%.1f".format(today.sleepHours)} giờ so với mục tiêu ${"%.1f".format(profile.sleepGoalHours)} giờ. Nên đi ngủ sớm hơn 30 phút tối nay."
                } else {
                    "You logged ${"%.1f".format(today.sleepHours)} hrs vs your ${"%.1f".format(profile.sleepGoalHours)} hr goal. Try winding down 30 minutes earlier."
                },
                category = InsightCategory.SLEEP
            )

            waterPct < 50 -> HealthInsight(
                title = if (isVi) "Bổ sung thêm nước" else "Stay hydrated",
                message = if (isVi) {
                    "Còn thiếu $waterRemaining ml để đạt mục tiêu ${profile.waterGoalMl} ml hôm nay. Uống thêm một ly 250 ml sẽ giúp duy trì sự tập trung."
                } else {
                    "$waterRemaining ml remaining to reach your ${profile.waterGoalMl} ml daily target. A 250 ml glass now helps sustain focus."
                },
                category = InsightCategory.HYDRATION
            )

            today.totalSteps < (profile.stepsGoal * 0.5).toInt() -> HealthInsight(
                title = if (isVi) "Vận động nhẹ một chút" else "Time for a short walk",
                message = if (isVi) {
                    "Bạn đã đi ${today.totalSteps} / ${profile.stepsGoal} bước. Đi bộ nhẹ 15 phút giúp tăng khoảng 1.500 bước và thư giãn tinh thần."
                } else {
                    "You're at ${today.totalSteps} / ${profile.stepsGoal} steps. A 15-minute walk adds roughly 1,500 steps."
                },
                category = InsightCategory.ACTIVITY
            )

            else -> HealthInsight(
                title = if (isVi) "Nhịp sinh học ổn định" else "Steady daily rhythm",
                message = if (isVi) {
                    "Nước uống ($waterPct%), giấc ngủ và vận động hôm nay đều cân bằng tốt. Tiếp tục duy trì nhé."
                } else {
                    "Hydration ($waterPct%), sleep, and activity are well balanced today. Keep up the steady pace."
                },
                category = InsightCategory.POSITIVE
            )
        }
    }
}
