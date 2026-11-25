package com.vitalpulse.app.domain.model

import androidx.compose.runtime.Immutable

enum class MealCategory {
    ALL, BREAKFAST, MAIN, SOUP, LIGHT, DRINK, SAVED
}

@Immutable
data class MealItem(
    val id: String,
    val category: MealCategory,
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
    val ingredientsVi: List<String>,
    val ingredientsEn: List<String>,
    val stepsVi: String,
    val stepsEn: String,
    val isSaved: Boolean = false
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.VI) nameVi else nameEn
    fun region(lang: AppLanguage): String = if (lang == AppLanguage.VI) regionVi else regionEn
    fun tag(lang: AppLanguage): String = if (lang == AppLanguage.VI) tagVi else tagEn
    fun ingredients(lang: AppLanguage): List<String> = if (lang == AppLanguage.VI) ingredientsVi else ingredientsEn
    fun steps(lang: AppLanguage): String = if (lang == AppLanguage.VI) stepsVi else stepsEn
}
