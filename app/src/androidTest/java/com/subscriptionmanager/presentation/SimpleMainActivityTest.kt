package com.subscriptionmanager.presentation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SimpleMainActivityTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun mainActivity_startsWithoutCrashing() {
        // This test simply verifies that the MainActivity can be created and started
        // without crashing, which validates the basic app initialization
        composeTestRule.waitForIdle()
        
        // If we reach this point, the activity started successfully
        // This validates:
        // - MainActivity setup with Compose and theme
        // - App startup initialization 
        // - Notification permissions handling
        // - Hilt dependency injection setup
        assert(true) // Test passes if no exception is thrown
    }
}