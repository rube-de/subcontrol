package com.subscriptionmanager.data.local.database.dao

import androidx.room.*
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

data class CategoryCostResult(
    val categoryId: String,
    val totalCost: Double
)

/**
 * Data Access Object for subscription operations
 */
@Dao
interface SubscriptionDao {
    
    // Basic CRUD operations
    
    @Query("SELECT * FROM subscriptions")
    fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>
    
    @Query("SELECT * FROM subscriptions WHERE id = :id")
    fun getSubscriptionById(id: String): Flow<SubscriptionEntity?>
    
    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun getSubscriptionByIdSync(id: String): SubscriptionEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: SubscriptionEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptions(subscriptions: List<SubscriptionEntity>)
    
    @Update
    suspend fun updateSubscription(subscription: SubscriptionEntity)
    
    @Delete
    suspend fun deleteSubscription(subscription: SubscriptionEntity)
    
    @Query("DELETE FROM subscriptions WHERE id = :id")
    suspend fun deleteSubscriptionById(id: String)
    
    @Query("DELETE FROM subscriptions")
    suspend fun deleteAllSubscriptions()
    
    // Complex queries for business logic
    
    @Query("SELECT * FROM subscriptions WHERE isActive = 1")
    fun getActiveSubscriptions(): Flow<List<SubscriptionEntity>>
    
    @Query("SELECT * FROM subscriptions WHERE isActive = 0")
    fun getInactiveSubscriptions(): Flow<List<SubscriptionEntity>>
    
    @Query("SELECT * FROM subscriptions WHERE categoryId = :categoryId")
    fun getSubscriptionsByCategory(categoryId: String): Flow<List<SubscriptionEntity>>
    
    @Query("SELECT * FROM subscriptions WHERE isTrialPeriod = 1 AND isActive = 1")
    fun getTrialSubscriptions(): Flow<List<SubscriptionEntity>>
    
    @Query("""
        SELECT * FROM subscriptions 
        WHERE isActive = 1 
        AND nextRenewalDate <= :endDate 
        AND nextRenewalDate >= :startDate
        ORDER BY nextRenewalDate ASC
    """)
    fun getUpcomingRenewals(startDate: LocalDate, endDate: LocalDate): Flow<List<SubscriptionEntity>>
    
    @Query("""
        SELECT * FROM subscriptions 
        WHERE isTrialPeriod = 1 
        AND isActive = 1 
        AND trialEndDate <= :endDate 
        AND trialEndDate >= :startDate
        ORDER BY trialEndDate ASC
    """)
    fun getTrialsEndingSoon(startDate: LocalDate, endDate: LocalDate): Flow<List<SubscriptionEntity>>
    
    @Query("""
        SELECT * FROM subscriptions 
        WHERE isActive = 1 
        AND (name LIKE '%' || :searchQuery || '%' 
        OR description LIKE '%' || :searchQuery || '%')
        ORDER BY name ASC
    """)
    fun searchSubscriptions(searchQuery: String): Flow<List<SubscriptionEntity>>
    
    @Query("""
        SELECT * FROM subscriptions 
        WHERE isActive = 1 
        ORDER BY 
        CASE WHEN :sortBy = 'name' THEN name END ASC,
        CASE WHEN :sortBy = 'cost' THEN CAST(costAmount AS REAL) END ASC,
        CASE WHEN :sortBy = 'renewal_date' THEN nextRenewalDate END ASC,
        CASE WHEN :sortBy = 'created_date' THEN createdAt END DESC
    """)
    fun getSubscriptionsSorted(sortBy: String): Flow<List<SubscriptionEntity>>
    
    @Query("SELECT COUNT(*) FROM subscriptions WHERE isActive = 1")
    fun getActiveSubscriptionCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM subscriptions WHERE isTrialPeriod = 1 AND isActive = 1")
    fun getTrialSubscriptionCount(): Flow<Int>
    
    @Query("""
        SELECT SUM(
            CASE billingCycle
                WHEN 'DAILY' THEN CAST(costAmount AS REAL) * 30
                WHEN 'WEEKLY' THEN CAST(costAmount AS REAL) * 4.33
                WHEN 'MONTHLY' THEN CAST(costAmount AS REAL)
                WHEN 'YEARLY' THEN CAST(costAmount AS REAL) / 12
                ELSE 0
            END
        ) FROM subscriptions WHERE isActive = 1 AND costCurrency = :currency
    """)
    fun getTotalMonthlyCostByCurrency(currency: String): Flow<Double?>
    
    @Query("""
        SELECT SUM(
            CASE billingCycle
                WHEN 'DAILY' THEN CAST(costAmount AS REAL) * 365
                WHEN 'WEEKLY' THEN CAST(costAmount AS REAL) * 52
                WHEN 'MONTHLY' THEN CAST(costAmount AS REAL) * 12
                WHEN 'YEARLY' THEN CAST(costAmount AS REAL)
                ELSE 0
            END
        ) FROM subscriptions WHERE isActive = 1 AND costCurrency = :currency
    """)
    fun getTotalYearlyCostByCurrency(currency: String): Flow<Double?>
    
    @Query("""
        SELECT categoryId, SUM(
            CASE billingCycle
                WHEN 'DAILY' THEN CAST(costAmount AS REAL) * 30
                WHEN 'WEEKLY' THEN CAST(costAmount AS REAL) * 4.33
                WHEN 'MONTHLY' THEN CAST(costAmount AS REAL)
                WHEN 'YEARLY' THEN CAST(costAmount AS REAL) / 12
                ELSE 0
            END
        ) as totalCost
        FROM subscriptions 
        WHERE isActive = 1 AND costCurrency = :currency
        GROUP BY categoryId
    """)
    fun getMonthlyCostByCategory(currency: String): Flow<List<CategoryCostResult>>
    
    @Query("""
        UPDATE subscriptions 
        SET isActive = :isActive, updatedAt = :updatedAt 
        WHERE id = :id
    """)
    suspend fun updateSubscriptionActiveStatus(id: String, isActive: Boolean, updatedAt: LocalDateTime)
    
    @Query("""
        UPDATE subscriptions 
        SET nextRenewalDate = :nextRenewalDate, updatedAt = :updatedAt 
        WHERE id = :id
    """)
    suspend fun updateSubscriptionRenewalDate(id: String, nextRenewalDate: LocalDate, updatedAt: LocalDateTime)
    
    @Query("""
        UPDATE subscriptions 
        SET isTrialPeriod = 0, trialEndDate = NULL, updatedAt = :updatedAt 
        WHERE id = :id
    """)
    suspend fun endTrialPeriod(id: String, updatedAt: LocalDateTime)
}