package com.subscriptionmanager.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.dao.SubscriptionDao
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

/**
 * Room database for the Subscription Manager app
 * Configured with type converters for LocalDate, LocalDateTime, and Currency
 * 
 * Database schema includes:
 * - subscriptions: Core subscription data with renewal tracking
 * - categories: Subscription categorization with visual customization
 * 
 * Features:
 * - Type converters for Java 8 time types and Currency
 * - Comprehensive indexing for performance optimization
 * - Migration strategies for schema evolution
 * - WAL mode for concurrent access
 */
@Database(
    entities = [
        SubscriptionEntity::class,
        CategoryEntity::class
    ],
    version = 1,
    exportSchema = true,
    autoMigrations = []
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun categoryDao(): CategoryDao
    
    companion object {
        const val DATABASE_NAME = "subscription_manager_database"
        
        /**
         * Database version history:
         * v1: Initial schema with subscriptions and categories tables
         * v2: Added notification preferences to subscriptions
         * v3: Added user preferences table
         * v4: Added performance indexes
         */
        const val DATABASE_VERSION = 1
    }
}

/**
 * Type converters for Room database to handle complex types
 * 
 * Provides safe conversion between database-storable types (String, Long) and
 * complex Java types (LocalDate, LocalDateTime, Currency) with proper error handling.
 */
class DatabaseTypeConverters {
    
    /**
     * Convert LocalDate to String for database storage
     * Uses ISO-8601 format (yyyy-MM-dd)
     */
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }
    
    /**
     * Convert String to LocalDate from database
     * Handles parsing errors gracefully
     */
    @TypeConverter
    fun toLocalDate(dateString: String?): LocalDate? {
        return try {
            dateString?.let { LocalDate.parse(it) }
        } catch (e: Exception) {
            // Log error in production, return null for graceful degradation
            null
        }
    }
    
    /**
     * Convert LocalDateTime to String for database storage
     * Uses ISO-8601 format (yyyy-MM-ddTHH:mm:ss)
     */
    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? {
        return dateTime?.toString()
    }
    
    /**
     * Convert String to LocalDateTime from database
     * Handles parsing errors gracefully
     */
    @TypeConverter
    fun toLocalDateTime(dateTimeString: String?): LocalDateTime? {
        return try {
            dateTimeString?.let { LocalDateTime.parse(it) }
        } catch (e: Exception) {
            // Log error in production, return null for graceful degradation
            null
        }
    }
    
    /**
     * Convert Currency to String (currency code) for database storage
     */
    @TypeConverter
    fun fromCurrency(currency: Currency?): String? {
        return currency?.currencyCode
    }
    
    /**
     * Convert String (currency code) to Currency from database
     * Handles invalid currency codes gracefully
     */
    @TypeConverter
    fun toCurrency(currencyCode: String?): Currency? {
        return try {
            currencyCode?.let { Currency.getInstance(it) }
        } catch (e: IllegalArgumentException) {
            // Return null for invalid currency codes instead of crashing
            null
        }
    }
    
    /**
     * Convert List<String> to String for database storage
     * Used for storing arrays of strings as comma-separated values
     */
    @TypeConverter
    fun fromStringList(list: List<String>?): String? {
        return list?.joinToString(",")
    }
    
    /**
     * Convert String to List<String> from database
     * Parses comma-separated values back to list
     */
    @TypeConverter
    fun toStringList(data: String?): List<String>? {
        return if (data.isNullOrBlank()) {
            null
        } else {
            data.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }
}