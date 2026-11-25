package com.vitalpulse.app.data.repository

import com.vitalpulse.app.core.common.DateUtils
import com.vitalpulse.app.data.local.dao.VitalLogDao
import com.vitalpulse.app.data.local.entity.VitalLogEntity
import com.vitalpulse.app.domain.model.DailyHealthSummary
import com.vitalpulse.app.domain.model.VitalLog
import com.vitalpulse.app.domain.model.VitalType
import com.vitalpulse.app.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class HealthRepositoryImpl @Inject constructor(
    private val vitalLogDao: VitalLogDao
) : HealthRepository {

    override fun observeLogsForDay(epochDay: Long): Flow<List<VitalLog>> {
        return vitalLogDao.observeByDay(epochDay).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeDailySummaries(
        startEpochDay: Long,
        endEpochDay: Long
    ): Flow<List<DailyHealthSummary>> {
        return vitalLogDao.observeInRange(startEpochDay, endEpochDay).map { entities ->
            val grouped = entities.map { it.toDomain() }.groupBy { it.epochDay }
            (startEpochDay..endEpochDay).map { day ->
                val dayLogs = grouped[day].orEmpty()
                val water = dayLogs.filter { it.type == VitalType.WATER }.sumOf { it.value }.roundToInt()
                val heartRates = dayLogs.filter { it.type == VitalType.HEART_RATE }
                val latestHr = heartRates.maxByOrNull { it.timestampMillis }?.value?.roundToInt()
                val avgHr = if (heartRates.isNotEmpty()) {
                    heartRates.map { it.value }.average().roundToInt()
                } else null
                val sleep = dayLogs.filter { it.type == VitalType.SLEEP }.sumOf { it.value }
                val steps = dayLogs.filter { it.type == VitalType.STEPS }.sumOf { it.value }.roundToInt()
                val calories = dayLogs.filter { it.type == VitalType.MEAL }.sumOf { it.value }.roundToInt()

                DailyHealthSummary(
                    epochDay = day,
                    totalWaterMl = water,
                    latestHeartRateBpm = latestHr,
                    avgHeartRateBpm = avgHr,
                    sleepHours = sleep,
                    totalSteps = steps,
                    totalCaloriesLogged = calories
                )
            }
        }
    }

    override suspend fun addVitalLog(log: VitalLog): Long {
        return vitalLogDao.insert(VitalLogEntity.fromDomain(log))
    }

    override suspend fun deleteVitalLog(id: Long) {
        vitalLogDao.deleteById(id)
    }

    override suspend fun restoreVitalLog(log: VitalLog) {
        vitalLogDao.insert(VitalLogEntity.fromDomain(log))
    }

    override suspend fun ensureSeedDataIfEmpty() {
        if (vitalLogDao.countAll() > 0) return

        val today = DateUtils.todayEpochDay()
        val zone = ZoneId.systemDefault()
        val seedEntries = mutableListOf<VitalLogEntity>()

        // Realistic 7-day sample history so Trends & Dashboard are immediately vivid
        val historicalPatterns = listOf(
            // daysAgo, waterMl, hrBpm, sleepHrs, steps
            SeedDay(6, 1950.0, 74.0, 7.2, 7100.0),
            SeedDay(5, 2250.0, 71.0, 7.8, 8650.0),
            SeedDay(4, 1800.0, 76.0, 6.5, 6200.0),
            SeedDay(3, 2400.0, 69.0, 8.1, 9400.0),
            SeedDay(2, 2100.0, 72.0, 7.5, 8100.0),
            SeedDay(1, 2300.0, 68.0, 7.9, 8950.0)
        )

        for (day in historicalPatterns) {
            val epochDay = today - day.daysAgo
            val baseMillis = LocalDate.ofEpochDay(epochDay)
                .atTime(9, 0)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()

            seedEntries += VitalLogEntity(
                type = VitalType.WATER.name,
                value = day.waterMl,
                unit = "ml",
                note = "Daily hydration",
                epochDay = epochDay,
                timestampMillis = baseMillis + 3_600_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.HEART_RATE.name,
                value = day.hrBpm,
                unit = "bpm",
                note = "Resting morning pulse",
                epochDay = epochDay,
                timestampMillis = baseMillis
            )
            seedEntries += VitalLogEntity(
                type = VitalType.SLEEP.name,
                value = day.sleepHrs,
                unit = "hrs",
                note = "Overnight sleep",
                epochDay = epochDay,
                timestampMillis = baseMillis - 1_800_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.STEPS.name,
                value = day.steps,
                unit = "steps",
                note = "Daily walk & commute",
                epochDay = epochDay,
                timestampMillis = baseMillis + 28_800_000L
            )
        }

        // Today's starter logs
        val now = System.currentTimeMillis()
        seedEntries += VitalLogEntity(
            type = VitalType.SLEEP.name,
            value = 7.5,
            unit = "hrs",
            note = "Restful night",
            epochDay = today,
            timestampMillis = now - 7_200_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.HEART_RATE.name,
            value = 70.0,
            unit = "bpm",
            note = "Morning resting BPM",
            epochDay = today,
            timestampMillis = now - 5_400_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.WATER.name,
            value = 500.0,
            unit = "ml",
            note = "Morning water",
            epochDay = today,
            timestampMillis = now - 3_600_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.WATER.name,
            value = 500.0,
            unit = "ml",
            note = "Midday bottle",
            epochDay = today,
            timestampMillis = now - 1_800_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.STEPS.name,
            value = 5400.0,
            unit = "steps",
            note = "Morning jog & errands",
            epochDay = today,
            timestampMillis = now - 900_000L
        )

        vitalLogDao.insertAll(seedEntries)
    }

    private data class SeedDay(
        val daysAgo: Long,
        val waterMl: Double,
        val hrBpm: Double,
        val sleepHrs: Double,
        val steps: Double
    )
}
