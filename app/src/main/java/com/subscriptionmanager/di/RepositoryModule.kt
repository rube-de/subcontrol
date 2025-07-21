package com.subscriptionmanager.di

import com.subscriptionmanager.data.repository.CategoryRepositoryImpl
import com.subscriptionmanager.data.repository.SettingsRepositoryImpl
import com.subscriptionmanager.data.repository.SubscriptionRepositoryImpl
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SettingsRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt module for repository dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    abstract fun bindSubscriptionRepository(
        subscriptionRepositoryImpl: SubscriptionRepositoryImpl
    ): SubscriptionRepository
    
    @Binds
    abstract fun bindCategoryRepository(
        categoryRepositoryImpl: CategoryRepositoryImpl
    ): CategoryRepository
    
    @Binds
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository
}