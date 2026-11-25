package com.vitalpulse.app.data.remote.dto

import com.vitalpulse.app.domain.model.MealCategory
import com.vitalpulse.app.domain.model.MealItem
import kotlinx.serialization.Serializable

@Serializable
data class VietnameseMealsResponseDto(
    val version: Int = 1,
    val meals: List<VietnameseMealDto> = emptyList()
)

@Serializable
data class VietnameseMealDto(
    val id: String,
    val category: String,
    val nameVi: String,
    val nameEn: String,
    val regionVi: String,
    val regionEn: String,
    val tagVi: String,
    val tagEn: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val imageUrl: String,
    val ingredientsVi: List<String> = emptyList(),
    val ingredientsEn: List<String> = emptyList(),
    val stepsVi: String = "",
    val stepsEn: String = ""
) {
    fun toDomain(isSaved: Boolean = false): MealItem = MealItem(
        id = id,
        category = runCatching { MealCategory.valueOf(category) }.getOrDefault(MealCategory.MAIN),
        nameVi = nameVi,
        nameEn = nameEn,
        regionVi = regionVi,
        regionEn = regionEn,
        tagVi = tagVi,
        tagEn = tagEn,
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        imageUrl = imageUrl,
        ingredientsVi = ingredientsVi,
        ingredientsEn = ingredientsEn,
        stepsVi = stepsVi,
        stepsEn = stepsEn,
        isSaved = isSaved
    )
}
