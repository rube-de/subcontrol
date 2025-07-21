package com.subscriptionmanager.data.local.notification

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.subscriptionmanager.domain.model.Subscription
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages scheduling of subscription-related notifications using WorkManager
 */
@Singleton
class NotificationScheduler @Inject constructor(
    private val workManager: WorkManager
) {

    companion object {
        private const val DEFAULT_RENEWAL_NOTIFICATION_DAYS = 3
        private const val DEFAULT_TRIAL_END_NOTIFICATION_DAYS = 2
    }

    /**
     * Schedules a renewal notification for the given subscription
     */
    fun scheduleRenewalNotification(
        subscription: Subscription,
        daysBeforeRenewal: Int = DEFAULT_RENEWAL_NOTIFICATION_DAYS
    ) {
        val notificationDate = subscription.nextRenewalDate.minusDays(daysBeforeRenewal.toLong())
        val delay = calculateDelayUntilDate(notificationDate)

        // Don't schedule if the notification date is in the past
        if (delay <= 0) return

        val workData = Data.Builder()
            .putString(RenewalNotificationWorker.SUBSCRIPTION_ID_KEY, subscription.id)
            .putInt(RenewalNotificationWorker.DAYS_BEFORE_RENEWAL_KEY, daysBeforeRenewal)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<RenewalNotificationWorker>()
            .setInputData(workData)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        val workName = "${RenewalNotificationWorker.WORK_NAME_PREFIX}${subscription.id}"
        workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, workRequest)
    }

    /**
     * Schedules a trial end notification for the given subscription
     */
    fun scheduleTrialEndNotification(
        subscription: Subscription,
        daysBeforeTrialEnd: Int = DEFAULT_TRIAL_END_NOTIFICATION_DAYS
    ) {
        val trialEndDate = subscription.trialEndDate ?: return
        val notificationDate = trialEndDate.minusDays(daysBeforeTrialEnd.toLong())
        val delay = calculateDelayUntilDate(notificationDate)

        // Don't schedule if the notification date is in the past
        if (delay <= 0) return

        val workData = Data.Builder()
            .putString(TrialEndNotificationWorker.SUBSCRIPTION_ID_KEY, subscription.id)
            .putInt(TrialEndNotificationWorker.DAYS_BEFORE_TRIAL_END_KEY, daysBeforeTrialEnd)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<TrialEndNotificationWorker>()
            .setInputData(workData)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        val workName = "${TrialEndNotificationWorker.WORK_NAME_PREFIX}${subscription.id}"
        workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, workRequest)
    }

    /**
     * Schedules all notifications for a subscription (renewal and trial end if applicable)
     */
    fun scheduleAllNotifications(subscription: Subscription) {
        scheduleRenewalNotification(subscription)
        
        if (subscription.isTrialPeriod && subscription.trialEndDate != null) {
            scheduleTrialEndNotification(subscription)
        }
    }

    /**
     * Cancels all scheduled notifications for a subscription
     */
    fun cancelNotifications(subscriptionId: String) {
        val renewalWorkName = "${RenewalNotificationWorker.WORK_NAME_PREFIX}$subscriptionId"
        val trialEndWorkName = "${TrialEndNotificationWorker.WORK_NAME_PREFIX}$subscriptionId"
        
        workManager.cancelUniqueWork(renewalWorkName)
        workManager.cancelUniqueWork(trialEndWorkName)
    }

    /**
     * Reschedules notifications for a subscription (cancels existing and creates new ones)
     */
    fun rescheduleNotifications(subscription: Subscription) {
        cancelNotifications(subscription.id)
        scheduleAllNotifications(subscription)
    }

    /**
     * Calculates the delay in milliseconds until the specified date
     */
    private fun calculateDelayUntilDate(targetDate: LocalDate): Long {
        val targetDateTime = targetDate.atTime(9, 0) // Schedule for 9 AM
        val now = LocalDateTime.now()
        
        return if (targetDateTime.isAfter(now)) {
            val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val targetMillis = targetDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            targetMillis - nowMillis
        } else {
            0L
        }
    }
}