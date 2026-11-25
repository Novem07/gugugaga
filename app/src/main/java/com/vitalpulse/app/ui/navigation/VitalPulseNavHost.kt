package com.vitalpulse.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vitalpulse.app.ui.home.HomeScreen
import com.vitalpulse.app.ui.nutrition.MealDetailScreen
import com.vitalpulse.app.ui.nutrition.NutritionScreen
import com.vitalpulse.app.ui.profile.ProfileScreen
import com.vitalpulse.app.ui.theme.AppStrings
import com.vitalpulse.app.ui.theme.LocalStrings
import com.vitalpulse.app.ui.trends.TrendsScreen

private data class BottomNavTab<T : Any>(
    val route: T,
    val labelSelector: (AppStrings) -> String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(HomeRoute, { it.navToday }, Icons.Rounded.Favorite),
    BottomNavTab(TrendsRoute, { it.navTrends }, Icons.Rounded.AutoGraph),
    BottomNavTab(NutritionRoute, { it.navNutrition }, Icons.Rounded.Restaurant),
    BottomNavTab(ProfileRoute, { it.navProfile }, Icons.Rounded.Person)
)

@Composable
fun VitalPulseNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val strings = LocalStrings.current

    val showBottomBar = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.hasRoute(tab.route::class)
                            } == true
                            val label = tab.labelSelector(strings)

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = label) },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                HomeScreen()
            }
            composable<TrendsRoute> {
                TrendsScreen()
            }
            composable<NutritionRoute> {
                NutritionScreen(
                    onMealClick = { mealId ->
                        navController.navigate(MealDetailRoute(mealId = mealId))
                    }
                )
            }
            composable<MealDetailRoute> {
                MealDetailScreen(
                    onBack = { navController.navigateUp() }
                )
            }
            composable<ProfileRoute> {
                ProfileScreen()
            }
        }
    }
}
