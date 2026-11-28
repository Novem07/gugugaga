package com.gugugaga.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType

@Entity(tableName = "vital_logs")
data class VitalLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val value: Double,
    val unit: String,
    val note: String,
    val epochDay: Long,
    val timestampMillis: Long,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val mealSlot: String = ""
) {
    fun toDomain(): VitalLog = VitalLog(
        id = id,
        type = runCatching { VitalType.valueOf(type) }.getOrDefault(VitalType.WATER),
        value = value,
        unit = unit,
        note = note,
        epochDay = epochDay,
        timestampMillis = timestampMillis,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        mealSlot = mealSlot.takeIf { it.isNotBlank() }?.let {
            runCatching { MealSlot.valueOf(it) }.getOrNull()
        }
    )

    companion object {
        fun fromDomain(log: VitalLog): VitalLogEntity = VitalLogEntity(
            id = log.id,
            type = log.type.name,
            value = log.value,
            unit = log.unit,
            note = log.note,
            epochDay = log.epochDay,
            timestampMillis = log.timestampMillis,
            proteinG = log.proteinG,
            carbsG = log.carbsG,
            fatG = log.fatG,
            mealSlot = log.mealSlot?.name.orEmpty()
        )
    }
}
