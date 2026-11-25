package com.vitalpulse.app.domain.repository

import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.VitalLog
import kotlinx.coroutines.flow.Flow

interface HealthRepository {
    fun observeLogsForDay(epochDay: Long): Flow<List<VitalLog>>
    fun observeDailySummaries(startEpochDay: Long, endEpochDay: Long): Flow<List<DailyHealthSummary>>
    suspend fun addVitalLog(log: VitalLog): Long
    suspend fun deleteVitalLog(id: Long)
    suspend fun restoreVitalLog(log: VitalLog)
    suspend fun ensureSeedDataIfEmpty()
}
