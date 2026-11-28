package com.gugugaga.app.domain.repository

import com.gugugaga.app.core.common.AppResult
import com.gugugaga.app.domain.model.MealItem
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeSavedMeals(): Flow<List<MealItem>>
    fun observeSavedMealIds(): Flow<Set<String>>
    suspend fun getAllMeals(forceRefresh: Boolean = false): AppResult<List<MealItem>>
    suspend fun getMealById(mealId: String): AppResult<MealItem>
    suspend fun toggleSaveMeal(meal: MealItem)
}
