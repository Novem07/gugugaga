package com.vitalpulse.app.domain.model

data class MealSummary(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String,
    val wellnessTag: String,
    val estimatedCalories: Int,
    val isSaved: Boolean = false
)

data class IngredientItem(
    val name: String,
    val measure: String
)

data class MealDetail(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val instructions: String,
    val thumbnailUrl: String,
    val ingredients: List<IngredientItem>,
    val youtubeUrl: String?,
    val wellnessTag: String,
    val estimatedCalories: Int,
    val isSaved: Boolean = false
)
