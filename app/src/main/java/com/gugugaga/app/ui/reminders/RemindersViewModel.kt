package com.gugugaga.app.ui.reminders

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.reminder.ReminderNotificationHelper
import com.gugugaga.app.core.reminder.ReminderScheduler
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.ReminderType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class RemindersUiState(
    val reminders: List<HealthReminder> = emptyList(),
    val weightGoal: WeightGoal = WeightGoal.MAINTAIN,
    val language: AppLanguage = AppLanguage.VI,
    val hasNotificationPermission: Boolean = true
)

@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val notificationHelper: ReminderNotificationHelper,
    private val reminderScheduler: ReminderScheduler,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val permissionGranted = MutableStateFlow(notificationHelper.hasNotificationPermission())

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    val uiState: StateFlow<RemindersUiState> = combine(
        reminderRepository.observeReminders(),
        userPreferencesRepository.userProfile,
        permissionGranted
    ) { reminders, profile, hasPerm ->
        RemindersUiState(
            reminders = reminders,
            weightGoal = profile.weightGoal,
            language = profile.language,
            hasNotificationPermission = hasPerm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemindersUiState(hasNotificationPermission = permissionGranted.value)
    )

    fun onScreenVisible() {
        permissionGranted.value = notificationHelper.hasNotificationPermission()
        analyticsTracker.trackScreen("reminders_settings")
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        permissionGranted.value = granted
        val state = uiState.value
        val isVi = state.language == AppLanguage.VI
        viewModelScope.launch {
            if (granted) {
                reminderRepository.rescheduleAllEnabled(state.weightGoal, state.language)
            }
            _messages.send(
                if (granted) {
                    if (isVi) "Đã bật thông báo nhắc nhở Gugugaga" else "Notifications enabled"
                } else {
                    if (isVi) "Chưa cấp quyền thông báo" else "Notification permission denied"
                }
            )
        }
    }

    fun toggleReminder(reminder: HealthReminder, enabled: Boolean) {
        val state = uiState.value
        viewModelScope.launch {
            reminderRepository.toggleReminder(reminder, enabled, state.weightGoal, state.language)
            analyticsTracker.trackEvent(
                "reminder_toggled",
                mapOf("type" to reminder.type.name, "enabled" to enabled.toString())
            )
        }
    }

    fun saveReminder(
        existing: HealthReminder?,
        title: String,
        customNote: String,
        hour: Int,
        minute: Int
    ) {
        val state = uiState.value
        val isVi = state.language == AppLanguage.VI
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val trimmedTitle = title.trim()

        val reminder = if (existing != null) {
            existing.copy(
                titleVi = if (existing.isCustom && trimmedTitle.isNotBlank()) trimmedTitle else existing.titleVi,
                titleEn = if (existing.isCustom && trimmedTitle.isNotBlank()) trimmedTitle else existing.titleEn,
                customNote = customNote.trim(),
                hour = safeHour,
                minute = safeMinute
            )
        } else {
            val label = trimmedTitle.ifBlank { if (isVi) "Lời nhắc mới" else "Custom Reminder" }
            HealthReminder(
                type = ReminderType.CUSTOM,
                titleVi = label,
                titleEn = label,
                customNote = customNote.trim(),
                hour = safeHour,
                minute = safeMinute,
                isEnabled = true,
                isCustom = true
            )
        }

        viewModelScope.launch {
            reminderRepository.upsertReminder(reminder, state.weightGoal, state.language)
            analyticsTracker.trackEvent("reminder_saved", mapOf("time" to reminder.formattedTime))
            _messages.send(
                if (isVi) "Đã lưu lời nhắc lúc ${reminder.formattedTime}"
                else "Saved reminder for ${reminder.formattedTime}"
            )
        }
    }

    fun deleteReminder(reminder: HealthReminder) {
        val isVi = uiState.value.language == AppLanguage.VI
        viewModelScope.launch {
            reminderRepository.deleteReminder(reminder.id)
            analyticsTracker.trackEvent("reminder_deleted", mapOf("id" to reminder.id.toString()))
            _messages.send(if (isVi) "Đã xóa lời nhắc" else "Reminder deleted")
        }
    }

    fun sendTestNotification() {
        val state = uiState.value
        val isVi = state.language == AppLanguage.VI
        if (!notificationHelper.hasNotificationPermission()) {
            viewModelScope.launch {
                _messages.send(
                    if (isVi) "Hãy cấp quyền thông báo trước khi gửi thử"
                    else "Please grant notification permission first"
                )
            }
            return
        }
        reminderScheduler.sendTestNotification(state.weightGoal, state.language)
        analyticsTracker.trackEvent("reminder_test_sent")
        viewModelScope.launch {
            _messages.send(if (isVi) "Đã gửi thông báo thử!" else "Test notification sent!")
        }
    }
}
