package com.vitalpulse.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vitalpulse.app.data.local.dao.SavedMealDao
import com.vitalpulse.app.data.local.dao.VitalLogDao
import com.vitalpulse.app.data.local.entity.SavedMealEntity
import com.vitalpulse.app.data.local.entity.VitalLogEntity

@Database(
    entities = [VitalLogEntity::class, SavedMealEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VitalPulseDatabase : RoomDatabase() {
    abstract fun vitalLogDao(): VitalLogDao
    abstract fun savedMealDao(): SavedMealDao
}
