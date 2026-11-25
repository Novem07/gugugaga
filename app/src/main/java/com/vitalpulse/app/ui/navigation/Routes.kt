package com.vitalpulse.app.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object TrendsRoute

@Serializable
data object NutritionRoute

@Serializable
data object ProfileRoute

@Serializable
data class MealDetailRoute(val mealId: String)
