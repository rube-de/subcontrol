package com.subscriptionmanager.data.local.notification

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

@RunWith(MockitoJUnitRunner::class)
class NotificationSchedulerTest {

    @Mock
    private lateinit var workManager: WorkManager

    private lateinit var notificationScheduler: NotificationScheduler
    private lateinit var testSubscription: Subscription
    private lateinit var testTrialSubscription: Subscription

    @Before
    fun setup() {
        notificationScheduler = NotificationScheduler(workManager)

        testSubscription = Subscription(
            id = "test-id",
            name = "Netflix",
            description = "Streaming service",
            cost = Money(BigDecimal("9.99"), Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(10),
            category = Category(
                id = "entertainment",
                name = "Entertainment",
                colorHex = "#FF0000",
                icon = "play"
            ),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )

        testTrialSubscription = Subscription(
            id = "test-trial-id",
            name = "Spotify Premium",
            description = "Music streaming service",
            cost = Money(BigDecimal("9.99"), Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(30),
            category = Category(
                id = "entertainment",
                name = "Entertainment",
                colorHex = "#1DB954",
                icon = "music"
            ),
            isActive = true,
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(7),
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }

    @Test
    fun `scheduleRenewalNotification should enqueue work with correct parameters`() {
        // When
        notificationScheduler.scheduleRenewalNotification(testSubscription)

        // Then
        verify(workManager).enqueueUniqueWork(
            eq("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `scheduleTrialEndNotification should enqueue work for trial subscription`() {
        // When
        notificationScheduler.scheduleTrialEndNotification(testTrialSubscription)

        // Then
        verify(workManager).enqueueUniqueWork(
            eq("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `scheduleAllNotifications should schedule both renewal and trial notifications for trial subscription`() {
        // When
        notificationScheduler.scheduleAllNotifications(testTrialSubscription)

        // Then
        verify(workManager).enqueueUniqueWork(
            eq("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
        verify(workManager).enqueueUniqueWork(
            eq("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `scheduleAllNotifications should only schedule renewal notification for regular subscription`() {
        // When
        notificationScheduler.scheduleAllNotifications(testSubscription)

        // Then
        verify(workManager).enqueueUniqueWork(
            eq("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
        // Should not schedule trial end notification for non-trial subscription
        verify(workManager, org.mockito.kotlin.never()).enqueueUniqueWork(
            eq("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testSubscription.id}"),
            any(),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `cancelNotifications should cancel both renewal and trial end work`() {
        // When
        notificationScheduler.cancelNotifications(testSubscription.id)

        // Then
        verify(workManager).cancelUniqueWork("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testSubscription.id}")
        verify(workManager).cancelUniqueWork("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testSubscription.id}")
    }

    @Test
    fun `rescheduleNotifications should cancel existing and schedule new notifications`() {
        // When
        notificationScheduler.rescheduleNotifications(testTrialSubscription)

        // Then
        // Verify cancellation
        verify(workManager).cancelUniqueWork("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}")
        verify(workManager).cancelUniqueWork("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}")
        
        // Verify scheduling
        verify(workManager).enqueueUniqueWork(
            eq("${RenewalNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
        verify(workManager).enqueueUniqueWork(
            eq("${TrialEndNotificationWorker.WORK_NAME_PREFIX}${testTrialSubscription.id}"),
            eq(ExistingWorkPolicy.REPLACE),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `scheduleRenewalNotification should not schedule notification for past dates`() {
        // Given - subscription with renewal date in the past
        val pastRenewalSubscription = testSubscription.copy(
            nextRenewalDate = LocalDate.now().minusDays(1)
        )

        // When
        notificationScheduler.scheduleRenewalNotification(pastRenewalSubscription, 3)

        // Then - no work should be enqueued
        verify(workManager, org.mockito.kotlin.never()).enqueueUniqueWork(
            any(),
            any(),
            any<OneTimeWorkRequest>()
        )
    }

    @Test
    fun `scheduleTrialEndNotification should not schedule notification for past dates`() {
        // Given - trial subscription with trial end date in the past
        val pastTrialSubscription = testTrialSubscription.copy(
            trialEndDate = LocalDate.now().minusDays(1)
        )

        // When
        notificationScheduler.scheduleTrialEndNotification(pastTrialSubscription, 2)

        // Then - no work should be enqueued
        verify(workManager, org.mockito.kotlin.never()).enqueueUniqueWork(
            any(),
            any(),
            any<OneTimeWorkRequest>()
        )
    }
}