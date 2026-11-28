package com.gugugaga.app.data.repository

import com.gugugaga.app.core.common.DateUtils
import com.gugugaga.app.data.local.dao.VitalLogDao
import com.gugugaga.app.data.local.entity.VitalLogEntity
import com.gugugaga.app.domain.model.DailyHealthSummary
import com.gugugaga.app.domain.model.MealSlot
import com.gugugaga.app.domain.model.VitalLog
import com.gugugaga.app.domain.model.VitalType
import com.gugugaga.app.domain.repository.HealthRepository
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
                val meals = dayLogs.filter { it.type == VitalType.MEAL }
                val calories = meals.sumOf { it.value }.roundToInt()
                val protein = meals.sumOf { it.proteinG }
                val carbs = meals.sumOf { it.carbsG }
                val fat = meals.sumOf { it.fatG }
                val burned = dayLogs.filter { it.type == VitalType.EXERCISE }.sumOf { it.value }.roundToInt()
                val latestWeight = dayLogs
                    .filter { it.type == VitalType.WEIGHT }
                    .maxByOrNull { it.timestampMillis }
                    ?.value

                DailyHealthSummary(
                    epochDay = day,
                    totalWaterMl = water,
                    latestHeartRateBpm = latestHr,
                    avgHeartRateBpm = avgHr,
                    sleepHours = sleep,
                    totalSteps = steps,
                    totalCaloriesLogged = calories,
                    totalCaloriesBurned = burned,
                    totalProteinG = protein,
                    totalCarbsG = carbs,
                    totalFatG = fat,
                    latestWeightKg = latestWeight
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

        val historicalPatterns = listOf(
            SeedDay(6, 1950.0, 74.0, 7.2, 7100.0, 2150.0, 240.0, 63.8),
            SeedDay(5, 2250.0, 71.0, 7.8, 8650.0, 2320.0, 310.0, 63.6),
            SeedDay(4, 1800.0, 76.0, 6.5, 6200.0, 2480.0, 180.0, 63.5),
            SeedDay(3, 2400.0, 69.0, 8.1, 9400.0, 2210.0, 350.0, 63.4),
            SeedDay(2, 2100.0, 72.0, 7.5, 8100.0, 2290.0, 260.0, 63.2),
            SeedDay(1, 2300.0, 68.0, 7.9, 8950.0, 2180.0, 290.0, 63.1)
        )

        for (day in historicalPatterns) {
            val epochDay = today - day.daysAgo
            val baseMillis = LocalDate.ofEpochDay(epochDay)
                .atTime(8, 30)
                .atZone(zone)
                .toInstant()
                .toEpochMilli()

            seedEntries += VitalLogEntity(
                type = VitalType.WATER.name,
                value = day.waterMl,
                unit = "ml",
                note = "Nước uống trong ngày",
                epochDay = epochDay,
                timestampMillis = baseMillis + 3_600_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.HEART_RATE.name,
                value = day.hrBpm,
                unit = "bpm",
                note = "Nhịp tim nghỉ sáng",
                epochDay = epochDay,
                timestampMillis = baseMillis
            )
            seedEntries += VitalLogEntity(
                type = VitalType.SLEEP.name,
                value = day.sleepHrs,
                unit = "giờ",
                note = "Giấc ngủ qua đêm",
                epochDay = epochDay,
                timestampMillis = baseMillis - 1_800_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.STEPS.name,
                value = day.steps,
                unit = "bước",
                note = "Đi bộ trong ngày",
                epochDay = epochDay,
                timestampMillis = baseMillis + 28_800_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.MEAL.name,
                value = day.caloriesIn,
                unit = "kcal",
                note = "Tổng bữa ăn trong ngày",
                epochDay = epochDay,
                timestampMillis = baseMillis + 14_400_000L,
                proteinG = (day.caloriesIn * 0.26 / 4.0).roundToInt(),
                carbsG = (day.caloriesIn * 0.45 / 4.0).roundToInt(),
                fatG = (day.caloriesIn * 0.29 / 9.0).roundToInt(),
                mealSlot = MealSlot.LUNCH.name
            )
            seedEntries += VitalLogEntity(
                type = VitalType.EXERCISE.name,
                value = day.caloriesBurned,
                unit = "kcal",
                note = "Đi bộ / Tập luyện",
                epochDay = epochDay,
                timestampMillis = baseMillis + 32_400_000L
            )
            seedEntries += VitalLogEntity(
                type = VitalType.WEIGHT.name,
                value = day.weightKg,
                unit = "kg",
                note = "Cân nặng buổi sáng",
                epochDay = epochDay,
                timestampMillis = baseMillis - 900_000L
            )
        }

        // Starter entries for today (steps start at 0 so real hardware sensor counts cleanly!)
        val now = System.currentTimeMillis()
        seedEntries += VitalLogEntity(
            type = VitalType.WEIGHT.name,
            value = 63.0,
            unit = "kg",
            note = "Cân nặng buổi sáng",
            epochDay = today,
            timestampMillis = now - 9_000_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.SLEEP.name,
            value = 7.5,
            unit = "giờ",
            note = "Ngủ ngon",
            epochDay = today,
            timestampMillis = now - 7_200_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.HEART_RATE.name,
            value = 70.0,
            unit = "bpm",
            note = "Nhịp tim nghỉ sáng",
            epochDay = today,
            timestampMillis = now - 5_400_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.MEAL.name,
            value = 380.0,
            unit = "kcal",
            note = "Phở gà ta ít béo",
            epochDay = today,
            timestampMillis = now - 4_500_000L,
            proteinG = 32,
            carbsG = 46,
            fatG = 7,
            mealSlot = MealSlot.BREAKFAST.name
        )
        seedEntries += VitalLogEntity(
            type = VitalType.WATER.name,
            value = 500.0,
            unit = "ml",
            note = "Nước buổi sáng",
            epochDay = today,
            timestampMillis = now - 3_600_000L
        )
        seedEntries += VitalLogEntity(
            type = VitalType.MEAL.name,
            value = 440.0,
            unit = "kcal",
            note = "Cơm gạo lứt ức gà áp chảo",
            epochDay = today,
            timestampMillis = now - 2_400_000L,
            proteinG = 38,
            carbsG = 48,
            fatG = 10,
            mealSlot = MealSlot.LUNCH.name
        )
        seedEntries += VitalLogEntity(
            type = VitalType.WATER.name,
            value = 500.0,
            unit = "ml",
            note = "Nước buổi trưa",
            epochDay = today,
            timestampMillis = now - 1_800_000L
        )

        vitalLogDao.insertAll(seedEntries)
    }

    private data class SeedDay(
        val daysAgo: Long,
        val waterMl: Double,
        val hrBpm: Double,
        val sleepHrs: Double,
        val steps: Double,
        val caloriesIn: Double,
        val caloriesBurned: Double,
        val weightKg: Double
    )
}
