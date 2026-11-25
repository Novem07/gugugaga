package com.vitalpulse.app.data.repository

import android.content.Context
import com.vitalpulse.app.core.common.AppResult
import com.vitalpulse.app.core.common.safeApiCall
import com.vitalpulse.app.data.local.dao.SavedMealDao
import com.vitalpulse.app.data.local.entity.SavedMealEntity
import com.vitalpulse.app.data.remote.api.VietnameseMealsApi
import com.vitalpulse.app.data.remote.dto.VietnameseMealsResponseDto
import com.vitalpulse.app.domain.model.MealItem
import com.vitalpulse.app.domain.repository.NutritionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NutritionRepositoryImpl @Inject constructor(
    private val mealsApi: VietnameseMealsApi,
    private val savedMealDao: SavedMealDao,
    private val json: Json,
    @ApplicationContext private val context: Context
) : NutritionRepository {

    @Volatile
    private var memoryCache: List<MealItem>? = null

    override fun observeSavedMeals(): Flow<List<MealItem>> {
        return savedMealDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeSavedMealIds(): Flow<Set<String>> {
        return savedMealDao.observeSavedIds().map { it.toSet() }
    }

    override suspend fun getAllMeals(forceRefresh: Boolean): AppResult<List<MealItem>> {
        if (!forceRefresh) {
            memoryCache?.let { return AppResult.Success(it) }
        }

        val remoteResult = safeApiCall {
            val response = mealsApi.fetchMeals()
            response.meals.map { dto -> dto.toDomain(isSaved = savedMealDao.isSaved(dto.id)) }
        }

        return when (remoteResult) {
            is AppResult.Success -> {
                memoryCache = remoteResult.data
                remoteResult
            }
            is AppResult.Error -> {
                // Offline-first resilience: gracefully load bundled JSON asset if offline
                val fallback = loadBundledFallbackMeals()
                if (fallback.isNotEmpty()) {
                    memoryCache = fallback
                    AppResult.Success(fallback)
                } else {
                    remoteResult
                }
            }
        }
    }

    override suspend fun getMealById(mealId: String): AppResult<MealItem> {
        val listResult = getAllMeals(forceRefresh = false)
        return when (listResult) {
            is AppResult.Success -> {
                val found = listResult.data.firstOrNull { it.id == mealId }
                if (found != null) {
                    AppResult.Success(found.copy(isSaved = savedMealDao.isSaved(mealId)))
                } else {
                    AppResult.Error("Không tìm thấy món ăn ($mealId)")
                }
            }
            is AppResult.Error -> listResult
        }
    }

    override suspend fun toggleSaveMeal(meal: MealItem) {
        if (savedMealDao.isSaved(meal.id)) {
            savedMealDao.deleteById(meal.id)
        } else {
            savedMealDao.upsert(SavedMealEntity.fromDomain(meal))
        }
    }

    private suspend fun loadBundledFallbackMeals(): List<MealItem> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.assets.open("vietnamese_meals.json").bufferedReader().use { it.readText() }
            val dto = json.decodeFromString<VietnameseMealsResponseDto>(text)
            dto.meals.map { it.toDomain(isSaved = savedMealDao.isSaved(it.id)) }
        }.getOrDefault(emptyList())
    }
}
