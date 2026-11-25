package com.vitalpulse.app.data.repository

import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.core.common.safeApiCall
import com.vitalpulse.app.data.local.dao.SavedMealDao
import com.vitalpulse.app.data.local.entity.SavedMealEntity
import com.vitalpulse.app.data.remote.api.MealDbApi
import com.vitalpulse.app.domain.model.MealDetail
import com.vitalpulse.app.domain.model.MealSummary
import com.vitalpulse.app.domain.repository.NutritionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionRepositoryImpl @Inject constructor(
    private val mealDbApi: MealDbApi,
    private val savedMealDao: SavedMealDao
) : NutritionRepository {

    override fun observeSavedMeals(): Flow<List<MealSummary>> {
        return savedMealDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeSavedMealIds(): Flow<Set<String>> {
        return savedMealDao.observeSavedIds().map { it.toSet() }
    }

    override suspend fun searchMeals(query: String): AppResult<List<MealSummary>> = safeApiCall {
        val response = mealDbApi.searchMeals(query.trim())
        response.meals.orEmpty().map { dto ->
            dto.toSummary(isSaved = savedMealDao.isSaved(dto.id))
        }
    }

    override suspend fun getMealsByCategory(category: String): AppResult<List<MealSummary>> = safeApiCall {
        val response = mealDbApi.filterByCategory(category)
        response.meals.orEmpty().map { dto ->
            dto.toSummary(fallbackCategory = category, isSaved = savedMealDao.isSaved(dto.id))
        }
    }

    override suspend fun getMealDetail(mealId: String): AppResult<MealDetail> = safeApiCall {
        val response = mealDbApi.lookupMealById(mealId)
        val meal = response.meals?.firstOrNull()
            ?: throw IllegalStateException("Meal details not found for id=$mealId")
        meal.toDetail(isSaved = savedMealDao.isSaved(meal.id))
    }

    override suspend fun toggleSaveMeal(meal: MealSummary) {
        if (savedMealDao.isSaved(meal.id)) {
            savedMealDao.deleteById(meal.id)
        } else {
            savedMealDao.upsert(SavedMealEntity.fromDomain(meal))
        }
    }
}
