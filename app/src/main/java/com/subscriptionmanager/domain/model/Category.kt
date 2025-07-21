package com.subscriptionmanager.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Represents a subscription category for organization and analytics
 */
@Serializable
data class Category(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: String, // Store color as hex string instead of Compose Color
    val icon: String
) {
    companion object {
        /**
         * Default categories with predefined colors and icons
         */
        val DEFAULT_CATEGORIES = listOf(
            Category(
                id = "entertainment",
                name = "Entertainment",
                colorHex = "#E91E63",
                icon = "play_circle"
            ),
            Category(
                id = "productivity",
                name = "Productivity",
                colorHex = "#2196F3",
                icon = "work"
            ),
            Category(
                id = "health_fitness",
                name = "Health & Fitness",
                colorHex = "#4CAF50",
                icon = "fitness_center"
            ),
            Category(
                id = "education",
                name = "Education",
                colorHex = "#FF9800",
                icon = "school"
            ),
            Category(
                id = "news_media",
                name = "News & Media",
                colorHex = "#9C27B0",
                icon = "newspaper"
            ),
            Category(
                id = "utilities",
                name = "Utilities",
                colorHex = "#607D8B",
                icon = "build"
            ),
            Category(
                id = "gaming",
                name = "Gaming",
                colorHex = "#FF5722",
                icon = "sports_esports"
            ),
            Category(
                id = "other",
                name = "Other",
                colorHex = "#795548",
                icon = "category"
            )
        )

        /**
         * Gets a default category by ID
         */
        fun getDefaultCategory(id: String): Category? {
            return DEFAULT_CATEGORIES.find { it.id == id }
        }

        /**
         * Gets the default "Other" category
         */
        fun getOtherCategory(): Category {
            return DEFAULT_CATEGORIES.last()
        }
    }
}