package com.gugugaga.app.core.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gugugaga.app.data.local.dao.ReminderDao
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var notificationHelper: ReminderNotificationHelper
    @Inject lateinit var reminderDao: ReminderDao
    @Inject lateinit var userPreferencesRepository: UserPreferencesRepository
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val fallbackTitle = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE).orEmpty()
        val fallbackMessage = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE).orEmpty()

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val profile = userPreferencesRepository.userProfile.first()
                val entity = if (reminderId > 0L) reminderDao.getById(reminderId) else null
                if (entity != null) {
                    val reminder = entity.toDomain()
                    if (reminder.isEnabled) {
                        notificationHelper.showReminderNotification(
                            notificationId = reminder.id.toInt(),
                            title = reminder.title(profile.language),
                            message = reminder.message(profile.weightGoal, profile.language)
                        )
                        reminderScheduler.schedule(
                            reminder = reminder,
                            goal = profile.weightGoal,
                            lang = profile.language,
                            forceNextDay = true
                        )
                    }
                } else if (fallbackTitle.isNotBlank()) {
                    notificationHelper.showReminderNotification(
                        notificationId = reminderId.toInt(),
                        title = fallbackTitle,
                        message = fallbackMessage
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
