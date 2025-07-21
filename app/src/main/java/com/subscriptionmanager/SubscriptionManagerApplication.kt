package com.subscriptionmanager

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.subscriptionmanager.util.LanguageManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SubscriptionManagerApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Apply saved language on app startup
        LanguageManager.applySavedLanguage(this)
    }
    
    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base?.let { context ->
            // Apply saved language configuration to the application context
            LanguageManager.createLocalizedContext(context)
        })
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        
        // Handle configuration changes at the application level
        LanguageManager.applySavedLanguage(this)
    }
}