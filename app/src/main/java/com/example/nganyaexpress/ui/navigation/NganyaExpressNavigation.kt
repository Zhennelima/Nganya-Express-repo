package com.example.nganyaexpress.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nganyaexpress.ui.screens.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Routes : Screen("routes", "Routes", Icons.Default.List)
    object Tracking : Screen("tracking", "Track", Icons.Default.LocationOn)
    object Favorites : Screen("favorites", "Favorites", Icons.Default.Favorite)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object SafetyReport : Screen("safety_report", "Safety Report", Icons.Default.Warning)
    object RatingFeedback : Screen("rating_feedback", "Rate & Feedback", Icons.Default.Star)
    object DriverProfile : Screen("driver_profile", "Driver Profile", Icons.Default.Person)
    object SafetyDashboard : Screen("safety_dashboard", "Safety Dashboard", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NganyaExpressNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val screens = listOf(
        Screen.Home,
        Screen.Routes,
        Screen.Tracking,
        Screen.Favorites,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onNavigateToRoutes = { navController.navigate(Screen.Routes.route) },
                    onNavigateToTracking = { navController.navigate(Screen.Tracking.route) }
                )
            }
            composable(Screen.Routes.route) {
                RoutesScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onRouteSelected = { routeId ->
                        navController.navigate("${Screen.Tracking.route}/$routeId")
                    }
                )
            }
            composable("${Screen.Tracking.route}/{routeId}") { backStackEntry ->
                val routeId = backStackEntry.arguments?.getString("routeId") ?: ""
                TrackingScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    routeId = routeId,
                    onNavigateToDriverProfile = { driverId ->
                        navController.navigate("${Screen.DriverProfile.route}/$driverId")
                    },
                    onNavigateToSafetyReport = { matatuId, driverId, routeId ->
                        navController.navigate("${Screen.SafetyReport.route}/$matatuId/$driverId/$routeId")
                    },
                    onNavigateToRating = { matatuId, driverId, routeId ->
                        navController.navigate("${Screen.RatingFeedback.route}/$matatuId/$driverId/$routeId")
                    }
                )
            }
            composable(Screen.Tracking.route) {
                TrackingScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    routeId = ""
                )
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding)
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onNavigateToSafetyDashboard = {
                        navController.navigate(Screen.SafetyDashboard.route)
                    }
                )
            }
            
            // Safety Report Screen
            composable("${Screen.SafetyReport.route}/{matatuId}/{driverId}/{routeId}") { backStackEntry ->
                val matatuId = backStackEntry.arguments?.getString("matatuId") ?: ""
                val driverId = backStackEntry.arguments?.getString("driverId") ?: ""
                val routeId = backStackEntry.arguments?.getString("routeId") ?: ""
                SafetyReportScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    matatuId = matatuId,
                    driverId = driverId,
                    routeId = routeId,
                    onReportSubmitted = {
                        navController.popBackStack()
                    }
                )
            }
            
            // Rating & Feedback Screen
            composable("${Screen.RatingFeedback.route}/{matatuId}/{driverId}/{routeId}") { backStackEntry ->
                val matatuId = backStackEntry.arguments?.getString("matatuId") ?: ""
                val driverId = backStackEntry.arguments?.getString("driverId") ?: ""
                val routeId = backStackEntry.arguments?.getString("routeId") ?: ""
                RatingFeedbackScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    matatuId = matatuId,
                    driverId = driverId,
                    routeId = routeId,
                    onRatingSubmitted = {
                        navController.popBackStack()
                    }
                )
            }
            
            // Driver Profile Screen
            composable("${Screen.DriverProfile.route}/{driverId}") { backStackEntry ->
                val driverId = backStackEntry.arguments?.getString("driverId") ?: ""
                DriverProfileScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    driverId = driverId,
                    onNavigateToRating = { driverId ->
                        navController.navigate("${Screen.RatingFeedback.route}//$driverId/")
                    },
                    onNavigateToSafetyReport = { driverId ->
                        navController.navigate("${Screen.SafetyReport.route}//$driverId/")
                    }
                )
            }
            
            // Safety Dashboard Screen
            composable(Screen.SafetyDashboard.route) {
                SafetyDashboardScreen(
                    modifier = androidx.compose.ui.Modifier.padding(innerPadding),
                    onNavigateToDriverProfile = { driverId ->
                        navController.navigate("${Screen.DriverProfile.route}/$driverId")
                    },
                    onNavigateToReportDetails = { reportId ->
                        // Navigate to report details (could be implemented later)
                    }
                )
            }
        }
    }
}
