package com.vitalpulse.app.data.remote.api

import com.vitalpulse.app.data.remote.dto.MealListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {

    @GET("search.php")
    suspend fun searchMeals(@Query("s") query: String): MealListResponseDto

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealListResponseDto

    @GET("lookup.php")
    suspend fun lookupMealById(@Query("i") mealId: String): MealListResponseDto

    companion object {
        const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
    }
}
