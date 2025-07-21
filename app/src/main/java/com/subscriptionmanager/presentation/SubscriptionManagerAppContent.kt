package com.subscriptionmanager.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.subscriptionmanager.presentation.navigation.BottomNavigationBar
import com.subscriptionmanager.presentation.navigation.SubscriptionManagerNavigation

@Composable
fun SubscriptionManagerAppContent() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        SubscriptionManagerNavigation(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}