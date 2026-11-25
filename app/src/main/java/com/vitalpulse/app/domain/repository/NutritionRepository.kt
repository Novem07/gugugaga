package com.vitalpulse.app.domain.repository

import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.domain.model.MealItem
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeSavedMeals(): Flow<List<MealItem>>
    fun observeSavedMealIds(): Flow<Set<String>>
    suspend fun getAllMeals(forceRefresh: Boolean = false): AppResult<List<MealItem>>
    suspend fun getMealById(mealId: String): AppResult<MealItem>
    suspend fun toggleSaveMeal(meal: MealItem)
}
