package com.android.ajit.childsafety.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Permission : Screen("permission")
    object Dashboard : Screen("dashboard")
    object CategoryDetail : Screen("category_detail/{categoryId}") {
        fun createRoute(categoryId: String) = "category_detail/$categoryId"
    }
    object Settings : Screen("settings")
}
