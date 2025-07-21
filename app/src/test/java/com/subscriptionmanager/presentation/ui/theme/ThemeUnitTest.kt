package com.subscriptionmanager.presentation.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import org.junit.Test
import org.junit.Assert.*

class ThemeUnitTest {

    @Test
    fun `light theme colors are correctly defined`() {
        // Test that light theme colors are not null and have expected values
        assertNotNull(md_theme_light_primary)
        assertNotNull(md_theme_light_onPrimary)
        assertNotNull(md_theme_light_background)
        assertNotNull(md_theme_light_surface)
        
        // Test specific color values
        assertEquals(Color(0xFF6750A4), md_theme_light_primary)
        assertEquals(Color(0xFFFFFFFF), md_theme_light_onPrimary)
        assertEquals(Color(0xFFFFFBFE), md_theme_light_background)
    }

    @Test
    fun `dark theme colors are correctly defined`() {
        // Test that dark theme colors are not null and have expected values
        assertNotNull(md_theme_dark_primary)
        assertNotNull(md_theme_dark_onPrimary)
        assertNotNull(md_theme_dark_background)
        assertNotNull(md_theme_dark_surface)
        
        // Test specific color values
        assertEquals(Color(0xFFD0BCFF), md_theme_dark_primary)
        assertEquals(Color(0xFF381E72), md_theme_dark_onPrimary)
        assertEquals(Color(0xFF1C1B1F), md_theme_dark_background)
    }

    @Test
    fun `category colors are properly defined`() {
        // Test that category colors list is not empty and has expected size
        assertTrue(CategoryColors.isNotEmpty())
        assertEquals(10, CategoryColors.size)
        
        // Test that all colors are unique
        val uniqueColors = CategoryColors.toSet()
        assertEquals(CategoryColors.size, uniqueColors.size)
    }

    @Test
    fun `subscription status colors are defined`() {
        // Test subscription status colors
        assertNotNull(SubscriptionActive)
        assertNotNull(SubscriptionInactive)
        assertNotNull(SubscriptionTrial)
        assertNotNull(SubscriptionExpiring)
        
        // Test specific values
        assertEquals(Color(0xFF4CAF50), SubscriptionActive)
        assertEquals(Color(0xFF9E9E9E), SubscriptionInactive)
        assertEquals(Color(0xFFFF9800), SubscriptionTrial)
        assertEquals(Color(0xFFFF5722), SubscriptionExpiring)
    }

    @Test
    fun `chart colors are properly defined`() {
        // Test that chart colors list is not empty and has expected size
        assertTrue(ChartColors.isNotEmpty())
        assertEquals(10, ChartColors.size)
        
        // Test that all colors are unique
        val uniqueColors = ChartColors.toSet()
        assertEquals(ChartColors.size, uniqueColors.size)
    }

    @Test
    fun `typography scale is properly defined`() {
        // Test that typography is not null
        assertNotNull(Typography)
        
        // Test display styles
        assertEquals(57.sp, Typography.displayLarge.fontSize)
        assertEquals(45.sp, Typography.displayMedium.fontSize)
        assertEquals(36.sp, Typography.displaySmall.fontSize)
        
        // Test headline styles
        assertEquals(32.sp, Typography.headlineLarge.fontSize)
        assertEquals(28.sp, Typography.headlineMedium.fontSize)
        assertEquals(24.sp, Typography.headlineSmall.fontSize)
        
        // Test title styles
        assertEquals(22.sp, Typography.titleLarge.fontSize)
        assertEquals(16.sp, Typography.titleMedium.fontSize)
        assertEquals(14.sp, Typography.titleSmall.fontSize)
        
        // Test body styles
        assertEquals(16.sp, Typography.bodyLarge.fontSize)
        assertEquals(14.sp, Typography.bodyMedium.fontSize)
        assertEquals(12.sp, Typography.bodySmall.fontSize)
        
        // Test label styles
        assertEquals(14.sp, Typography.labelLarge.fontSize)
        assertEquals(12.sp, Typography.labelMedium.fontSize)
        assertEquals(11.sp, Typography.labelSmall.fontSize)
    }

    @Test
    fun `theme mode enum has all expected values`() {
        val themeValues = ThemeMode.values()
        assertEquals(3, themeValues.size)
        assertTrue(themeValues.contains(ThemeMode.SYSTEM))
        assertTrue(themeValues.contains(ThemeMode.LIGHT))
        assertTrue(themeValues.contains(ThemeMode.DARK))
    }
}