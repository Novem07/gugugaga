package com.vitalpulse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vitalpulse.app.data.local.entity.VitalLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalLogDao {

    @Query("SELECT * FROM vital_logs WHERE epochDay = :epochDay ORDER BY timestampMillis DESC")
    fun observeByDay(epochDay: Long): Flow<List<VitalLogEntity>>

    @Query("SELECT * FROM vital_logs WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY epochDay ASC, timestampMillis ASC")
    fun observeInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<VitalLogEntity>>

    @Query("SELECT COUNT(*) FROM vital_logs")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VitalLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<VitalLogEntity>)

    @Query("DELETE FROM vital_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}
