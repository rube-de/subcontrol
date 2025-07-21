package com.subscriptionmanager.domain.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data class representing the complete export data structure
 * Contains all subscription and category data for backup/restore operations
 */
@Serializable
data class ExportData(
    val subscriptions: List<Subscription>,
    val categories: List<Category>,
    val exportTimestamp: @Serializable(with = LocalDateTimeSerializer::class) LocalDateTime,
    val appVersion: String,
    val formatVersion: Int = 1
) {
    companion object {
        const val CURRENT_FORMAT_VERSION = 1
    }
}