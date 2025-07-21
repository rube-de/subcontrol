package com.subscriptionmanager.data.local.notification

import com.subscriptionmanager.domain.model.Subscription

/**
 * Interface for managing subscription notifications
 */
interface NotificationManager {
    
    /**
     * Shows a renewal notification for the given subscription
     */
    suspend fun showRenewalNotification(subscription: Subscription)
    
    /**
     * Shows a trial end notification for the given subscription
     */
    suspend fun showTrialEndNotification(subscription: Subscription)
    
    /**
     * Creates notification channels required for the app
     */
    fun createNotificationChannels()
    
    /**
     * Checks if notification permissions are granted
     */
    fun hasNotificationPermission(): Boolean
    
    /**
     * Requests notification permission (for Android 13+)
     */
    fun requestNotificationPermission()
}