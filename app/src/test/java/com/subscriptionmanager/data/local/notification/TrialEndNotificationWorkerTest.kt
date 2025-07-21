package com.subscriptionmanager.data.local.notification

import org.junit.Test
import kotlin.test.assertEquals

/**
 * Unit tests for TrialEndNotificationWorker
 * 
 * Note: These are simplified tests focusing on the worker constants and structure.
 * Full integration tests with WorkManager would be in androidTest.
 */
class TrialEndNotificationWorkerTest {

    @Test
    fun `worker should have correct subscription ID key`() {
        assertEquals("subscription_id", TrialEndNotificationWorker.SUBSCRIPTION_ID_KEY)
    }

    @Test
    fun `worker should have correct days before trial end key`() {
        assertEquals("days_before_trial_end", TrialEndNotificationWorker.DAYS_BEFORE_TRIAL_END_KEY)
    }

    @Test
    fun `worker should have correct work name prefix`() {
        assertEquals("trial_end_notification_", TrialEndNotificationWorker.WORK_NAME_PREFIX)
    }
}