package com.vitalpulse.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.vitalpulse.app.domain.model.AppLanguage
import com.vitalpulse.app.domain.model.BmiCategory
import com.vitalpulse.app.domain.model.MealCategory
import com.vitalpulse.app.domain.model.ThemeMode
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.domain.model.WellnessLevel

@Immutable
data class AppStrings(
    val language: AppLanguage,
    val navToday: String,
    val navTrends: String,
    val navNutrition: String,
    val navProfile: String,
    val greetingMorning: String,
    val greetingAfternoon: String,
    val greetingEvening: String,
    val dailyOverview: String,
    val scoreOutOf100: String,
    val hydrationTitle: String,
    val waterGoalReached: String,
    val waterRemaining: (Int) -> String,
    val heartRate: String,
    val heartRateRestingNormal: String,
    val heartRateCheckTrend: String,
    val tapToLog: String,
    val sleepTitle: String,
    val sleepGoalFormat: (Double) -> String,
    val sleepStartBtn: String,
    val sleepWakeUpBtn: String,
    val sleepCancelBtn: String,
    val sleepManualBtn: String,
    val sleepTrackingActive: (String) -> String,
    val sleepElapsedLabel: String,
    val stepsTitle: String,
    val stepsGoalFormat: (Int) -> String,
    val stepsSensorActive: String,
    val stepsEnableSensor: String,
    val stepsManualMode: String,
    val bmiTitle: String,
    val recentLogs: String,
    val noLogsToday: String,
    val logVitalTitle: String,
    val valueLabel: (String) -> String,
    val noteOptional: String,
    val notePlaceholder: String,
    val saveEntry: String,
    val undo: String,
    val trendsTitle: String,
    val avgBpm: String,
    val avgWater: String,
    val avgSleep: String,
    val streakLabel: String,
    val daysUnit: String,
    val hoursUnit: String,
    val stepsUnit: String,
    val heartRateTrendTitle: String,
    val heartRateTrendSub: String,
    val hydrationTrendTitle: String,
    val hydrationTrendSub: (Int) -> String,
    val noHeartRateData: String,
    val nutritionTitle: String,
    val searchMealsHint: String,
    val retry: String,
    val loadErrorTitle: String,
    val noSavedMealsTitle: String,
    val noSavedMealsSub: String,
    val noSearchMealsTitle: String,
    val noSearchMealsSub: String,
    val ingredientsTitle: String,
    val stepsTitleDetail: String,
    val logMealToday: String,
    val proteinLabel: String,
    val carbsLabel: String,
    val fatLabel: String,
    val profileTitle: String,
    val languageSection: String,
    val appearanceSection: String,
    val bodyMetricsSection: String,
    val displayNameLabel: String,
    val heightLabel: String,
    val weightLabel: String,
    val liveBmiLabel: (Double) -> String,
    val dailyGoalsSection: String,
    val waterGoalLabel: String,
    val sleepGoalLabel: String,
    val stepsGoalLabel: String,
    val saveChanges: String,
    val analyticsTitle: String,
    val analyticsCaptured: (Int) -> String,
    val errPositiveNumber: String,
    val errMaxWater: String,
    val errHeartRateRange: String,
    val errMaxSleep: String,
    val errMaxSteps: String
) {
    fun wellnessLabel(level: WellnessLevel): String = when (language) {
        AppLanguage.VI -> when (level) {
            WellnessLevel.EXCELLENT -> "Rất tốt"
            WellnessLevel.GOOD -> "Ổn định"
            WellnessLevel.MODERATE -> "Trung bình"
            WellnessLevel.NEEDS_ATTENTION -> "Cần chú ý"
        }
        AppLanguage.EN -> when (level) {
            WellnessLevel.EXCELLENT -> "Optimal"
            WellnessLevel.GOOD -> "Good"
            WellnessLevel.MODERATE -> "Moderate"
            WellnessLevel.NEEDS_ATTENTION -> "Low"
        }
    }

    fun bmiLabel(cat: BmiCategory): String = when (language) {
        AppLanguage.VI -> when (cat) {
            BmiCategory.UNDERWEIGHT -> "Thiếu cân"
            BmiCategory.NORMAL -> "Cân đối"
            BmiCategory.OVERWEIGHT -> "Thừa cân"
            BmiCategory.OBESE -> "Béo phì"
        }
        AppLanguage.EN -> when (cat) {
            BmiCategory.UNDERWEIGHT -> "Underweight"
            BmiCategory.NORMAL -> "Healthy"
            BmiCategory.OVERWEIGHT -> "Overweight"
            BmiCategory.OBESE -> "Obese"
        }
    }

    fun themeLabel(mode: ThemeMode): String = when (language) {
        AppLanguage.VI -> when (mode) {
            ThemeMode.SYSTEM -> "Hệ thống"
            ThemeMode.LIGHT -> "Sáng"
            ThemeMode.DARK -> "Tối"
        }
        AppLanguage.EN -> when (mode) {
            ThemeMode.SYSTEM -> "System"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
        }
    }

    fun mealCategoryLabel(cat: MealCategory): String = when (language) {
        AppLanguage.VI -> when (cat) {
            MealCategory.ALL -> "Tất cả"
            MealCategory.BREAKFAST -> "Bữa sáng"
            MealCategory.MAIN -> "Bữa chính"
            MealCategory.SOUP -> "Canh & Súp"
            MealCategory.LIGHT -> "Món nhẹ"
            MealCategory.DRINK -> "Đồ uống"
            MealCategory.SAVED -> "Đã lưu"
        }
        AppLanguage.EN -> when (cat) {
            MealCategory.ALL -> "All"
            MealCategory.BREAKFAST -> "Breakfast"
            MealCategory.MAIN -> "Main"
            MealCategory.SOUP -> "Soups"
            MealCategory.LIGHT -> "Light"
            MealCategory.DRINK -> "Drinks"
            MealCategory.SAVED -> "Saved"
        }
    }

    fun vitalTypeLabel(type: VitalType): String = when (language) {
        AppLanguage.VI -> when (type) {
            VitalType.WATER -> "Nước uống"
            VitalType.HEART_RATE -> "Nhịp tim"
            VitalType.SLEEP -> "Giấc ngủ"
            VitalType.STEPS -> "Bước chân"
            VitalType.MEAL -> "Bữa ăn"
        }
        AppLanguage.EN -> when (type) {
            VitalType.WATER -> "Water"
            VitalType.HEART_RATE -> "Heart Rate"
            VitalType.SLEEP -> "Sleep"
            VitalType.STEPS -> "Steps"
            VitalType.MEAL -> "Meal"
        }
    }

    fun vitalShortChip(type: VitalType): String = when (language) {
        AppLanguage.VI -> when (type) {
            VitalType.WATER -> "Nước"
            VitalType.HEART_RATE -> "Nhịp tim"
            VitalType.SLEEP -> "Ngủ"
            VitalType.STEPS -> "Bước"
            VitalType.MEAL -> "Ăn"
        }
        AppLanguage.EN -> when (type) {
            VitalType.WATER -> "Water"
            VitalType.HEART_RATE -> "BPM"
            VitalType.SLEEP -> "Sleep"
            VitalType.STEPS -> "Steps"
            VitalType.MEAL -> "Meal"
        }
    }

    fun vitalUnit(type: VitalType): String = when (type) {
        VitalType.WATER -> "ml"
        VitalType.HEART_RATE -> "bpm"
        VitalType.SLEEP -> hoursUnit
        VitalType.STEPS -> stepsUnit
        VitalType.MEAL -> "kcal"
    }
}

val VietnameseStrings = AppStrings(
    language = AppLanguage.VI,
    navToday = "Hôm nay",
    navTrends = "Xu hướng",
    navNutrition = "Thực đơn",
    navProfile = "Hồ sơ",
    greetingMorning = "Chào buổi sáng",
    greetingAfternoon = "Chào buổi chiều",
    greetingEvening = "Chào buổi tối",
    dailyOverview = "Tổng quan sức khỏe",
    scoreOutOf100 = "/ 100 điểm",
    hydrationTitle = "Lượng nước hôm nay",
    waterGoalReached = "Đã hoàn thành mục tiêu hôm nay",
    waterRemaining = { "Còn thiếu $it ml" },
    heartRate = "Nhịp tim",
    heartRateRestingNormal = "Nhịp nghỉ bình thường",
    heartRateCheckTrend = "Cần theo dõi thêm",
    tapToLog = "Chạm để ghi",
    sleepTitle = "Giấc ngủ",
    sleepGoalFormat = { "Mục tiêu ${"%.1f".format(it)} giờ" },
    sleepStartBtn = "Bắt đầu ngủ",
    sleepWakeUpBtn = "Đã thức dậy",
    sleepCancelBtn = "Hủy",
    sleepManualBtn = "Nhập thủ công",
    sleepTrackingActive = { "Đang ngủ từ $it" },
    sleepElapsedLabel = "Thời gian đã ngủ",
    stepsTitle = "Bước chân",
    stepsGoalFormat = { "Mục tiêu %,d" .format(it) },
    stepsSensorActive = "Đang đếm tự động",
    stepsEnableSensor = "Bật cảm biến",
    stepsManualMode = "Nhập thủ công",
    bmiTitle = "Chỉ số BMI",
    recentLogs = "Nhật ký hôm nay",
    noLogsToday = "Chưa có bản ghi nào hôm nay. Nhấn + để thêm mới.",
    logVitalTitle = "Ghi nhận chỉ số",
    valueLabel = { "Giá trị ($it)" },
    noteOptional = "Ghi chú (không bắt buộc)",
    notePlaceholder = "VD: Sau khi chạy bộ sáng",
    saveEntry = "Lưu bản ghi",
    undo = "Hoàn tác",
    trendsTitle = "Xu hướng sức khỏe",
    avgBpm = "TB Nhịp tim",
    avgWater = "TB Nước uống",
    avgSleep = "TB Giấc ngủ",
    streakLabel = "Chuỗi đạt",
    daysUnit = "ngày",
    hoursUnit = "giờ",
    stepsUnit = "bước",
    heartRateTrendTitle = "Biến thiên nhịp tim (BPM)",
    heartRateTrendSub = "Đường trung bình hằng ngày",
    hydrationTrendTitle = "Lượng nước mỗi ngày (ml)",
    hydrationTrendSub = { "Đường nét đứt là mục tiêu $it ml" },
    noHeartRateData = "Ghi nhận nhịp tim để xem biểu đồ xu hướng",
    nutritionTitle = "Thực đơn Việt lành mạnh",
    searchMealsHint = "Tìm món Việt (phở, gỏi cuốn, canh chua…)",
    retry = "Thử lại",
    loadErrorTitle = "Không thể tải dữ liệu",
    noSavedMealsTitle = "Chưa có món ăn đã lưu",
    noSavedMealsSub = "Đánh dấu món yêu thích để xem lại nhanh cả khi ngoại tuyến.",
    noSearchMealsTitle = "Không tìm thấy món phù hợp",
    noSearchMealsSub = "Hãy thử tìm: phở, cá, gà, đậu hũ, canh…",
    ingredientsTitle = "Nguyên liệu",
    stepsTitleDetail = "Cách chế biến",
    logMealToday = "Ghi vào nhật ký hôm nay",
    proteinLabel = "Đạm",
    carbsLabel = "Tinh bột",
    fatLabel = "Chất béo",
    profileTitle = "Hồ sơ & Cài đặt",
    languageSection = "Ngôn ngữ",
    appearanceSection = "Giao diện",
    bodyMetricsSection = "Chỉ số cơ thể",
    displayNameLabel = "Tên hiển thị",
    heightLabel = "Chiều cao (cm)",
    weightLabel = "Cân nặng (kg)",
    liveBmiLabel = { "BMI hiện tại: $it" },
    dailyGoalsSection = "Mục tiêu hằng ngày",
    waterGoalLabel = "Mục tiêu nước (ml)",
    sleepGoalLabel = "Giấc ngủ (giờ)",
    stepsGoalLabel = "Số bước chân",
    saveChanges = "Lưu thay đổi",
    analyticsTitle = "Nhật ký sự kiện Analytics",
    analyticsCaptured = { "$it sự kiện đã ghi nhận (sẵn sàng gắn Firebase)" },
    errPositiveNumber = "Vui lòng nhập số lớn hơn 0",
    errMaxWater = "Tối đa 5.000 ml mỗi lần nhập",
    errHeartRateRange = "Nhịp tim hợp lệ từ 35–220 bpm",
    errMaxSleep = "Thời gian ngủ tối đa 24 giờ",
    errMaxSteps = "Tối đa 100.000 bước mỗi lần nhập"
)

val EnglishStrings = AppStrings(
    language = AppLanguage.EN,
    navToday = "Today",
    navTrends = "Trends",
    navNutrition = "Nutrition",
    navProfile = "Profile",
    greetingMorning = "Good Morning",
    greetingAfternoon = "Good Afternoon",
    greetingEvening = "Good Evening",
    dailyOverview = "Daily Readiness",
    scoreOutOf100 = "/ 100",
    hydrationTitle = "Hydration",
    waterGoalReached = "Daily target reached",
    waterRemaining = { "$it ml remaining" },
    heartRate = "Heart Rate",
    heartRateRestingNormal = "Resting normal",
    heartRateCheckTrend = "Monitor trend",
    tapToLog = "Tap to log",
    sleepTitle = "Sleep",
    sleepGoalFormat = { "Goal ${"%.1f".format(it)} hrs" },
    sleepStartBtn = "Start Sleep",
    sleepWakeUpBtn = "I'm Awake",
    sleepCancelBtn = "Cancel",
    sleepManualBtn = "Manual Entry",
    sleepTrackingActive = { "Sleeping since $it" },
    sleepElapsedLabel = "Elapsed sleep",
    stepsTitle = "Steps",
    stepsGoalFormat = { "Goal %,d".format(it) },
    stepsSensorActive = "Live step sensor",
    stepsEnableSensor = "Enable sensor",
    stepsManualMode = "Manual entry",
    bmiTitle = "BMI",
    recentLogs = "Today's Journal",
    noLogsToday = "No entries recorded yet today. Tap + to add one.",
    logVitalTitle = "Log Entry",
    valueLabel = { "Value ($it)" },
    noteOptional = "Note (optional)",
    notePlaceholder = "e.g. Morning walk",
    saveEntry = "Save Entry",
    undo = "Undo",
    trendsTitle = "Health Trends",
    avgBpm = "Avg BPM",
    avgWater = "Avg Water",
    avgSleep = "Avg Sleep",
    streakLabel = "Streak",
    daysUnit = "days",
    hoursUnit = "hrs",
    stepsUnit = "steps",
    heartRateTrendTitle = "Heart Rate Trend (BPM)",
    heartRateTrendSub = "Daily resting average",
    hydrationTrendTitle = "Daily Hydration (ml)",
    hydrationTrendSub = { "Dashed line marks your $it ml target" },
    noHeartRateData = "Log heart rate readings to see your trend",
    nutritionTitle = "Vietnamese Healthy Meals",
    searchMealsHint = "Search dishes (pho, spring rolls, soup…)",
    retry = "Retry",
    loadErrorTitle = "Could not load meals",
    noSavedMealsTitle = "No saved dishes yet",
    noSavedMealsSub = "Bookmark dishes to access them offline anytime.",
    noSearchMealsTitle = "No matching dishes",
    noSearchMealsSub = "Try searching pho, chicken, fish, tofu, or soup.",
    ingredientsTitle = "Ingredients",
    stepsTitleDetail = "Preparation",
    logMealToday = "Log Meal to Today",
    proteinLabel = "Protein",
    carbsLabel = "Carbs",
    fatLabel = "Fat",
    profileTitle = "Profile & Settings",
    languageSection = "Language",
    appearanceSection = "Appearance",
    bodyMetricsSection = "Body Metrics",
    displayNameLabel = "Display Name",
    heightLabel = "Height (cm)",
    weightLabel = "Weight (kg)",
    liveBmiLabel = { "Live BMI: $it" },
    dailyGoalsSection = "Daily Targets",
    waterGoalLabel = "Water Goal (ml)",
    sleepGoalLabel = "Sleep (hrs)",
    stepsGoalLabel = "Steps",
    saveChanges = "Save Changes",
    analyticsTitle = "Analytics Event Log",
    analyticsCaptured = { "$it events captured (Firebase-ready)" },
    errPositiveNumber = "Enter a valid positive number",
    errMaxWater = "Maximum 5,000 ml per entry",
    errHeartRateRange = "Heart rate should be 35–220 bpm",
    errMaxSleep = "Sleep cannot exceed 24 hours",
    errMaxSteps = "Maximum 100,000 steps per entry"
)

val LocalStrings = staticCompositionLocalOf { VietnameseStrings }
