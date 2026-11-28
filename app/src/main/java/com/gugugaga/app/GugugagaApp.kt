package com.gugugaga.app

import android.app.Application
import com.gugugaga.app.core.reminder.ReminderNotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class GugugagaApp : Application() {

    @Inject lateinit var notificationHelper: ReminderNotificationHelper

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannel()
    }
}
