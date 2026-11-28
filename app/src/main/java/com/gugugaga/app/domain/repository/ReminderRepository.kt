package com.gugugaga.app.domain.repository

import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.WeightGoal
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeReminders(): Flow<List<HealthReminder>>
    suspend fun ensureDefaultReminders(goal: WeightGoal, lang: AppLanguage)
    suspend fun upsertReminder(reminder: HealthReminder, goal: WeightGoal, lang: AppLanguage): Long
    suspend fun toggleReminder(reminder: HealthReminder, enabled: Boolean, goal: WeightGoal, lang: AppLanguage)
    suspend fun deleteReminder(id: Long)
    suspend fun rescheduleAllEnabled(goal: WeightGoal, lang: AppLanguage)
}
