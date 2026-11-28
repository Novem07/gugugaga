package com.gugugaga.app.core.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val profile = userPreferencesRepository.userProfile.first()
                reminderRepository.rescheduleAllEnabled(profile.weightGoal, profile.language)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
