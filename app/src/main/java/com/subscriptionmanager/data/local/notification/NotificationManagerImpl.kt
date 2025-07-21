package com.subscriptionmanager.data.local.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager as AndroidNotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.subscriptionmanager.R
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.presentation.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NotificationManager for creating and displaying notifications
 */
@Singleton
class NotificationManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NotificationManager {

    companion object {
        private const val RENEWAL_CHANNEL_ID = "subscription_renewal"
        private const val TRIAL_END_CHANNEL_ID = "trial_ending"
        private const val RENEWAL_NOTIFICATION_ID = 1001
        private const val TRIAL_END_NOTIFICATION_ID = 1002
    }

    private val notificationManager = NotificationManagerCompat.from(context)

    init {
        createNotificationChannels()
    }

    @SuppressLint("MissingPermission")
    override suspend fun showRenewalNotification(subscription: Subscription) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("subscription_id", subscription.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            subscription.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, RENEWAL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Subscription Renewal")
            .setContentText("${subscription.name} renews on ${subscription.nextRenewalDate}")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Your ${subscription.name} subscription (${subscription.cost}) will renew on ${subscription.nextRenewalDate}. Tap to manage your subscriptions.")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            "${RENEWAL_NOTIFICATION_ID}_${subscription.id}".hashCode(),
            notification
        )
    }

    @SuppressLint("MissingPermission")
    override suspend fun showTrialEndNotification(subscription: Subscription) {
        if (!hasNotificationPermission()) return

        val trialEndDate = subscription.trialEndDate ?: return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("subscription_id", subscription.id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            subscription.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, TRIAL_END_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Trial Ending Soon")
            .setContentText("${subscription.name} trial ends on $trialEndDate")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Your ${subscription.name} free trial ends on $trialEndDate and will convert to a paid subscription (${subscription.cost}). Tap to manage your subscription.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            "${TRIAL_END_NOTIFICATION_ID}_${subscription.id}".hashCode(),
            notification
        )
    }

    override fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val renewalChannel = NotificationChannel(
                RENEWAL_CHANNEL_ID,
                "Subscription Renewals",
                AndroidNotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for upcoming subscription renewals"
                enableLights(true)
                enableVibration(true)
            }

            val trialEndChannel = NotificationChannel(
                TRIAL_END_CHANNEL_ID,
                "Trial Endings",
                AndroidNotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for trial periods ending soon"
                enableLights(true)
                enableVibration(true)
            }

            val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as AndroidNotificationManager
            systemNotificationManager.createNotificationChannel(renewalChannel)
            systemNotificationManager.createNotificationChannel(trialEndChannel)
        }
    }

    override fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    override fun requestNotificationPermission() {
        // This method would typically be called from an Activity context
        // For now, we'll document that permission should be requested in the UI layer
        // The actual permission request will be handled in the MainActivity or settings screen
    }
}