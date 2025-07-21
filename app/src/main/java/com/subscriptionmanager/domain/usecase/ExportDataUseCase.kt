package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.ExportData
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.domain.security.SecurityManager
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Use case for exporting subscription and category data with encryption
 */
class ExportDataUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val categoryRepository: CategoryRepository,
    private val securityManager: SecurityManager
) {
    
    /**
     * Exports all subscription and category data as encrypted string
     * 
     * @param password The password to encrypt the data with
     * @return Result containing the encrypted data string or error
     */
    suspend operator fun invoke(password: String): Result<String> {
        return try {
            // Validate password
            if (password.isBlank()) {
                return Result.failure(IllegalArgumentException("Password cannot be empty"))
            }
            
            if (password.length < 8) {
                return Result.failure(IllegalArgumentException("Password must be at least 8 characters long"))
            }
            
            // Collect all data
            val subscriptions = subscriptionRepository.getAllSubscriptions().first()
            val categories = categoryRepository.getAllCategories().first()
            
            // Create export data structure
            val exportData = ExportData(
                subscriptions = subscriptions,
                categories = categories,
                exportTimestamp = LocalDateTime.now(),
                appVersion = "1.0.0", // TODO: Get from BuildConfig when available
                formatVersion = ExportData.CURRENT_FORMAT_VERSION
            )
            
            // Serialize to JSON
            val jsonData = Json.encodeToString(exportData)
            
            // Encrypt the JSON data
            val encryptedData = securityManager.encryptBackupData(jsonData, password)
            
            Result.success(encryptedData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Gets a preview of what will be exported (without encryption)
     * 
     * @return Result containing export statistics
     */
    suspend fun getExportPreview(): Result<ExportPreview> {
        return try {
            val subscriptions = subscriptionRepository.getAllSubscriptions().first()
            val categories = categoryRepository.getAllCategories().first()
            
            val preview = ExportPreview(
                subscriptionCount = subscriptions.size,
                categoryCount = categories.size,
                activeSubscriptionCount = subscriptions.count { it.isActive },
                trialSubscriptionCount = subscriptions.count { it.isTrialPeriod }
            )
            
            Result.success(preview)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * Data class representing export preview information
 */
data class ExportPreview(
    val subscriptionCount: Int,
    val categoryCount: Int,
    val activeSubscriptionCount: Int,
    val trialSubscriptionCount: Int
)