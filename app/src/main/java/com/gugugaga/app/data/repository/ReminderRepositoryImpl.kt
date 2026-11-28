package com.gugugaga.app.data.repository

import com.gugugaga.app.core.reminder.ReminderScheduler
import com.gugugaga.app.data.local.dao.ReminderDao
import com.gugugaga.app.data.local.entity.ReminderEntity
import com.gugugaga.app.domain.model.AppLanguage
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.ReminderType
import com.gugugaga.app.domain.model.WeightGoal
import com.gugugaga.app.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler
) : ReminderRepository {

    override fun observeReminders(): Flow<List<HealthReminder>> {
        return reminderDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun ensureDefaultReminders(goal: WeightGoal, lang: AppLanguage) {
        if (reminderDao.countAll() > 0) return

        val defaults = listOf(
            ReminderEntity(
                type = ReminderType.WEIGH_IN.name,
                titleVi = "Cân nặng buổi sáng",
                titleEn = "Morning Weigh-In",
                hour = 7,
                minute = 0,
                isEnabled = true
            ),
            ReminderEntity(
                type = ReminderType.BREAKFAST.name,
                titleVi = "Nhắc bữa sáng",
                titleEn = "Breakfast Reminder",
                hour = 7,
                minute = 30,
                isEnabled = true
            ),
            ReminderEntity(
                type = ReminderType.WATER.name,
                titleVi = "Uống nước buổi sáng",
                titleEn = "Morning Hydration",
                hour = 10,
                minute = 0,
                isEnabled = true
            ),
            ReminderEntity(
                type = ReminderType.LUNCH.name,
                titleVi = "Nhắc bữa trưa",
                titleEn = "Lunch Reminder",
                hour = 12,
                minute = 0,
                isEnabled = true
            ),
            ReminderEntity(
                type = ReminderType.SNACK.name,
                titleVi = "Bữa phụ buổi chiều",
                titleEn = "Afternoon Snack",
                hour = 15,
                minute = 30,
                isEnabled = goal == WeightGoal.GAIN
            ),
            ReminderEntity(
                type = ReminderType.DINNER.name,
                titleVi = "Nhắc bữa tối",
                titleEn = "Dinner Reminder",
                hour = 18,
                minute = 30,
                isEnabled = true
            ),
            ReminderEntity(
                type = ReminderType.CALORIE_REVIEW.name,
                titleVi = "Tổng kết calo trong ngày",
                titleEn = "Evening Calorie Review",
                hour = 20,
                minute = 30,
                isEnabled = true
            )
        )
        reminderDao.insertAll(defaults)
        rescheduleAllEnabled(goal, lang)
    }

    override suspend fun upsertReminder(
        reminder: HealthReminder,
        goal: WeightGoal,
        lang: AppLanguage
    ): Long {
        val savedId = if (reminder.id == 0L) {
            reminderDao.insert(ReminderEntity.fromDomain(reminder))
        } else {
            reminderDao.update(ReminderEntity.fromDomain(reminder))
            reminder.id
        }
        val persisted = reminder.copy(id = savedId)
        if (persisted.isEnabled) {
            reminderScheduler.schedule(persisted, goal, lang)
        } else {
            reminderScheduler.cancel(savedId)
        }
        return savedId
    }

    override suspend fun toggleReminder(
        reminder: HealthReminder,
        enabled: Boolean,
        goal: WeightGoal,
        lang: AppLanguage
    ) {
        val updated = reminder.copy(isEnabled = enabled)
        reminderDao.update(ReminderEntity.fromDomain(updated))
        if (enabled) {
            reminderScheduler.schedule(updated, goal, lang)
        } else {
            reminderScheduler.cancel(updated.id)
        }
    }

    override suspend fun deleteReminder(id: Long) {
        reminderScheduler.cancel(id)
        reminderDao.deleteById(id)
    }

    override suspend fun rescheduleAllEnabled(goal: WeightGoal, lang: AppLanguage) {
        val all = reminderDao.getAll().map { it.toDomain() }
        all.forEach { reminder ->
            if (reminder.isEnabled) {
                reminderScheduler.schedule(reminder, goal, lang)
            } else {
                reminderScheduler.cancel(reminder.id)
            }
        }
    }
}
