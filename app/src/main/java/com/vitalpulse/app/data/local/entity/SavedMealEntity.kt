package com.vitalpulse.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vitalpulse.app.domain.model.MealCategory
import com.vitalpulse.app.domain.model.MealItem

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey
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
    val ingredientsViSerialized: String,
    val ingredientsEnSerialized: String,
    val stepsVi: String,
    val stepsEn: String,
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): MealItem = MealItem(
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
        ingredientsVi = ingredientsViSerialized.split(DELIMITER).filter { it.isNotBlank() },
        ingredientsEn = ingredientsEnSerialized.split(DELIMITER).filter { it.isNotBlank() },
        stepsVi = stepsVi,
        stepsEn = stepsEn,
        isSaved = true
    )

    companion object {
        private const val DELIMITER = "|||"

        fun fromDomain(meal: MealItem): SavedMealEntity = SavedMealEntity(
            id = meal.id,
            category = meal.category.name,
            nameVi = meal.nameVi,
            nameEn = meal.nameEn,
            regionVi = meal.regionVi,
            regionEn = meal.regionEn,
            tagVi = meal.tagVi,
            tagEn = meal.tagEn,
            calories = meal.calories,
            proteinG = meal.proteinG,
            carbsG = meal.carbsG,
            fatG = meal.fatG,
            imageUrl = meal.imageUrl,
            ingredientsViSerialized = meal.ingredientsVi.joinToString(DELIMITER),
            ingredientsEnSerialized = meal.ingredientsEn.joinToString(DELIMITER),
            stepsVi = meal.stepsVi,
            stepsEn = meal.stepsEn
        )
    }
}
