package com.gugugaga.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gugugaga.app.data.local.dao.ReminderDao
import com.gugugaga.app.data.local.dao.SavedMealDao
import com.gugugaga.app.data.local.dao.VitalLogDao
import com.gugugaga.app.data.local.entity.ReminderEntity
import com.gugugaga.app.data.local.entity.SavedMealEntity
import com.gugugaga.app.data.local.entity.VitalLogEntity

@Database(
    entities = [VitalLogEntity::class, SavedMealEntity::class, ReminderEntity::class],
    version = 3,
    exportSchema = false
)
abstract class GugugagaDatabase : RoomDatabase() {
    abstract fun vitalLogDao(): VitalLogDao
    abstract fun savedMealDao(): SavedMealDao
    abstract fun reminderDao(): ReminderDao
}
