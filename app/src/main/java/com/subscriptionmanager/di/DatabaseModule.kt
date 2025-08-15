package com.subscriptionmanager.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.dao.SubscriptionDao
import com.subscriptionmanager.domain.model.Category
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for database dependencies.
 * Provides Room database and DAO instances.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    /**
     * Migration from version 1 to 2 - Add notification preferences
     * Example migration strategy for adding notification-related columns
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add notification preferences to subscriptions table
            database.execSQL("ALTER TABLE subscriptions ADD COLUMN notificationEnabled INTEGER NOT NULL DEFAULT 1")
            database.execSQL("ALTER TABLE subscriptions ADD COLUMN reminderDaysBefore INTEGER NOT NULL DEFAULT 3")
        }
    }
    
    /**
     * Migration from version 2 to 3 - Add user preferences table
     * Example migration for adding new tables
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create user preferences table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS user_preferences (
                    id INTEGER PRIMARY KEY NOT NULL,
                    theme_mode TEXT NOT NULL DEFAULT 'SYSTEM',
                    currency TEXT NOT NULL DEFAULT 'USD',
                    language TEXT NOT NULL DEFAULT 'en',
                    notifications_enabled INTEGER NOT NULL DEFAULT 1,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
            """.trimIndent())
        }
    }
    
    /**
     * Migration from version 3 to 4 - Add indexes for performance
     * Example migration for adding database indexes
     */
    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add indexes for better query performance
            database.execSQL("CREATE INDEX IF NOT EXISTS index_subscriptions_category_id ON subscriptions(categoryId)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_subscriptions_next_renewal_date ON subscriptions(nextRenewalDate)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_subscriptions_is_active ON subscriptions(isActive)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_subscriptions_is_trial ON subscriptions(isTrialPeriod)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_subscriptions_trial_end_date ON subscriptions(trialEndDate)")
        }
    }
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .addMigrations(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4
        )
        // Enable WAL mode for better concurrent access
        .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
        // Enable fallback to destructive migration for development
        .fallbackToDestructiveMigration()
        // Add callback to initialize default categories
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Initialize default categories when database is first created
                initializeDefaultCategoriesSync(db)
            }
        })
        .build()
    }
    
    private fun initializeDefaultCategoriesSync(db: SupportSQLiteDatabase) {
        // Insert default categories directly into the database
        Category.DEFAULT_CATEGORIES.forEach { category ->
            db.execSQL(
                "INSERT OR IGNORE INTO categories (id, name, colorHex, icon) VALUES (?, ?, ?, ?)",
                arrayOf(category.id, category.name, category.colorHex, category.icon)
            )
        }
    }
    
    @Provides
    fun provideSubscriptionDao(database: AppDatabase): SubscriptionDao {
        return database.subscriptionDao()
    }
    
    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }
}