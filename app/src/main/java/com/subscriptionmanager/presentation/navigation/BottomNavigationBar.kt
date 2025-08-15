package com.subscriptionmanager.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.subscriptionmanager.R

@Composable
fun BottomNavigationBar(
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomNavigationItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.titleRes)
                    )
                },
                label = {
                    Text(stringResource(item.titleRes))
                },
                selected = currentRoute == item.route,
                onClick = {
                    println("BottomNav: Current route: $currentRoute, Target route: ${item.route}")
                    // Always navigate to the target route, even if we're already there
                    // This ensures that clicking Dashboard always takes you to the dashboard
                    println("BottomNav: Navigating from $currentRoute to ${item.route}")
                    navController.navigate(item.route) {
                        // Clear the entire back stack and start fresh
                        popUpTo(0) {
                            inclusive = true
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

data class BottomNavigationItem(
    val route: String,
    val icon: ImageVector,
    val titleRes: Int
)

private val bottomNavigationItems = listOf(
    BottomNavigationItem(
        route = Screen.Dashboard.route,
        icon = Icons.Default.Home,
        titleRes = R.string.nav_dashboard
    ),
    BottomNavigationItem(
        route = Screen.SubscriptionList.route,
        icon = Icons.Default.List,
        titleRes = R.string.nav_subscriptions
    ),
    BottomNavigationItem(
        route = Screen.Analytics.route,
        icon = Icons.Default.Info,
        titleRes = R.string.nav_analytics
    ),
    BottomNavigationItem(
        route = Screen.Settings.route,
        icon = Icons.Default.Settings,
        titleRes = R.string.nav_settings
    )
)