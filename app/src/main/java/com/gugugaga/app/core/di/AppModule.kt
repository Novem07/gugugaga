package com.gugugaga.app.core.di

import com.gugugaga.app.core.analytics.AnalyticsTracker
import com.gugugaga.app.core.analytics.DefaultAnalyticsTracker
import com.gugugaga.app.data.preferences.UserPreferencesRepositoryImpl
import com.gugugaga.app.data.repository.HealthRepositoryImpl
import com.gugugaga.app.data.repository.NutritionRepositoryImpl
import com.gugugaga.app.data.repository.ReminderRepositoryImpl
import com.gugugaga.app.domain.repository.HealthRepository
import com.gugugaga.app.domain.repository.NutritionRepository
import com.gugugaga.app.domain.repository.ReminderRepository
import com.gugugaga.app.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindHealthRepository(impl: HealthRepositoryImpl): HealthRepository

    @Binds
    @Singleton
    abstract fun bindNutritionRepository(impl: NutritionRepositoryImpl): NutritionRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsTracker(impl: DefaultAnalyticsTracker): AnalyticsTracker
}
