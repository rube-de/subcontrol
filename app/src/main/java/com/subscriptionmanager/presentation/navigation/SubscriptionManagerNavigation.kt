package com.subscriptionmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.subscriptionmanager.presentation.ui.analytics.AnalyticsScreen
import com.subscriptionmanager.presentation.ui.dashboard.DashboardScreen
import com.subscriptionmanager.presentation.ui.settings.SettingsScreen
import com.subscriptionmanager.presentation.ui.subscriptions.SubscriptionDetailScreen
import com.subscriptionmanager.presentation.ui.subscriptions.SubscriptionListScreen

@Composable
fun SubscriptionManagerNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(
            route = Screen.Dashboard.route,
            deepLinks = listOf(
                navDeepLink { uriPattern = "subscriptionmanager://dashboard" }
            )
        ) {
            DashboardScreen(
                onNavigateToAnalytics = {
                    navController.navigate(Screen.Analytics.route)
                },
                onNavigateToSubscriptions = {
                    navController.navigate(Screen.SubscriptionList.route)
                },
                onNavigateToAddSubscription = {
                    navController.navigate(Screen.AddSubscription.route)
                },
                onSubscriptionClick = { subscriptionId ->
                    navController.navigate(Screen.SubscriptionDetail.createRoute(subscriptionId))
                }
            )
        }
        
        composable(route = Screen.SubscriptionList.route) {
            SubscriptionListScreen(
                onSubscriptionClick = { subscriptionId ->
                    navController.navigate(Screen.SubscriptionDetail.createRoute(subscriptionId))
                },
                onAddSubscriptionClick = {
                    navController.navigate(Screen.AddSubscription.route)
                }
            )
        }
        
        composable(
            route = Screen.SubscriptionDetail.route,
            arguments = Screen.SubscriptionDetail.arguments
        ) { backStackEntry ->
            val subscriptionId = backStackEntry.arguments?.getString("subscriptionId")
            SubscriptionDetailScreen(
                subscriptionId = subscriptionId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(route = Screen.AddSubscription.route) {
            SubscriptionDetailScreen(
                subscriptionId = null, // null indicates adding new subscription
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Analytics.route,
            deepLinks = listOf(
                navDeepLink { uriPattern = "subscriptionmanager://analytics" }
            )
        ) {
            AnalyticsScreen()
        }
        
        composable(
            route = Screen.Settings.route,
            deepLinks = listOf(
                navDeepLink { uriPattern = "subscriptionmanager://settings" }
            )
        ) {
            SettingsScreen()
        }
    }
}

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object SubscriptionList : Screen("subscription_list")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
    object AddSubscription : Screen("add_subscription")
    
    object SubscriptionDetail : Screen("subscription_detail/{subscriptionId}") {
        fun createRoute(subscriptionId: String) = "subscription_detail/$subscriptionId"
        
        val arguments = listOf(
            androidx.navigation.navArgument("subscriptionId") {
                type = androidx.navigation.NavType.StringType
            }
        )
    }
}