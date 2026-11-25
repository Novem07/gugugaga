package com.vitalpulse.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vitalpulse.app.domain.model.VitalLog
import com.vitalpulse.app.domain.model.VitalType

@Entity(tableName = "vital_logs")
data class VitalLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val value: Double,
    val unit: String,
    val note: String,
    val epochDay: Long,
    val timestampMillis: Long
) {
    fun toDomain(): VitalLog = VitalLog(
        id = id,
        type = runCatching { VitalType.valueOf(type) }.getOrDefault(VitalType.WATER),
        value = value,
        unit = unit,
        note = note,
        epochDay = epochDay,
        timestampMillis = timestampMillis
    )

    companion object {
        fun fromDomain(log: VitalLog): VitalLogEntity = VitalLogEntity(
            id = log.id,
            type = log.type.name,
            value = log.value,
            unit = log.unit,
            note = log.note,
            epochDay = log.epochDay,
            timestampMillis = log.timestampMillis
        )
    }
}
