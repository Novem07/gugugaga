package com.gugugaga.app.domain.model

import androidx.compose.runtime.Immutable

enum class ReminderType {
    WEIGH_IN,
    BREAKFAST,
    LUNCH,
    SNACK,
    DINNER,
    WATER,
    CALORIE_REVIEW,
    CUSTOM
}

@Immutable
data class HealthReminder(
    val id: Long = 0L,
    val type: ReminderType,
    val titleVi: String,
    val titleEn: String,
    val customNote: String = "",
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false
) {
    val formattedTime: String
        get() = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.VI) titleVi else titleEn

    fun message(goal: WeightGoal, lang: AppLanguage): String {
        if (customNote.isNotBlank()) return customNote
        val isVi = lang == AppLanguage.VI
        return when (type) {
            ReminderType.WEIGH_IN -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Cân sáng cùng khung giờ để theo dõi tiến độ giảm cân chuẩn xác nhé." else "Morning weigh-in! Check your weight consistently to track fat loss."
                WeightGoal.GAIN -> if (isVi) "Cân sáng để xem mức tăng cân tuần này và điều chỉnh calo hợp lý." else "Morning weigh-in! Track your lean weight gain progress."
                WeightGoal.MAINTAIN -> if (isVi) "Cân sáng nhanh để giữ cân nặng luôn trong vùng mục tiêu." else "Quick morning weigh-in to stay within your maintenance zone."
            }

            ReminderType.BREAKFAST -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Bữa sáng giàu đạm, ít dầu mỡ giúp no lâu và kiểm soát cơn đói cả ngày." else "Start with a high-protein, light breakfast to stay full longer."
                WeightGoal.GAIN -> if (isVi) "Đừng bỏ bữa sáng! Nạp đủ tinh bột + đạm ngay đầu ngày để đạt thặng dư calo." else "Don't skip breakfast! Fuel up with protein and complex carbs early."
                WeightGoal.MAINTAIN -> if (isVi) "Khởi đầu ngày mới với bữa sáng cân bằng và ghi lại lượng calo nhé." else "Start your day with a balanced breakfast and log your calories."
            }

            ReminderType.LUNCH -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Ưu tiên 1/2 đĩa rau xanh, đạm nạc và ghi lại bữa trưa vào Gugugaga." else "Fill half your plate with veggies & lean protein, then log lunch."
                WeightGoal.GAIN -> if (isVi) "Bữa trưa đầy đủ năng lượng! Thêm phần đạm hoặc cơm để bám sát mục tiêu tăng cân." else "Time for a hearty lunch! Add extra protein or carbs for your surplus."
                WeightGoal.MAINTAIN -> if (isVi) "Đến giờ ăn trưa! Ghi nhanh món ăn để cân đối calo nửa ngày còn lại." else "Lunch time! Log your meal to stay balanced for the afternoon."
            }

            ReminderType.SNACK -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Nếu đói nhẹ, chọn trái cây ít ngọt hoặc sữa chua không đường (~150 kcal)." else "Feeling hungry? Pick light fruit or plain yogurt (~150 kcal)."
                WeightGoal.GAIN -> if (isVi) "Bữa phụ tăng cân quan trọng! Bổ sung sinh tố, hạt hoặc sữa chua để đủ calo." else "Key weight-gain snack! Grab nuts, yogurt, or a protein smoothie."
                WeightGoal.MAINTAIN -> if (isVi) "Một bữa phụ nhỏ giàu chất xơ giúp giữ năng lượng ổn định cuối chiều." else "A light afternoon snack keeps your energy steady until dinner."
            }

            ReminderType.DINNER -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Bữa tối nhẹ nhàng, hạn chế ăn muộn để giữ thâm hụt calo an toàn." else "Keep dinner light and log it early to protect your calorie deficit."
                WeightGoal.GAIN -> if (isVi) "Ăn tối đủ chất và kiểm tra xem bạn còn thiếu bao nhiêu kcal hôm nay nhé." else "Enjoy a nutrient-dense dinner and check your remaining calorie goal."
                WeightGoal.MAINTAIN -> if (isVi) "Ghi lại bữa tối để hoàn thiện nhật ký dinh dưỡng hôm nay." else "Log your dinner to complete today's nutrition journal."
            }

            ReminderType.WATER -> if (isVi) {
                "Uống ngay 1 ly nước 250 ml giúp trao đổi chất tốt và kiểm soát cảm giác thèm ăn."
            } else {
                "Drink a 250 ml glass of water to support metabolism and curb false hunger."
            }

            ReminderType.CALORIE_REVIEW -> when (goal) {
                WeightGoal.LOSE -> if (isVi) "Kiểm tra tổng calo hôm nay — đảm bảo bạn đang giữ mức thâm hụt an toàn." else "Evening review: check today's net calories against your weight-loss goal."
                WeightGoal.GAIN -> if (isVi) "Tổng kết calo cuối ngày! Nếu còn thiếu calo, có thể thêm 1 ly sữa ấm trước khi ngủ." else "Evening check-in: still under your surplus? A warm glass of milk helps."
                WeightGoal.MAINTAIN -> if (isVi) "Xem lại tổng calo nạp & đốt hôm nay để giữ nhịp cân bằng nhé." else "Review today's calories in & out to keep your balance steady."
            }

            ReminderType.CUSTOM -> if (isVi) {
                "Lời nhắc kiểm soát cân nặng từ Gugugaga."
            } else {
                "Weight management reminder from Gugugaga."
            }
        }
    }
}
