package com.gugugaga.app.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gugugaga.app.domain.model.ActivityLevel
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.MealCategory
import com.gugugaga.app.domain.model.MealItem
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.ReminderType
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.UserProfile
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.usecase.CalculateCaloriePlanUseCase
import com.gugugaga.app.domain.usecase.CalculateWellnessScoreUseCase
import com.gugugaga.app.domain.usecase.GenerateHealthInsightUseCase
import com.gugugaga.app.ui.home.HomeScreenContent
import com.gugugaga.app.ui.home.HomeUiState
import com.gugugaga.app.ui.nutrition.MealsFeedState
import com.gugugaga.app.ui.nutrition.NutritionScreenContent
import com.gugugaga.app.ui.nutrition.NutritionUiState
import com.gugugaga.app.ui.profile.ProfileScreenContent
import com.gugugaga.app.ui.profile.ProfileUiState
import com.gugugaga.app.ui.reminders.RemindersScreenContent
import com.gugugaga.app.ui.reminders.RemindersUiState
import com.gugugaga.app.ui.theme.GugugagaTheme
import com.gugugaga.app.ui.trends.TrendRange
import com.gugugaga.app.ui.trends.TrendsScreenContent
import com.gugugaga.app.ui.trends.TrendsUiState

private val sampleEpochDay = 20500L

private val sampleProfile = UserProfile(
    displayName = "Minh",
    waterGoalMl = 2200,
    sleepGoalHours = 8.0,
    stepsGoal = 8000,
    heightCm = 172.0,
    weightKg = 68.4,
    age = 24,
    gender = Gender.MALE,
    activityLevel = ActivityLevel.MODERATE,
    weightGoal = WeightGoal.LOSE,
    targetWeightKg = 64.0,
    weeklyRateKg = 0.5,
    language = AppLanguage.VI
)

private val sampleTodaySummary = DailyHealthSummary(
    epochDay = sampleEpochDay,
    totalWaterMl = 1500,
    latestHeartRateBpm = 69,
    avgHeartRateBpm = 70,
    sleepHours = 7.5,
    totalSteps = 6420,
    totalCaloriesLogged = 1480,
    totalCaloriesBurned = 260,
    totalProteinG = 98,
    totalCarbsG = 142,
    totalFatG = 39,
    latestWeightKg = 68.4
)

private val sampleCalorieUseCase = CalculateCaloriePlanUseCase()
private val sampleWellnessUseCase = CalculateWellnessScoreUseCase()
private val sampleInsightUseCase = GenerateHealthInsightUseCase(sampleCalorieUseCase)

private fun buildSampleHomeState(): HomeUiState {
    val now = 1_760_000_000_000L
    return HomeUiState(
        isLoading = false,
        todayDateLabel = "Thứ Bảy, 28 thg 11",
        profile = sampleProfile,
        summary = sampleTodaySummary,
        wellnessScore = sampleWellnessUseCase(sampleTodaySummary, sampleProfile),
        calorieProgress = sampleCalorieUseCase.evaluateDay(sampleTodaySummary, sampleProfile),
        insight = sampleInsightUseCase(sampleTodaySummary, sampleProfile),
        todayLogs = listOf(
            VitalLog(1, VitalType.MEAL, 440.0, "kcal", "Cơm gạo lứt ức gà áp chảo", sampleEpochDay, now, 38, 48, 10, MealSlot.LUNCH),
            VitalLog(2, VitalType.EXERCISE, 260.0, "kcal", "Tập gym 45p", sampleEpochDay, now - 3_600_000L),
            VitalLog(3, VitalType.MEAL, 380.0, "kcal", "Phở gà ta ít béo", sampleEpochDay, now - 7_200_000L, 32, 46, 7, MealSlot.BREAKFAST),
            VitalLog(4, VitalType.WEIGHT, 68.4, "kg", "Cân nặng buổi sáng", sampleEpochDay, now - 10_800_000L)
        ),
        activeRemindersCount = 6,
        hasHardwareStepSensor = true,
        isStepSensorAuthorized = true
    )
}

@Preview(name = "1. Hôm nay (Sáng)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaHomeLightPreview() {
    GugugagaTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.VI) {
        HomeScreenContent(uiState = buildSampleHomeState())
    }
}

@Preview(name = "2. Hôm nay (Tối)", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaHomeDarkPreview() {
    GugugagaTheme(themeMode = ThemeMode.DARK, language = AppLanguage.VI) {
        HomeScreenContent(uiState = buildSampleHomeState())
    }
}

@Preview(name = "3. Xu hướng & Cân nặng", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaTrendsPreview() {
    val summaries = listOf(
        DailyHealthSummary(sampleEpochDay - 6, 1950, 74, 74, 7.2, 7100, 2120, 220, 120, 210, 62, 69.2),
        DailyHealthSummary(sampleEpochDay - 5, 2250, 71, 71, 7.8, 8650, 1960, 280, 130, 195, 56, 69.0),
        DailyHealthSummary(sampleEpochDay - 4, 1800, 76, 76, 6.5, 6200, 2340, 150, 115, 250, 74, 68.9),
        DailyHealthSummary(sampleEpochDay - 3, 2400, 69, 69, 8.1, 9400, 1910, 310, 135, 188, 52, 68.7),
        DailyHealthSummary(sampleEpochDay - 2, 2100, 72, 72, 7.5, 8100, 1890, 250, 128, 182, 54, 68.6),
        DailyHealthSummary(sampleEpochDay - 1, 2300, 68, 68, 7.9, 8950, 1940, 290, 132, 190, 55, 68.5),
        sampleTodaySummary
    )
    val plan = sampleCalorieUseCase.computePlan(sampleProfile)

    GugugagaTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.VI) {
        TrendsScreenContent(
            uiState = TrendsUiState(
                selectedRange = TrendRange.SEVEN_DAYS,
                summaries = summaries,
                waterGoalMl = sampleProfile.waterGoalMl,
                calorieGoalKcal = plan.dailyCalorieGoal,
                weightGoal = sampleProfile.weightGoal,
                targetWeightKg = sampleProfile.targetWeightKg,
                avgNetCalories = 1715,
                avgHeartRateBpm = 71,
                avgWaterMl = 2043,
                avgSleepHours = 7.5,
                hydrationStreakDays = 5
            )
        )
    }
}

@Preview(name = "4. Lời nhắc thông minh", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaRemindersPreview() {
    val reminders = listOf(
        HealthReminder(1, ReminderType.WEIGH_IN, "Cân nặng buổi sáng", "Morning Weigh-In", "", 7, 0, true),
        HealthReminder(2, ReminderType.BREAKFAST, "Nhắc bữa sáng", "Breakfast Reminder", "", 7, 30, true),
        HealthReminder(3, ReminderType.WATER, "Uống nước buổi sáng", "Morning Hydration", "", 10, 0, true),
        HealthReminder(4, ReminderType.LUNCH, "Nhắc bữa trưa", "Lunch Reminder", "", 12, 0, true),
        HealthReminder(5, ReminderType.SNACK, "Bữa phụ buổi chiều", "Afternoon Snack", "", 15, 30, false),
        HealthReminder(6, ReminderType.DINNER, "Nhắc bữa tối", "Dinner Reminder", "", 18, 30, true),
        HealthReminder(7, ReminderType.CALORIE_REVIEW, "Tổng kết calo trong ngày", "Evening Calorie Review", "", 20, 30, true)
    )
    GugugagaTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.VI) {
        RemindersScreenContent(
            uiState = RemindersUiState(
                reminders = reminders,
                weightGoal = WeightGoal.LOSE,
                language = AppLanguage.VI,
                hasNotificationPermission = true
            )
        )
    }
}

@Preview(name = "5. Hồ sơ & Kế hoạch cân nặng", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaProfilePreview() {
    GugugagaTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.VI) {
        ProfileScreenContent(
            uiState = ProfileUiState(
                profile = sampleProfile,
                activeRemindersCount = 6
            ),
            previewCaloriePlan = sampleCalorieUseCase::computePlan
        )
    }
}

@Preview(name = "6. Thực đơn Việt", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun GugugagaNutritionPreview() {
    val sampleMeals = listOf(
        MealItem(
            id = "vn-01",
            category = MealCategory.BREAKFAST,
            nameVi = "Phở gà ta ít béo",
            nameEn = "Lean Chicken Pho",
            regionVi = "Miền Bắc",
            regionEn = "Northern Vietnam",
            tagVi = "Giàu đạm · Ít béo",
            tagEn = "High Protein · Low Fat",
            calories = 380,
            proteinG = 32,
            carbsG = 46,
            fatG = 7,
            imageUrl = "",
            ingredientsVi = emptyList(),
            ingredientsEn = emptyList(),
            stepsVi = "",
            stepsEn = "",
            isSaved = true
        ),
        MealItem(
            id = "vn-02",
            category = MealCategory.LIGHT,
            nameVi = "Gỏi cuốn tôm thịt rau thơm",
            nameEn = "Fresh Shrimp Spring Rolls",
            regionVi = "Miền Nam",
            regionEn = "Southern Vietnam",
            tagVi = "Thanh nhẹ · Nhiều chất xơ",
            tagEn = "Light · Fiber Rich",
            calories = 260,
            proteinG = 22,
            carbsG = 31,
            fatG = 5,
            imageUrl = "",
            ingredientsVi = emptyList(),
            ingredientsEn = emptyList(),
            stepsVi = "",
            stepsEn = ""
        ),
        MealItem(
            id = "vn-03",
            category = MealCategory.MAIN,
            nameVi = "Cơm gạo lứt ức gà áp chảo lá chanh",
            nameEn = "Brown Rice & Chicken",
            regionVi = "Hiện đại Việt",
            regionEn = "Modern Vietnamese",
            tagVi = "Tăng cơ · Tinh bột chậm",
            tagEn = "Muscle Fuel · Slow Carbs",
            calories = 440,
            proteinG = 38,
            carbsG = 48,
            fatG = 10,
            imageUrl = "",
            ingredientsVi = emptyList(),
            ingredientsEn = emptyList(),
            stepsVi = "",
            stepsEn = ""
        )
    )
    GugugagaTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.VI) {
        NutritionScreenContent(
            uiState = NutritionUiState(
                weightGoal = WeightGoal.LOSE,
                feedState = MealsFeedState.Success(sampleMeals)
            )
        )
    }
}
