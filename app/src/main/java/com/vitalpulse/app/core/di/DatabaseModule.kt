package com.vitalpulse.app.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.vitalpulse.app.data.local.VitalPulseDatabase
import com.vitalpulse.app.data.local.dao.SavedMealDao
import com.vitalpulse.app.data.local.dao.VitalLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vitalpulse_preferences"
)

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VitalPulseDatabase {
        return Room.databaseBuilder(
            context,
            VitalPulseDatabase::class.java,
            "vitalpulse.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideVitalLogDao(db: VitalPulseDatabase): VitalLogDao = db.vitalLogDao()

    @Provides
    fun provideSavedMealDao(db: VitalPulseDatabase): SavedMealDao = db.savedMealDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.userPreferencesDataStore
    }
}
