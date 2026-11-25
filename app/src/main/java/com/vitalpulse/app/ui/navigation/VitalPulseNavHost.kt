package com.vitalpulse.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vitalpulse.app.R
import com.vitalpulse.app.ui.home.HomeScreen
import com.vitalpulse.app.ui.nutrition.MealDetailScreen
import com.vitalpulse.app.ui.nutrition.NutritionScreen
import com.vitalpulse.app.ui.profile.ProfileScreen
import com.vitalpulse.app.ui.trends.TrendsScreen

private data class BottomNavTab<T : Any>(
    val route: T,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(HomeRoute, R.string.nav_today, Icons.Rounded.Favorite),
    BottomNavTab(TrendsRoute, R.string.nav_trends, Icons.Rounded.AutoGraph),
    BottomNavTab(NutritionRoute, R.string.nav_nutrition, Icons.Rounded.Restaurant),
    BottomNavTab(ProfileRoute, R.string.nav_profile, Icons.Rounded.Person)
)

@Composable
fun VitalPulseNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.hasRoute(tab.route::class)
                        } == true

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
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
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
