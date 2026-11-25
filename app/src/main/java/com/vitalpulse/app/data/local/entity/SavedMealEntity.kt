package com.vitalpulse.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vitalpulse.app.domain.model.MealSummary

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val thumbnailUrl: String,
    val wellnessTag: String,
    val estimatedCalories: Int,
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): MealSummary = MealSummary(
        id = id,
        name = name,
        category = category,
        area = area,
        thumbnailUrl = thumbnailUrl,
        wellnessTag = wellnessTag,
        estimatedCalories = estimatedCalories,
        isSaved = true
    )

    companion object {
        fun fromDomain(meal: MealSummary): SavedMealEntity = SavedMealEntity(
            id = meal.id,
            name = meal.name,
            category = meal.category,
            area = meal.area,
            thumbnailUrl = meal.thumbnailUrl,
            wellnessTag = meal.wellnessTag,
            estimatedCalories = meal.estimatedCalories
        )
    }
}
