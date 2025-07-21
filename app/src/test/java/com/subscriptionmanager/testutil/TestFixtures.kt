package com.subscriptionmanager.testutil

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

/**
 * Predefined test fixtures for common test scenarios
 * These provide ready-to-use test data for various testing scenarios
 */
object TestFixtures {

    // Common test currencies
    val USD = Currency.getInstance("USD")
    val EUR = Currency.getInstance("EUR")
    val GBP = Currency.getInstance("GBP")

    // Common test categories
    val ENTERTAINMENT_CATEGORY = Category(
        id = "entertainment",
        name = "Entertainment",
        colorHex = "#E91E63",
        icon = "play_circle"
    )

    val PRODUCTIVITY_CATEGORY = Category(
        id = "productivity",
        name = "Productivity",
        colorHex = "#2196F3",
        icon = "work"
    )

    val HEALTH_FITNESS_CATEGORY = Category(
        id = "health_fitness",
        name = "Health & Fitness",
        colorHex = "#4CAF50",
        icon = "fitness_center"
    )

    val EDUCATION_CATEGORY = Category(
        id = "education",
        name = "Education",
        colorHex = "#FF9800",
        icon = "school"
    )

    // Common test subscriptions
    val NETFLIX_SUBSCRIPTION = Subscription(
        id = "netflix-test",
        name = "Netflix",
        description = "Streaming service",
        cost = Money.usd(15.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(15),
        category = ENTERTAINMENT_CATEGORY,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(30),
        updatedAt = LocalDateTime.now().minusDays(1)
    )

    val SPOTIFY_SUBSCRIPTION = Subscription(
        id = "spotify-test",
        name = "Spotify Premium",
        description = "Music streaming",
        cost = Money.usd(9.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(20),
        category = ENTERTAINMENT_CATEGORY,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(60),
        updatedAt = LocalDateTime.now().minusDays(5)
    )

    val OFFICE_365_SUBSCRIPTION = Subscription(
        id = "office365-test",
        name = "Microsoft Office 365",
        description = "Productivity suite",
        cost = Money.usd(99.99),
        billingCycle = BillingCycle.YEARLY,
        nextRenewalDate = LocalDate.now().plusDays(180),
        category = PRODUCTIVITY_CATEGORY,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(185),
        updatedAt = LocalDateTime.now().minusDays(10)
    )

    val TRIAL_APP_SUBSCRIPTION = Subscription(
        id = "trial-app-test",
        name = "Trial App",
        description = "App in trial period",
        cost = Money.usd(4.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(25),
        category = PRODUCTIVITY_CATEGORY,
        isActive = true,
        isTrialPeriod = true,
        trialEndDate = LocalDate.now().plusDays(3),
        createdAt = LocalDateTime.now().minusDays(4),
        updatedAt = LocalDateTime.now().minusDays(1)
    )

    val INACTIVE_SUBSCRIPTION = Subscription(
        id = "inactive-test",
        name = "Cancelled Service",
        description = "Previously active subscription",
        cost = Money.usd(19.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().minusDays(5),
        category = ENTERTAINMENT_CATEGORY,
        isActive = false,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(90),
        updatedAt = LocalDateTime.now().minusDays(5)
    )

    val WEEKLY_SUBSCRIPTION = Subscription(
        id = "weekly-test",
        name = "Weekly Service",
        description = "Weekly billing subscription",
        cost = Money.usd(2.99),
        billingCycle = BillingCycle.WEEKLY,
        nextRenewalDate = LocalDate.now().plusDays(4),
        category = HEALTH_FITNESS_CATEGORY,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(14),
        updatedAt = LocalDateTime.now().minusDays(2)
    )

    val DAILY_SUBSCRIPTION = Subscription(
        id = "daily-test",
        name = "Daily Service",
        description = "Daily billing subscription",
        cost = Money.usd(0.99),
        billingCycle = BillingCycle.DAILY,
        nextRenewalDate = LocalDate.now().plusDays(1),
        category = EDUCATION_CATEGORY,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(7),
        updatedAt = LocalDateTime.now()
    )

    // Collections of test data
    val ALL_ACTIVE_SUBSCRIPTIONS = listOf(
        NETFLIX_SUBSCRIPTION,
        SPOTIFY_SUBSCRIPTION,
        OFFICE_365_SUBSCRIPTION,
        TRIAL_APP_SUBSCRIPTION,
        WEEKLY_SUBSCRIPTION,
        DAILY_SUBSCRIPTION
    )

    val ALL_SUBSCRIPTIONS = ALL_ACTIVE_SUBSCRIPTIONS + INACTIVE_SUBSCRIPTION

    val UPCOMING_RENEWALS = listOf(
        WEEKLY_SUBSCRIPTION, // 4 days
        DAILY_SUBSCRIPTION,  // 1 day
        NETFLIX_SUBSCRIPTION // 15 days
    )

    val TRIALS_ENDING_SOON = listOf(
        TRIAL_APP_SUBSCRIPTION // 3 days
    )

    val ENTERTAINMENT_SUBSCRIPTIONS = listOf(
        NETFLIX_SUBSCRIPTION,
        SPOTIFY_SUBSCRIPTION,
        INACTIVE_SUBSCRIPTION
    )

    val PRODUCTIVITY_SUBSCRIPTIONS = listOf(
        OFFICE_365_SUBSCRIPTION,
        TRIAL_APP_SUBSCRIPTION
    )

    // Test scenarios for different billing cycles
    val MONTHLY_SUBSCRIPTIONS = listOf(
        NETFLIX_SUBSCRIPTION,
        SPOTIFY_SUBSCRIPTION,
        TRIAL_APP_SUBSCRIPTION,
        INACTIVE_SUBSCRIPTION
    )

    val YEARLY_SUBSCRIPTIONS = listOf(
        OFFICE_365_SUBSCRIPTION
    )

    val WEEKLY_SUBSCRIPTIONS = listOf(
        WEEKLY_SUBSCRIPTION
    )

    val DAILY_SUBSCRIPTIONS = listOf(
        DAILY_SUBSCRIPTION
    )

    // Helper functions for creating test data variations
    fun createSubscriptionWithCost(cost: Double, currency: Currency = USD): Subscription {
        return SubscriptionBuilder()
            .cost(cost, currency)
            .build()
    }

    fun createSubscriptionWithBillingCycle(billingCycle: BillingCycle): Subscription {
        return SubscriptionBuilder()
            .billingCycle(billingCycle)
            .build()
    }

    fun createTrialSubscription(trialEndDate: LocalDate): Subscription {
        return SubscriptionBuilder()
            .isTrialPeriod(true)
            .trialEndDate(trialEndDate)
            .build()
    }

    fun createInactiveSubscription(): Subscription {
        return SubscriptionBuilder()
            .isActive(false)
            .nextRenewalDate(LocalDate.now().minusDays(5))
            .build()
    }

    fun createSubscriptionWithCategory(category: Category): Subscription {
        return SubscriptionBuilder()
            .category(category)
            .build()
    }

    fun createSubscriptionDueForRenewal(daysUntilRenewal: Int): Subscription {
        return SubscriptionBuilder()
            .nextRenewalDate(LocalDate.now().plusDays(daysUntilRenewal.toLong()))
            .build()
    }

    fun createSubscriptionsWithDifferentCurrencies(): List<Subscription> {
        return listOf(
            SubscriptionBuilder().cost(9.99, USD).name("USD Subscription").build(),
            SubscriptionBuilder().cost(8.99, EUR).name("EUR Subscription").build(),
            SubscriptionBuilder().cost(7.99, GBP).name("GBP Subscription").build()
        )
    }

    fun createSubscriptionsForAnalytics(): List<Subscription> {
        return listOf(
            // Entertainment category - $25.98/month
            SubscriptionBuilder()
                .name("Netflix")
                .cost(15.99, USD)
                .category(ENTERTAINMENT_CATEGORY)
                .billingCycle(BillingCycle.MONTHLY)
                .build(),
            SubscriptionBuilder()
                .name("Spotify")
                .cost(9.99, USD)
                .category(ENTERTAINMENT_CATEGORY)
                .billingCycle(BillingCycle.MONTHLY)
                .build(),
            
            // Productivity category - $108.32/month
            SubscriptionBuilder()
                .name("Office 365")
                .cost(99.99, USD)
                .category(PRODUCTIVITY_CATEGORY)
                .billingCycle(BillingCycle.YEARLY)
                .build(),
            SubscriptionBuilder()
                .name("Notion")
                .cost(8.33, USD)
                .category(PRODUCTIVITY_CATEGORY)
                .billingCycle(BillingCycle.MONTHLY)
                .build(),
            
            // Health & Fitness category - $12.96/month
            SubscriptionBuilder()
                .name("Fitness App")
                .cost(2.99, USD)
                .category(HEALTH_FITNESS_CATEGORY)
                .billingCycle(BillingCycle.WEEKLY)
                .build()
        )
    }
}