package com.gugugaga.app.core.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.WeightGoal
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationHelper: ReminderNotificationHelper
) {
    private val alarmManager: AlarmManager?
        get() = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun schedule(
        reminder: HealthReminder,
        goal: WeightGoal,
        lang: AppLanguage,
        forceNextDay: Boolean = false
    ) {
        if (!reminder.isEnabled || reminder.id <= 0L) {
            cancel(reminder.id)
            return
        }
        val manager = alarmManager ?: return
        val triggerAtMillis = computeNextTriggerMillis(
            hour = reminder.hour,
            minute = reminder.minute,
            forceNextDay = forceNextDay
        )

        val pendingIntent = buildPendingIntent(
            reminderId = reminder.id,
            title = reminder.title(lang),
            message = reminder.message(goal, lang)
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }

        runCatching {
            if (canExact) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancel(reminderId: Long) {
        if (reminderId <= 0L) return
        val manager = alarmManager ?: return
        val pendingIntent = buildPendingIntent(reminderId, "", "")
        manager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun sendTestNotification(goal: WeightGoal, lang: AppLanguage) {
        val isVi = lang == AppLanguage.VI
        val title = when (goal) {
            WeightGoal.LOSE -> if (isVi) "Gugugaga · Mục tiêu Giảm cân" else "Gugugaga · Weight Loss"
            WeightGoal.GAIN -> if (isVi) "Gugugaga · Mục tiêu Tăng cân" else "Gugugaga · Weight Gain"
            WeightGoal.MAINTAIN -> if (isVi) "Gugugaga · Mục tiêu Giữ cân" else "Gugugaga · Maintain Weight"
        }
        val body = when (goal) {
            WeightGoal.LOSE -> if (isVi) {
                "Lời nhắc đã hoạt động! Gugugaga sẽ nhắc bạn ăn đúng giờ, uống nước và kiểm soát thâm hụt calo mỗi ngày."
            } else {
                "Reminders are active! Gugugaga will nudge you on meals, hydration, and your calorie deficit."
            }
            WeightGoal.GAIN -> if (isVi) {
                "Lời nhắc đã hoạt động! Gugugaga sẽ nhắc bữa chính & bữa phụ để bạn đạt thặng dư calo tăng cân hiệu quả."
            } else {
                "Reminders are active! Gugugaga will remind you of meals & snacks to hit your weight-gain surplus."
            }
            WeightGoal.MAINTAIN -> if (isVi) {
                "Lời nhắc đã hoạt động! Gugugaga sẽ đồng hành nhắc nhở giúp bạn duy trì cân nặng lý tưởng."
            } else {
                "Reminders are active! Gugugaga will help keep your daily calories and weight balanced."
            }
        }
        notificationHelper.showReminderNotification(
            notificationId = TEST_NOTIFICATION_ID,
            title = title,
            message = body
        )
    }

    private fun buildPendingIntent(
        reminderId: Long,
        title: String,
        message: String
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TRIGGER_REMINDER
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_TRIGGER_REMINDER = "com.gugugaga.app.ACTION_TRIGGER_REMINDER"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        private const val TEST_NOTIFICATION_ID = 9999

        fun computeNextTriggerMillis(
            hour: Int,
            minute: Int,
            now: LocalDateTime = LocalDateTime.now(),
            zone: ZoneId = ZoneId.systemDefault(),
            forceNextDay: Boolean = false
        ): Long {
            var target = now.withHour(hour.coerceIn(0, 23))
                .withMinute(minute.coerceIn(0, 59))
                .withSecond(0)
                .withNano(0)
            if (forceNextDay || !target.isAfter(now)) {
                target = target.plusDays(1)
            }
            return target.atZone(zone).toInstant().toEpochMilli()
        }
    }
}
