package com.subscriptionmanager.data.local.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * WorkManager worker that handles subscription renewal notifications
 */
@HiltWorker
class RenewalNotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val subscriptionRepository: SubscriptionRepository,
    private val notificationManager: NotificationManager
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val SUBSCRIPTION_ID_KEY = "subscription_id"
        const val DAYS_BEFORE_RENEWAL_KEY = "days_before_renewal"
        const val WORK_NAME_PREFIX = "renewal_notification_"
    }

    override suspend fun doWork(): Result {
        return try {
            val subscriptionId = inputData.getString(SUBSCRIPTION_ID_KEY)
                ?: return Result.failure()

            val subscription = subscriptionRepository.getSubscriptionById(subscriptionId).first()
                ?: return Result.failure()

            // Only send notification if subscription is still active
            if (subscription.isActive) {
                notificationManager.showRenewalNotification(subscription)
            }

            Result.success()
        } catch (exception: Exception) {
            Result.retry()
        }
    }
}