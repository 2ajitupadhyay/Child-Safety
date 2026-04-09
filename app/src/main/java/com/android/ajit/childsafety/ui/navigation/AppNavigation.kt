package com.android.ajit.childsafety.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.android.ajit.childsafety.ads.AdsManager
import com.android.ajit.childsafety.ads.RemoteConfigManager
import com.android.ajit.childsafety.data.local.AppDatabase
import com.android.ajit.childsafety.data.repository.PolicyRepository
import com.android.ajit.childsafety.data.repository.UsageRepository
import com.android.ajit.childsafety.ui.screens.CategoryDetailScreen
import com.android.ajit.childsafety.ui.screens.DashboardScreen
import com.android.ajit.childsafety.ui.screens.PermissionScreen
import com.android.ajit.childsafety.ui.screens.SettingsScreen
import com.android.ajit.childsafety.ui.screens.SplashScreen
import com.android.ajit.childsafety.ui.screens.hasSystemAlertWindowPermission
import com.android.ajit.childsafety.ui.screens.hasUsageStatsPermission
import com.android.ajit.childsafety.ui.viewmodels.DashboardViewModel
import com.android.ajit.childsafety.ui.viewmodels.DashboardViewModelFactory
import com.android.ajit.childsafety.ui.viewmodels.SettingsViewModel
import com.android.ajit.childsafety.ui.viewmodels.SettingsViewModelFactory

@Composable
fun AppNavigation(
    usageRepository: UsageRepository,
    policyRepository: PolicyRepository,
    adsManager: AdsManager,
    remoteConfigManager: RemoteConfigManager
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModelFactory(usageRepository, policyRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(policyRepository)
    )

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(adsManager = adsManager) {
                if (hasUsageStatsPermission(context) && hasSystemAlertWindowPermission(context)) {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
                } else {
                    navController.navigate(Screen.Permission.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
                }
            }
        }

        composable(Screen.Permission.route) {
            PermissionScreen {
                navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Permission.route) { inclusive = true } }
            }
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToDetail = { categoryId ->
                    navController.navigate(Screen.CategoryDetail.createRoute(categoryId))
                },
                adsManager = adsManager,
                remoteConfigManager = remoteConfigManager
            )
        }

        composable(
            route = Screen.CategoryDetail.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            CategoryDetailScreen(categoryId = categoryId, usageRepository = usageRepository) {
                navController.popBackStack()
            }
        }

        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = settingsViewModel) {
                navController.popBackStack()
            }
        }
    }
}
