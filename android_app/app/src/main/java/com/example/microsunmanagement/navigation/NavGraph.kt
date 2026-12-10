package com.example.microsunmanagement.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.microsunmanagement.ui.screens.*
import com.example.microsunmanagement.viewmodel.AppViewModel

object Routes {
    const val AUTH = "auth"
    const val MAIN_HUB = "main_hub"
    const val B2C_SELLING = "b2c_selling"
    const val MARKET = "market"
    const val CLIMATE_RISK = "climate_risk"
    const val PEST_WATCH = "pest_watch"
    const val DISEASE_SCAN = "disease_scan"
    const val NUTRIENT_CARE = "nutrient_care"
    const val RENTING = "renting"
    const val PROFILE = "profile"
    const val ANALYTICS = "analytics"
    const val REGION = "region"
    const val ADMIN_DASHBOARD = "admin_dashboard"
}

@Composable
fun AppNavGraph(
    viewModel: AppViewModel,
    navController: NavHostController = rememberNavController(),
    onTakePhoto: () -> Unit
) {
    val navigateTo: (String) -> Unit = { route ->
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (currentRoute != route) {
            if (route == Routes.AUTH) {
                viewModel.signOut()
                navController.navigate(Routes.AUTH) {
                    popUpTo(0) { inclusive = true }
                }
            } else if (route == Routes.MAIN_HUB) {
                navController.navigate(Routes.MAIN_HUB) {
                    popUpTo(Routes.MAIN_HUB) { inclusive = false }
                    launchSingleTop = true
                }
            } else {
                navController.navigate(route) {
                    popUpTo(Routes.MAIN_HUB) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.AUTH
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN_HUB) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                },
                onSignUpSuccess = {
                    navController.navigate(Routes.PROFILE) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                },
                onAdminLoginSuccess = {
                    navController.navigate(Routes.ADMIN_DASHBOARD) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN_HUB) {
            MainHubScreen(
                viewModel = viewModel,
                onNavigate = navigateTo
            )
        }

        composable(Routes.B2C_SELLING) {
            B2CSellingScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.MARKET) {
            MarketScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.CLIMATE_RISK) {
            ClimateRiskScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.PEST_WATCH) {
            PestWatchScreen(
                viewModel = viewModel,
                initialTab = "pest-watch",
                onBack = { navController.popBackStack() },
                onTakePhoto = onTakePhoto,
                onNavigate = navigateTo
            )
        }

        composable(Routes.DISEASE_SCAN) {
            PestWatchScreen(
                viewModel = viewModel,
                initialTab = "disease-scan",
                onBack = { navController.popBackStack() },
                onTakePhoto = onTakePhoto,
                onNavigate = navigateTo
            )
        }

        composable(Routes.NUTRIENT_CARE) {
            PestWatchScreen(
                viewModel = viewModel,
                initialTab = "nutrient-care",
                onBack = { navController.popBackStack() },
                onTakePhoto = onTakePhoto,
                onNavigate = navigateTo
            )
        }

        composable(Routes.RENTING) {
            RentingScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo,
                onLogout = {
                    viewModel.signOut()
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ANALYTICS) {
            AnalyticsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.REGION) {
            RegionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigate = navigateTo
            )
        }

        composable(Routes.ADMIN_DASHBOARD) {
            val user = viewModel.currentUser.value
            if (!user.isLoggedIn || user.role != "Admin") {
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            } else {
                AdminDashboardScreen(
                    viewModel = viewModel,
                    onBack = {
                        viewModel.signOut()
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigate = navigateTo,
                    onLogout = {
                        viewModel.signOut()
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
