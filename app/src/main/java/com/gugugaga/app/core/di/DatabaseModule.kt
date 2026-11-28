package com.gugugaga.app.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.gugugaga.app.data.local.GugugagaDatabase
import com.gugugaga.app.data.local.dao.ReminderDao
import com.gugugaga.app.data.local.dao.SavedMealDao
import com.gugugaga.app.data.local.dao.VitalLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gugugaga_preferences"
)

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GugugagaDatabase {
        return Room.databaseBuilder(
            context,
            GugugagaDatabase::class.java,
            "gugugaga.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideVitalLogDao(db: GugugagaDatabase): VitalLogDao = db.vitalLogDao()

    @Provides
    fun provideSavedMealDao(db: GugugagaDatabase): SavedMealDao = db.savedMealDao()

    @Provides
    fun provideReminderDao(db: GugugagaDatabase): ReminderDao = db.reminderDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.userPreferencesDataStore
    }
}
