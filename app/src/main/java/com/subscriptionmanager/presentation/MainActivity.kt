package com.subscriptionmanager.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.subscriptionmanager.data.local.notification.NotificationManager
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import com.subscriptionmanager.util.LanguageManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var notificationManager: NotificationManager
    
    // Permission launcher for notification permissions (Android 13+)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            initializeNotifications()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply saved language configuration
        LanguageManager.applySavedLanguage(this)
        
        // Initialize app components
        initializeApp()
        
        setContent {
            SubscriptionManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SubscriptionManagerApp()
                }
            }
        }
    }
    
    private fun initializeApp() {
        // Request notification permissions for Android 13+
        requestNotificationPermissions()
    }
    
    private fun requestNotificationPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission already granted
                    initializeNotifications()
                }
                else -> {
                    // Request permission
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // For Android 12 and below, notifications are enabled by default
            initializeNotifications()
        }
    }
    
    private fun initializeNotifications() {
        // Notification channels are already created in NotificationManagerImpl init block
        // This method can be used for additional notification setup if needed in the future
    }
    
    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase?.let { context ->
            // Create localized context for the activity
            LanguageManager.createLocalizedContext(context)
        })
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        
        // Handle configuration changes (like language changes)
        // This ensures the activity properly handles dynamic language switching
        recreate()
    }
}

@Composable
fun SubscriptionManagerApp() {
    SubscriptionManagerAppContent()
}