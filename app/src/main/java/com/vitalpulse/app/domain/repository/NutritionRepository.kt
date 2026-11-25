package com.vitalpulse.app.domain.repository

import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.domain.model.MealDetail
import com.vitalpulse.app.domain.model.MealSummary
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeSavedMeals(): Flow<List<MealSummary>>
    fun observeSavedMealIds(): Flow<Set<String>>
    suspend fun searchMeals(query: String): AppResult<List<MealSummary>>
    suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>>
    suspend fun getMealDetail(mealId: String): AppResult<MealDetail>
    suspend fun toggleSaveMeal(meal: MealSummary)
}
