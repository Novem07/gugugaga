package com.gugugaga.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.gugugaga.app.domain.model.ActivityLevel
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.BmiCategory
import com.gugugaga.app.domain.model.Gender
import com.gugugaga.app.domain.model.MealCategory
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.ThemeMode
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.model.WellnessLevel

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
    val caloriesTitle: String,
    val caloriesInLabel: String,
    val caloriesBurnedLabel: String,
    val caloriesNetLabel: String,
    val caloriesRemainingFormat: (Int) -> String,
    val caloriesOverFormat: (Int) -> String,
    val caloriesGoalReached: String,
    val logMealShort: String,
    val logExerciseShort: String,
    val logWeightShort: String,
    val mealSlotTitle: String,
    val macrosOptionalTitle: String,
    val quickPresetsTitle: String,
    val servingSizeLabel: String,
    val weightSummaryFormat: (Double, Double) -> String,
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
    val avgCalories: String,
    val streakLabel: String,
    val daysUnit: String,
    val hoursUnit: String,
    val stepsUnit: String,
    val calorieTrendTitle: String,
    val calorieTrendSub: (Int) -> String,
    val weightTrendTitle: String,
    val weightTrendSub: (Double) -> String,
    val noWeightData: String,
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
    val quickLogMeal: String,
    val recommendedForGoal: String,
    val proteinLabel: String,
    val carbsLabel: String,
    val fatLabel: String,
    val profileTitle: String,
    val languageSection: String,
    val appearanceSection: String,
    val weightControlSection: String,
    val genderTitle: String,
    val ageLabel: String,
    val activityLevelTitle: String,
    val targetWeightLabel: String,
    val weeklyPaceTitle: String,
    val customCalorieLabel: String,
    val customCalorieHint: (Int) -> String,
    val bmrShort: String,
    val tdeeShort: String,
    val dailyTargetShort: String,
    val estWeeksFormat: (Int) -> String,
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
    val remindersSectionTitle: String,
    val remindersActiveFormat: (Int) -> String,
    val remindersTitle: String,
    val remindersGoalHint: (String) -> String,
    val testNotificationBtn: String,
    val addReminderBtn: String,
    val editReminderTitle: String,
    val newReminderTitle: String,
    val reminderNameLabel: String,
    val reminderNoteLabel: String,
    val reminderHourLabel: String,
    val reminderMinuteLabel: String,
    val notificationPermTitle: String,
    val notificationPermBody: String,
    val enableNotificationsBtn: String,
    val cancelBtn: String,
    val saveBtn: String,
    val analyticsTitle: String,
    val analyticsCaptured: (Int) -> String,
    val errPositiveNumber: String,
    val errMaxWater: String,
    val errHeartRateRange: String,
    val errMaxSleep: String,
    val errMaxSteps: String,
    val errMaxCalories: String,
    val errWeightRange: String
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

    fun weightGoalLabel(goal: WeightGoal): String = when (language) {
        AppLanguage.VI -> when (goal) {
            WeightGoal.LOSE -> "Giảm cân"
            WeightGoal.MAINTAIN -> "Giữ cân"
            WeightGoal.GAIN -> "Tăng cân"
        }
        AppLanguage.EN -> when (goal) {
            WeightGoal.LOSE -> "Lose Weight"
            WeightGoal.MAINTAIN -> "Maintain"
            WeightGoal.GAIN -> "Gain Weight"
        }
    }

    fun genderLabel(gender: Gender): String = when (language) {
        AppLanguage.VI -> if (gender == Gender.MALE) "Nam" else "Nữ"
        AppLanguage.EN -> if (gender == Gender.MALE) "Male" else "Female"
    }

    fun activityLevelLabel(level: ActivityLevel): String = when (language) {
        AppLanguage.VI -> when (level) {
            ActivityLevel.SEDENTARY -> "Ít"
            ActivityLevel.LIGHT -> "Nhẹ"
            ActivityLevel.MODERATE -> "Vừa"
            ActivityLevel.ACTIVE -> "Cao"
        }
        AppLanguage.EN -> when (level) {
            ActivityLevel.SEDENTARY -> "Low"
            ActivityLevel.LIGHT -> "Light"
            ActivityLevel.MODERATE -> "Medium"
            ActivityLevel.ACTIVE -> "High"
        }
    }

    fun mealSlotLabel(slot: MealSlot): String = when (language) {
        AppLanguage.VI -> when (slot) {
            MealSlot.BREAKFAST -> "Sáng"
            MealSlot.LUNCH -> "Trưa"
            MealSlot.DINNER -> "Tối"
            MealSlot.SNACK -> "Phụ"
        }
        AppLanguage.EN -> when (slot) {
            MealSlot.BREAKFAST -> "Breakfast"
            MealSlot.LUNCH -> "Lunch"
            MealSlot.DINNER -> "Dinner"
            MealSlot.SNACK -> "Snack"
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
            VitalType.EXERCISE -> "Vận động"
            VitalType.WEIGHT -> "Cân nặng"
        }
        AppLanguage.EN -> when (type) {
            VitalType.WATER -> "Water"
            VitalType.HEART_RATE -> "Heart Rate"
            VitalType.SLEEP -> "Sleep"
            VitalType.STEPS -> "Steps"
            VitalType.MEAL -> "Meal"
            VitalType.EXERCISE -> "Exercise"
            VitalType.WEIGHT -> "Weight"
        }
    }

    fun vitalShortChip(type: VitalType): String = when (language) {
        AppLanguage.VI -> when (type) {
            VitalType.WATER -> "Nước"
            VitalType.HEART_RATE -> "Tim"
            VitalType.SLEEP -> "Ngủ"
            VitalType.STEPS -> "Bước"
            VitalType.MEAL -> "Calo"
            VitalType.EXERCISE -> "Đốt"
            VitalType.WEIGHT -> "Cân"
        }
        AppLanguage.EN -> when (type) {
            VitalType.WATER -> "Water"
            VitalType.HEART_RATE -> "BPM"
            VitalType.SLEEP -> "Sleep"
            VitalType.STEPS -> "Steps"
            VitalType.MEAL -> "Food"
            VitalType.EXERCISE -> "Burn"
            VitalType.WEIGHT -> "Weight"
        }
    }

    fun vitalUnit(type: VitalType): String = when (type) {
        VitalType.WATER -> "ml"
        VitalType.HEART_RATE -> "bpm"
        VitalType.SLEEP -> hoursUnit
        VitalType.STEPS -> stepsUnit
        VitalType.MEAL -> "kcal"
        VitalType.EXERCISE -> "kcal"
        VitalType.WEIGHT -> "kg"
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
    caloriesTitle = "Kiểm soát Calo",
    caloriesInLabel = "Nạp vào",
    caloriesBurnedLabel = "Đốt cháy",
    caloriesNetLabel = "Thực nạp",
    caloriesRemainingFormat = { "Còn $it kcal" },
    caloriesOverFormat = { "Vượt $it kcal" },
    caloriesGoalReached = "Đạt mục tiêu calo!",
    logMealShort = "+ Bữa ăn",
    logExerciseShort = "+ Tập luyện",
    logWeightShort = "+ Cân nặng",
    mealSlotTitle = "Khung bữa ăn",
    macrosOptionalTitle = "Dinh dưỡng (không bắt buộc)",
    quickPresetsTitle = "Chọn nhanh",
    servingSizeLabel = "Khẩu phần",
    weightSummaryFormat = { cur, tgt -> "${"%.1f".format(cur)} → ${"%.1f".format(tgt)} kg" },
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
    stepsGoalFormat = { "Mục tiêu %,d".format(it) },
    stepsSensorActive = "Đang đếm tự động",
    stepsEnableSensor = "Bật cảm biến",
    stepsManualMode = "Nhập thủ công",
    bmiTitle = "Chỉ số BMI",
    recentLogs = "Nhật ký hôm nay",
    noLogsToday = "Chưa có bản ghi nào hôm nay. Nhấn + để thêm mới.",
    logVitalTitle = "Ghi nhận chỉ số",
    valueLabel = { "Giá trị ($it)" },
    noteOptional = "Tên món / Ghi chú",
    notePlaceholder = "VD: Cơm gà, chạy bộ 30p…",
    saveEntry = "Lưu bản ghi",
    undo = "Hoàn tác",
    trendsTitle = "Xu hướng & Cân nặng",
    avgBpm = "TB Nhịp tim",
    avgWater = "TB Nước uống",
    avgSleep = "TB Giấc ngủ",
    avgCalories = "TB Calo thực nạp",
    streakLabel = "Chuỗi đạt",
    daysUnit = "ngày",
    hoursUnit = "giờ",
    stepsUnit = "bước",
    calorieTrendTitle = "Calo thực nạp mỗi ngày (kcal)",
    calorieTrendSub = { "Đường nét đứt là mục tiêu $it kcal/ngày" },
    weightTrendTitle = "Biến thiên cân nặng (kg)",
    weightTrendSub = { "Đường nét đứt là mục tiêu ${"%.1f".format(it)} kg" },
    noWeightData = "Ghi nhận cân nặng để xem biểu đồ tiến độ",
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
    logMealToday = "Ghi vào nhật ký calo hôm nay",
    quickLogMeal = "+ Ghi",
    recommendedForGoal = "Phù hợp mục tiêu",
    proteinLabel = "Đạm",
    carbsLabel = "Tinh bột",
    fatLabel = "Chất béo",
    profileTitle = "Hồ sơ & Kiểm soát cân nặng",
    languageSection = "Ngôn ngữ",
    appearanceSection = "Giao diện",
    weightControlSection = "Kế hoạch kiểm soát cân nặng",
    genderTitle = "Giới tính",
    ageLabel = "Tuổi",
    activityLevelTitle = "Mức độ vận động",
    targetWeightLabel = "Cân nặng mục tiêu (kg)",
    weeklyPaceTitle = "Tốc độ thay đổi (kg/tuần)",
    customCalorieLabel = "Tùy chỉnh mục tiêu calo (để trống = tự tính)",
    customCalorieHint = { "Tự tính theo TDEE: $it kcal/ngày" },
    bmrShort = "BMR",
    tdeeShort = "TDEE",
    dailyTargetShort = "Mục tiêu",
    estWeeksFormat = { "Dự kiến ~$it tuần đạt mục tiêu" },
    bodyMetricsSection = "Chỉ số cơ thể",
    displayNameLabel = "Tên hiển thị",
    heightLabel = "Chiều cao (cm)",
    weightLabel = "Cân nặng hiện tại (kg)",
    liveBmiLabel = { "BMI hiện tại: $it" },
    dailyGoalsSection = "Mục tiêu hằng ngày",
    waterGoalLabel = "Mục tiêu nước (ml)",
    sleepGoalLabel = "Giấc ngủ (giờ)",
    stepsGoalLabel = "Số bước chân",
    saveChanges = "Lưu thay đổi",
    remindersSectionTitle = "Lời nhắc thông minh",
    remindersActiveFormat = { "$it lời nhắc đang bật · Nhấn để tùy chỉnh" },
    remindersTitle = "Lời nhắc & Thông báo",
    remindersGoalHint = { "Nội dung thông báo tự động điều chỉnh theo mục tiêu: $it" },
    testNotificationBtn = "Gửi thử thông báo",
    addReminderBtn = "Thêm lời nhắc",
    editReminderTitle = "Chỉnh sửa lời nhắc",
    newReminderTitle = "Tạo lời nhắc mới",
    reminderNameLabel = "Tiêu đề lời nhắc",
    reminderNoteLabel = "Nội dung tùy chỉnh (để trống = tự động theo mục tiêu)",
    reminderHourLabel = "Giờ (0–23)",
    reminderMinuteLabel = "Phút (0–59)",
    notificationPermTitle = "Bật quyền thông báo",
    notificationPermBody = "Cấp quyền để Gugugaga nhắc bạn đúng giờ ăn, uống nước và cân nặng.",
    enableNotificationsBtn = "Cấp quyền",
    cancelBtn = "Hủy",
    saveBtn = "Lưu",
    analyticsTitle = "Nhật ký sự kiện Analytics",
    analyticsCaptured = { "$it sự kiện đã ghi nhận (sẵn sàng gắn Firebase)" },
    errPositiveNumber = "Vui lòng nhập số lớn hơn 0",
    errMaxWater = "Tối đa 5.000 ml mỗi lần nhập",
    errHeartRateRange = "Nhịp tim hợp lệ từ 35–220 bpm",
    errMaxSleep = "Thời gian ngủ tối đa 24 giờ",
    errMaxSteps = "Tối đa 100.000 bước mỗi lần nhập",
    errMaxCalories = "Calo hợp lệ tối đa 5.000 kcal mỗi lần nhập",
    errWeightRange = "Cân nặng hợp lệ từ 30–250 kg"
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
    caloriesTitle = "Calorie Tracker",
    caloriesInLabel = "Food In",
    caloriesBurnedLabel = "Burned",
    caloriesNetLabel = "Net",
    caloriesRemainingFormat = { "$it kcal left" },
    caloriesOverFormat = { "$it kcal over" },
    caloriesGoalReached = "Calorie target met!",
    logMealShort = "+ Meal",
    logExerciseShort = "+ Workout",
    logWeightShort = "+ Weight",
    mealSlotTitle = "Meal Slot",
    macrosOptionalTitle = "Macros (optional)",
    quickPresetsTitle = "Quick Presets",
    servingSizeLabel = "Serving",
    weightSummaryFormat = { cur, tgt -> "${"%.1f".format(cur)} → ${"%.1f".format(tgt)} kg" },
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
    noteOptional = "Meal / Note (optional)",
    notePlaceholder = "e.g. Chicken rice, 30m run…",
    saveEntry = "Save Entry",
    undo = "Undo",
    trendsTitle = "Trends & Weight",
    avgBpm = "Avg BPM",
    avgWater = "Avg Water",
    avgSleep = "Avg Sleep",
    avgCalories = "Avg Net Cal",
    streakLabel = "Streak",
    daysUnit = "days",
    hoursUnit = "hrs",
    stepsUnit = "steps",
    calorieTrendTitle = "Daily Net Calories (kcal)",
    calorieTrendSub = { "Dashed line marks your $it kcal daily target" },
    weightTrendTitle = "Weight Progress (kg)",
    weightTrendSub = { "Dashed line marks your ${"%.1f".format(it)} kg goal" },
    noWeightData = "Log your weight to see your progress curve",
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
    logMealToday = "Log Meal to Today's Calories",
    quickLogMeal = "+ Log",
    recommendedForGoal = "Fits your goal",
    proteinLabel = "Protein",
    carbsLabel = "Carbs",
    fatLabel = "Fat",
    profileTitle = "Profile & Weight Control",
    languageSection = "Language",
    appearanceSection = "Appearance",
    weightControlSection = "Weight Management Plan",
    genderTitle = "Gender",
    ageLabel = "Age",
    activityLevelTitle = "Activity Level",
    targetWeightLabel = "Target Weight (kg)",
    weeklyPaceTitle = "Weekly Pace (kg/week)",
    customCalorieLabel = "Custom Calorie Goal (blank = auto)",
    customCalorieHint = { "Auto from TDEE: $it kcal/day" },
    bmrShort = "BMR",
    tdeeShort = "TDEE",
    dailyTargetShort = "Target",
    estWeeksFormat = { "Est. ~$it weeks to target weight" },
    bodyMetricsSection = "Body Metrics",
    displayNameLabel = "Display Name",
    heightLabel = "Height (cm)",
    weightLabel = "Current Weight (kg)",
    liveBmiLabel = { "Live BMI: $it" },
    dailyGoalsSection = "Daily Targets",
    waterGoalLabel = "Water Goal (ml)",
    sleepGoalLabel = "Sleep (hrs)",
    stepsGoalLabel = "Steps",
    saveChanges = "Save Changes",
    remindersSectionTitle = "Smart Reminders",
    remindersActiveFormat = { "$it active reminders · Tap to customize" },
    remindersTitle = "Reminders & Alerts",
    remindersGoalHint = { "Notification tips adapt automatically to your goal: $it" },
    testNotificationBtn = "Send Test Alert",
    addReminderBtn = "Add Reminder",
    editReminderTitle = "Edit Reminder",
    newReminderTitle = "New Reminder",
    reminderNameLabel = "Reminder Title",
    reminderNoteLabel = "Custom message (leave blank for smart tip)",
    reminderHourLabel = "Hour (0–23)",
    reminderMinuteLabel = "Minute (0–59)",
    notificationPermTitle = "Enable Notifications",
    notificationPermBody = "Allow notifications so Gugugaga can remind you about meals, water, and weigh-ins.",
    enableNotificationsBtn = "Allow",
    cancelBtn = "Cancel",
    saveBtn = "Save",
    analyticsTitle = "Analytics Event Log",
    analyticsCaptured = { "$it events captured (Firebase-ready)" },
    errPositiveNumber = "Enter a valid positive number",
    errMaxWater = "Maximum 5,000 ml per entry",
    errHeartRateRange = "Heart rate should be 35–220 bpm",
    errMaxSleep = "Sleep cannot exceed 24 hours",
    errMaxSteps = "Maximum 100,000 steps per entry",
    errMaxCalories = "Maximum 5,000 kcal per entry",
    errWeightRange = "Weight should be between 30–250 kg"
)

val LocalStrings = staticCompositionLocalOf { VietnameseStrings }
