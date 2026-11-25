package com.vitalpulse.app.data.remote.api

import com.vitalpulse.app.data.remote.dto.VietnameseMealsResponseDto
import retrofit2.http.GET

interface VietnameseMealsApi {

    @GET("vietnamese_meals.json")
    suspend fun fetchMeals(): VietnameseMealsResponseDto

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/Novem07/VitalPulse-Android/main/api/"
    }
}
