package com.gugugaga.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gugugaga.app.domain.model.HealthReminder
import com.gugugaga.app.domain.model.ReminderType

@Entity(tableName = "health_reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val titleVi: String,
    val titleEn: String,
    val customNote: String = "",
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false
) {
    fun toDomain(): HealthReminder = HealthReminder(
        id = id,
        type = runCatching { ReminderType.valueOf(type) }.getOrDefault(ReminderType.CUSTOM),
        titleVi = titleVi,
        titleEn = titleEn,
        customNote = customNote,
        hour = hour,
        minute = minute,
        isEnabled = isEnabled,
        isCustom = isCustom
    )

    companion object {
        fun fromDomain(reminder: HealthReminder): ReminderEntity = ReminderEntity(
            id = reminder.id,
            type = reminder.type.name,
            titleVi = reminder.titleVi,
            titleEn = reminder.titleEn,
            customNote = reminder.customNote,
            hour = reminder.hour,
            minute = reminder.minute,
            isEnabled = reminder.isEnabled,
            isCustom = reminder.isCustom
        )
    }
}
