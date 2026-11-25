package com.vitalpulse.app.core.di

import com.vitalpulse.app.core.analytics.AnalyticsTracker
import com.vitalpulse.app.core.analytics.DefaultAnalyticsTracker
import com.vitalpulse.app.data.preferences.UserPreferencesRepositoryImpl
import com.vitalpulse.app.data.repository.HealthRepositoryImpl
import com.vitalpulse.app.data.repository.NutritionRepositoryImpl
import com.vitalpulse.app.domain.repository.HealthRepository
import com.vitalpulse.app.domain.repository.NutritionRepository
import com.vitalpulse.app.domain.repository.UserPreferencesRepository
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
    abstract fun bindAnalyticsTracker(impl: DefaultAnalyticsTracker): AnalyticsTracker
}
