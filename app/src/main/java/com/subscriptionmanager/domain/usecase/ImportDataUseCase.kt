package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.ExportData
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.domain.security.SecurityManager
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Use case for importing subscription and category data with decryption
 */
class ImportDataUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val categoryRepository: CategoryRepository,
    private val securityManager: SecurityManager
) {
    
    /**
     * Imports subscription and category data from encrypted string
     * 
     * @param encryptedData The encrypted data string
     * @param password The password to decrypt the data with
     * @param replaceExisting Whether to replace existing data or merge
     * @return Result indicating success or failure with details
     */
    suspend operator fun invoke(
        encryptedData: String, 
        password: String, 
        replaceExisting: Boolean = false
    ): Result<ImportResult> {
        return try {
            // Validate inputs
            if (encryptedData.isBlank()) {
                return Result.failure(IllegalArgumentException("Encrypted data cannot be empty"))
            }
            
            if (password.isBlank()) {
                return Result.failure(IllegalArgumentException("Password cannot be empty"))
            }
            
            // Validate encrypted data format
            if (!securityManager.isValidEncryptedData(encryptedData)) {
                return Result.failure(IllegalArgumentException("Invalid encrypted data format"))
            }
            
            // Decrypt the data
            val jsonData = try {
                securityManager.decryptBackupData(encryptedData, password)
            } catch (e: SecurityException) {
                return Result.failure(IllegalArgumentException("Invalid password or corrupted data", e))
            }
            
            // Parse JSON data
            val exportData = try {
                Json.decodeFromString<ExportData>(jsonData)
            } catch (e: Exception) {
                return Result.failure(IllegalArgumentException("Invalid backup data format", e))
            }
            
            // Validate export data
            val validationResult = validateExportData(exportData)
            if (!validationResult.isValid) {
                return Result.failure(IllegalArgumentException("Invalid backup data: ${validationResult.errors.joinToString(", ")}"))
            }
            
            // Clear existing data if requested
            if (replaceExisting) {
                subscriptionRepository.deleteAllSubscriptions()
                categoryRepository.deleteAllCategories()
            }
            
            // Import categories first (subscriptions depend on them)
            var importedCategories = 0
            var skippedCategories = 0
            
            for (category in exportData.categories) {
                try {
                    // Check if category already exists (by name to avoid duplicates)
                    val existingCategory = categoryRepository.getCategoryByName(category.name)
                    if (existingCategory == null || replaceExisting) {
                        categoryRepository.insertCategory(category)
                        importedCategories++
                    } else {
                        skippedCategories++
                    }
                } catch (e: Exception) {
                    // Log error but continue with other categories
                    skippedCategories++
                }
            }
            
            // Import subscriptions
            var importedSubscriptions = 0
            var skippedSubscriptions = 0
            
            for (subscription in exportData.subscriptions) {
                try {
                    // Validate subscription data
                    val subscriptionErrors = subscription.validate()
                    if (subscriptionErrors.isNotEmpty()) {
                        skippedSubscriptions++
                        continue
                    }
                    
                    // Note: In a real implementation, you might want to check for duplicates
                    // by ID or use a more sophisticated duplicate detection
                    
                    subscriptionRepository.insertSubscription(subscription)
                    importedSubscriptions++
                } catch (e: Exception) {
                    // Log error but continue with other subscriptions
                    skippedSubscriptions++
                }
            }
            
            val result = ImportResult(
                totalSubscriptions = exportData.subscriptions.size,
                importedSubscriptions = importedSubscriptions,
                skippedSubscriptions = skippedSubscriptions,
                totalCategories = exportData.categories.size,
                importedCategories = importedCategories,
                skippedCategories = skippedCategories,
                exportTimestamp = exportData.exportTimestamp,
                appVersion = exportData.appVersion
            )
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Validates the export data structure and content
     */
    private fun validateExportData(exportData: ExportData): ValidationResult {
        val errors = mutableListOf<String>()
        
        // Check format version compatibility
        if (exportData.formatVersion > ExportData.CURRENT_FORMAT_VERSION) {
            errors.add("Backup was created with a newer version of the app")
        }
        
        // Note: Individual subscription validation is handled during import loop
        // to allow skipping invalid items rather than failing the entire import
        
        // Validate categories
        if (exportData.categories.isEmpty()) {
            errors.add("Backup must contain at least one category")
        }
        
        exportData.categories.forEach { category ->
            if (category.name.isBlank()) {
                errors.add("Category name cannot be empty")
            }
        }
        
        return ValidationResult(errors.isEmpty(), errors)
    }
}

/**
 * Result of import operation with statistics
 */
data class ImportResult(
    val totalSubscriptions: Int,
    val importedSubscriptions: Int,
    val skippedSubscriptions: Int,
    val totalCategories: Int,
    val importedCategories: Int,
    val skippedCategories: Int,
    val exportTimestamp: java.time.LocalDateTime,
    val appVersion: String
) {
    val hasSkippedItems: Boolean
        get() = skippedSubscriptions > 0 || skippedCategories > 0
}

/**
 * Result of data validation
 */
private data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)