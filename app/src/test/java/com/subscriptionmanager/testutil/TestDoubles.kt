package com.subscriptionmanager.testutil

import com.subscriptionmanager.data.local.notification.NotificationManager
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SettingsRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Currency

/**
 * Test doubles (fakes, stubs, and mocks) for testing
 * These provide controlled implementations for testing without real dependencies
 */

/**
 * Fake implementation of SubscriptionRepository for testing
 */
class FakeSubscriptionRepository : SubscriptionRepository {
    private val subscriptions = mutableListOf<Subscription>()
    private var shouldThrowError = false
    private var errorMessage = "Test error"

    fun setSubscriptions(subscriptions: List<Subscription>) {
        this.subscriptions.clear()
        this.subscriptions.addAll(subscriptions)
    }

    fun addSubscription(subscription: Subscription) {
        subscriptions.add(subscription)
    }

    fun setShouldThrowError(shouldThrow: Boolean, message: String = "Test error") {
        shouldThrowError = shouldThrow
        errorMessage = message
    }

    private fun checkForError() {
        if (shouldThrowError) {
            throw RuntimeException(errorMessage)
        }
    }

    override fun getAllSubscriptions(): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.toList())
    }

    override fun getActiveSubscriptions(): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { it.isActive })
    }

    override fun getInactiveSubscriptions(): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { !it.isActive })
    }

    override fun getSubscriptionById(id: String): Flow<Subscription?> {
        checkForError()
        return flowOf(subscriptions.find { it.id == id })
    }

    override suspend fun getSubscriptionByIdSync(id: String): Subscription? {
        checkForError()
        return subscriptions.find { it.id == id }
    }

    override suspend fun insertSubscription(subscription: Subscription) {
        checkForError()
        subscriptions.removeIf { it.id == subscription.id }
        subscriptions.add(subscription)
    }

    override suspend fun insertSubscriptions(subscriptions: List<Subscription>) {
        checkForError()
        subscriptions.forEach { insertSubscription(it) }
    }

    override suspend fun updateSubscription(subscription: Subscription) {
        checkForError()
        val index = subscriptions.indexOfFirst { it.id == subscription.id }
        if (index != -1) {
            subscriptions[index] = subscription
        }
    }

    override suspend fun deleteSubscription(subscription: Subscription) {
        checkForError()
        subscriptions.removeIf { it.id == subscription.id }
    }

    override suspend fun deleteSubscriptionById(id: String) {
        checkForError()
        subscriptions.removeIf { it.id == id }
    }

    override suspend fun deleteAllSubscriptions() {
        checkForError()
        subscriptions.clear()
    }

    override fun getSubscriptionsByCategory(categoryId: String): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { it.category.id == categoryId })
    }

    override fun getTrialSubscriptions(): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { it.isTrialPeriod })
    }

    override fun getUpcomingRenewals(withinDays: Int): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { it.isDueForRenewal(withinDays) })
    }

    override fun getTrialsEndingSoon(withinDays: Int): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { it.isTrialEndingSoon(withinDays) })
    }

    override fun searchSubscriptions(query: String): Flow<List<Subscription>> {
        checkForError()
        return flowOf(subscriptions.filter { 
            it.name.contains(query, ignoreCase = true) || 
            it.description?.contains(query, ignoreCase = true) == true 
        })
    }

    override fun getSubscriptionsSorted(sortBy: String): Flow<List<Subscription>> {
        checkForError()
        val sorted = when (sortBy) {
            "name" -> subscriptions.sortedBy { it.name }
            "cost" -> subscriptions.sortedBy { it.cost.toDouble() }
            "renewal_date" -> subscriptions.sortedBy { it.nextRenewalDate }
            else -> subscriptions
        }
        return flowOf(sorted)
    }

    override fun getActiveSubscriptionCount(): Flow<Int> {
        checkForError()
        return flowOf(subscriptions.count { it.isActive })
    }

    override fun getTrialSubscriptionCount(): Flow<Int> {
        checkForError()
        return flowOf(subscriptions.count { it.isTrialPeriod })
    }

    override fun getTotalMonthlyCost(currency: Currency): Flow<Double> {
        checkForError()
        val total = subscriptions
            .filter { it.isActive && it.cost.currency == currency }
            .sumOf { it.monthlyEquivalent.toDouble() }
        return flowOf(total)
    }

    override fun getTotalYearlyCost(currency: Currency): Flow<Double> {
        checkForError()
        val total = subscriptions
            .filter { it.isActive && it.cost.currency == currency }
            .sumOf { it.yearlyEquivalent.toDouble() }
        return flowOf(total)
    }

    override fun getMonthlyCostByCategory(currency: Currency): Flow<Map<String, Double>> {
        checkForError()
        val costByCategory = subscriptions
            .filter { it.isActive && it.cost.currency == currency }
            .groupBy { it.category.id }
            .mapValues { (_, subs) -> subs.sumOf { it.monthlyEquivalent.toDouble() } }
        return flowOf(costByCategory)
    }

    override suspend fun updateSubscriptionActiveStatus(id: String, isActive: Boolean) {
        checkForError()
        val subscription = subscriptions.find { it.id == id }
        if (subscription != null) {
            val updated = subscription.withActiveStatus(isActive)
            updateSubscription(updated)
        }
    }

    override suspend fun updateSubscriptionRenewalDate(id: String, newDate: java.time.LocalDate) {
        checkForError()
        val subscription = subscriptions.find { it.id == id }
        if (subscription != null) {
            val updated = subscription.copy(nextRenewalDate = newDate)
            updateSubscription(updated)
        }
    }

    override suspend fun endTrialPeriod(id: String) {
        checkForError()
        val subscription = subscriptions.find { it.id == id }
        if (subscription != null) {
            val updated = subscription.withTrialEnded()
            updateSubscription(updated)
        }
    }
}

/**
 * Fake implementation of CategoryRepository for testing
 */
class FakeCategoryRepository : CategoryRepository {
    private val categories = mutableListOf<Category>()
    private var shouldThrowError = false
    private var errorMessage = "Test error"

    fun setCategories(categories: List<Category>) {
        this.categories.clear()
        this.categories.addAll(categories)
    }

    fun setShouldThrowError(shouldThrow: Boolean, message: String = "Test error") {
        shouldThrowError = shouldThrow
        errorMessage = message
    }

    private fun checkForError() {
        if (shouldThrowError) {
            throw RuntimeException(errorMessage)
        }
    }

    override fun getAllCategories(): Flow<List<Category>> {
        checkForError()
        return flowOf(categories.toList())
    }

    override fun getCategoryById(id: String): Flow<Category?> {
        checkForError()
        return flowOf(categories.find { it.id == id })
    }

    override suspend fun getCategoryByIdSync(id: String): Category? {
        checkForError()
        return categories.find { it.id == id }
    }

    override suspend fun insertCategory(category: Category) {
        checkForError()
        categories.removeIf { it.id == category.id }
        categories.add(category)
    }

    override suspend fun insertCategories(categories: List<Category>) {
        checkForError()
        categories.forEach { insertCategory(it) }
    }

    override suspend fun updateCategory(category: Category) {
        checkForError()
        val index = categories.indexOfFirst { it.id == category.id }
        if (index != -1) {
            categories[index] = category
        }
    }

    override suspend fun deleteCategory(category: Category) {
        checkForError()
        categories.removeIf { it.id == category.id }
    }

    override suspend fun deleteCategoryById(id: String) {
        checkForError()
        categories.removeIf { it.id == id }
    }

    override suspend fun deleteAllCategories() {
        checkForError()
        categories.clear()
    }

    override fun searchCategories(searchQuery: String): Flow<List<Category>> {
        checkForError()
        return flowOf(categories.filter { it.name.contains(searchQuery, ignoreCase = true) })
    }

    override fun getCategoryCount(): Flow<Int> {
        checkForError()
        return flowOf(categories.size)
    }

    override suspend fun getCategoryByName(name: String): Category? {
        checkForError()
        return categories.find { it.name == name }
    }

    override suspend fun categoryExists(id: String): Boolean {
        checkForError()
        return categories.any { it.id == id }
    }

    override suspend fun categoryNameExists(name: String): Boolean {
        checkForError()
        return categories.any { it.name == name }
    }

    override suspend fun initializeDefaultCategories() {
        checkForError()
        // Add default categories if none exist
        if (categories.isEmpty()) {
            categories.addAll(Category.DEFAULT_CATEGORIES)
        }
    }
}

/**
 * Fake implementation of SettingsRepository for testing
 */
class FakeSettingsRepository : SettingsRepository {
    private var userPreferences = com.subscriptionmanager.data.local.preferences.UserPreferences()
    private var shouldThrowError = false
    private var errorMessage = "Test error"

    fun setUserPreferences(preferences: com.subscriptionmanager.data.local.preferences.UserPreferences) {
        userPreferences = preferences
    }

    fun setShouldThrowError(shouldThrow: Boolean, message: String = "Test error") {
        shouldThrowError = shouldThrow
        errorMessage = message
    }

    private fun checkForError() {
        if (shouldThrowError) {
            throw RuntimeException(errorMessage)
        }
    }

    override fun getUserPreferences(): Flow<com.subscriptionmanager.data.local.preferences.UserPreferences> {
        checkForError()
        return flowOf(userPreferences)
    }

    override suspend fun updateTheme(theme: com.subscriptionmanager.data.local.preferences.Theme) {
        checkForError()
        userPreferences = userPreferences.copy(theme = theme)
    }

    override suspend fun updateLanguage(language: String) {
        checkForError()
        userPreferences = userPreferences.copy(language = language)
    }

    override suspend fun updateCurrency(currency: String) {
        checkForError()
        userPreferences = userPreferences.copy(currency = currency)
    }

    override suspend fun updateNotificationPreferences(preferences: com.subscriptionmanager.data.local.preferences.NotificationPreferences) {
        checkForError()
        userPreferences = userPreferences.copy(
            notificationsEnabled = preferences.enabled,
            renewalNotificationDays = preferences.renewalDays,
            trialNotificationDays = preferences.trialDays
        )
    }

    override suspend fun updateFirstLaunch(isFirstLaunch: Boolean) {
        checkForError()
        userPreferences = userPreferences.copy(isFirstLaunch = isFirstLaunch)
    }

    override suspend fun clearAllPreferences() {
        checkForError()
        userPreferences = com.subscriptionmanager.data.local.preferences.UserPreferences()
    }
}

/**
 * Fake implementation of NotificationManager for testing
 */
class FakeNotificationManager : NotificationManager {
    private val shownNotifications = mutableListOf<String>()
    private var channelsCreated = false
    private var hasPermission = true
    private var shouldThrowError = false
    private var errorMessage = "Test error"

    fun getShownNotifications(): List<String> = shownNotifications.toList()
    fun isChannelsCreated(): Boolean = channelsCreated

    fun setShouldThrowError(shouldThrow: Boolean, message: String = "Test error") {
        shouldThrowError = shouldThrow
        errorMessage = message
    }

    fun setHasPermission(hasPermission: Boolean) {
        this.hasPermission = hasPermission
    }

    private fun checkForError() {
        if (shouldThrowError) {
            throw RuntimeException(errorMessage)
        }
    }

    override suspend fun showRenewalNotification(subscription: Subscription) {
        checkForError()
        shownNotifications.add("renewal_${subscription.id}")
    }

    override suspend fun showTrialEndNotification(subscription: Subscription) {
        checkForError()
        shownNotifications.add("trial_${subscription.id}")
    }

    override fun createNotificationChannels() {
        checkForError()
        channelsCreated = true
    }

    override fun hasNotificationPermission(): Boolean {
        checkForError()
        return hasPermission
    }

    override fun requestNotificationPermission() {
        checkForError()
        // In a real implementation, this would request permission
        // For testing, we just simulate the request
    }

    fun reset() {
        shownNotifications.clear()
        channelsCreated = false
        hasPermission = true
        shouldThrowError = false
    }
}