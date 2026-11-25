package com.vitalpulse.app.data.remote.dto

import com.vitalpulse.app.domain.model.IngredientItem
import com.vitalpulse.app.domain.model.MealDetail
import com.vitalpulse.app.domain.model.MealSummary
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.abs

@Serializable
data class MealListResponseDto(
    @SerialName("meals")
    val meals: List<MealDto>? = null
)

@Serializable
data class MealDto(
    @SerialName("idMeal") val id: String,
    @SerialName("strMeal") val name: String,
    @SerialName("strCategory") val category: String? = null,
    @SerialName("strArea") val area: String? = null,
    @SerialName("strInstructions") val instructions: String? = null,
    @SerialName("strMealThumb") val thumbnailUrl: String? = null,
    @SerialName("strYoutube") val youtubeUrl: String? = null,
    @SerialName("strIngredient1") val ing1: String? = null,
    @SerialName("strIngredient2") val ing2: String? = null,
    @SerialName("strIngredient3") val ing3: String? = null,
    @SerialName("strIngredient4") val ing4: String? = null,
    @SerialName("strIngredient5") val ing5: String? = null,
    @SerialName("strIngredient6") val ing6: String? = null,
    @SerialName("strIngredient7") val ing7: String? = null,
    @SerialName("strIngredient8") val ing8: String? = null,
    @SerialName("strIngredient9") val ing9: String? = null,
    @SerialName("strIngredient10") val ing10: String? = null,
    @SerialName("strIngredient11") val ing11: String? = null,
    @SerialName("strIngredient12") val ing12: String? = null,
    @SerialName("strMeasure1") val meas1: String? = null,
    @SerialName("strMeasure2") val meas2: String? = null,
    @SerialName("strMeasure3") val meas3: String? = null,
    @SerialName("strMeasure4") val meas4: String? = null,
    @SerialName("strMeasure5") val meas5: String? = null,
    @SerialName("strMeasure6") val meas6: String? = null,
    @SerialName("strMeasure7") val meas7: String? = null,
    @SerialName("strMeasure8") val meas8: String? = null,
    @SerialName("strMeasure9") val meas9: String? = null,
    @SerialName("strMeasure10") val meas10: String? = null,
    @SerialName("strMeasure11") val meas11: String? = null,
    @SerialName("strMeasure12") val meas12: String? = null
) {
    fun toSummary(fallbackCategory: String = "Balanced", isSaved: Boolean = false): MealSummary {
        val resolvedCategory = category?.takeIf { it.isNotBlank() } ?: fallbackCategory
        return MealSummary(
            id = id,
            name = name.trim(),
            category = resolvedCategory,
            area = area?.takeIf { it.isNotBlank() } ?: "Global",
            thumbnailUrl = thumbnailUrl.orEmpty(),
            wellnessTag = deriveWellnessTag(resolvedCategory),
            estimatedCalories = estimateCalories(id, resolvedCategory),
            isSaved = isSaved
        )
    }

    fun toDetail(isSaved: Boolean = false): MealDetail {
        val resolvedCategory = category?.takeIf { it.isNotBlank() } ?: "Balanced"
        val pairs = listOf(
            ing1 to meas1, ing2 to meas2, ing3 to meas3, ing4 to meas4,
            ing5 to meas5, ing6 to meas6, ing7 to meas7, ing8 to meas8,
            ing9 to meas9, ing10 to meas10, ing11 to meas11, ing12 to meas12
        )
        val ingredients = pairs.mapNotNull { (ing, meas) ->
            val cleanIng = ing?.trim().orEmpty()
            if (cleanIng.isBlank()) null
            else IngredientItem(name = cleanIng, measure = meas?.trim().orEmpty())
        }

        return MealDetail(
            id = id,
            name = name.trim(),
            category = resolvedCategory,
            area = area?.takeIf { it.isNotBlank() } ?: "Global",
            instructions = instructions?.trim().orEmpty(),
            thumbnailUrl = thumbnailUrl.orEmpty(),
            ingredients = ingredients,
            youtubeUrl = youtubeUrl?.takeIf { it.isNotBlank() },
            wellnessTag = deriveWellnessTag(resolvedCategory),
            estimatedCalories = estimateCalories(id, resolvedCategory),
            isSaved = isSaved
        )
    }

    private fun deriveWellnessTag(cat: String): String = when (cat.lowercase()) {
        "seafood" -> "Omega-3 Rich"
        "chicken" -> "High Protein"
        "vegetarian", "vegan" -> "Plant Powered"
        "breakfast" -> "Morning Energy"
        "side" -> "Light & Fresh"
        else -> "Balanced Fuel"
    }

    private fun estimateCalories(mealId: String, cat: String): Int {
        val base = when (cat.lowercase()) {
            "side", "vegan" -> 280
            "vegetarian", "breakfast" -> 360
            "seafood" -> 420
            "chicken" -> 480
            else -> 440
        }
        val offset = (abs(mealId.hashCode()) % 14) * 10
        return base + offset
    }
}
