package com.subscriptionmanager.presentation.ui.accessibility

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Base class for accessibility tests providing common utilities and assertions.
 */
abstract class BaseAccessibilityTest {

    protected val context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * Minimum touch target size according to Material Design guidelines (48dp)
     */
    private val minimumTouchTargetSize = 48.dp

    /**
     * Minimum contrast ratio for normal text (4.5:1 according to WCAG AA)
     */
    private val minimumContrastRatio = 4.5

    /**
     * Minimum contrast ratio for large text (3:1 according to WCAG AA)
     */
    private val minimumLargeTextContrastRatio = 3.0

    /**
     * Verifies that all clickable elements have proper touch target sizes
     */
    protected fun SemanticsNodeInteractionsProvider.verifyTouchTargetSizes() {
        onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            .forEach { node ->
                val bounds = node.boundsInRoot
                val width = bounds.width
                val height = bounds.height
                
                assert(width >= minimumTouchTargetSize.value) {
                    "Touch target width (${width}dp) is smaller than minimum (${minimumTouchTargetSize.value}dp) " +
                    "for node: ${node.config[SemanticsProperties.ContentDescription]}"
                }
                
                assert(height >= minimumTouchTargetSize.value) {
                    "Touch target height (${height}dp) is smaller than minimum (${minimumTouchTargetSize.value}dp) " +
                    "for node: ${node.config[SemanticsProperties.ContentDescription]}"
                }
            }
    }

    /**
     * Verifies that all text elements have proper content descriptions or text
     */
    protected fun SemanticsNodeInteractionsProvider.verifyContentDescriptions() {
        onAllNodes(hasText("", substring = true) or hasContentDescription("", substring = true))
            .fetchSemanticsNodes()
            .forEach { node ->
                val hasText = node.config.contains(SemanticsProperties.Text)
                val hasContentDescription = node.config.contains(SemanticsProperties.ContentDescription)
                
                assert(hasText || hasContentDescription) {
                    "Node should have either text or content description for screen readers"
                }
            }
    }

    /**
     * Verifies that interactive elements have proper semantic roles
     */
    protected fun SemanticsNodeInteractionsProvider.verifySemanticRoles() {
        // Check buttons have proper roles
        onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            .forEach { node ->
                val role = node.config[SemanticsProperties.Role]
                val contentDescription = node.config[SemanticsProperties.ContentDescription]
                val text = node.config[SemanticsProperties.Text]
                
                // Interactive elements should have some form of identification
                assert(role != null || contentDescription != null || text != null) {
                    "Interactive element should have a role, content description, or text"
                }
            }
    }

    /**
     * Verifies that form fields have proper labels
     */
    protected fun SemanticsNodeInteractionsProvider.verifyFormFieldLabels() {
        onAllNodes(hasSetTextAction())
            .fetchSemanticsNodes()
            .forEach { node ->
                val hasLabel = node.config.contains(SemanticsProperties.ContentDescription) ||
                              node.config.contains(SemanticsProperties.Text)
                
                assert(hasLabel) {
                    "Form field should have a label for screen readers"
                }
            }
    }

    /**
     * Verifies that the screen has a proper heading structure
     */
    protected fun SemanticsNodeInteractionsProvider.verifyHeadingStructure() {
        // Check that there's at least one heading or title
        val hasHeading = try {
            onNode(hasText("", substring = true) and hasContentDescription("", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }
        
        // This is a basic check - in a real app you'd want more sophisticated heading hierarchy validation
        assert(hasHeading) {
            "Screen should have at least one heading or title for navigation context"
        }
    }

    /**
     * Calculates contrast ratio between two colors
     */
    private fun calculateContrastRatio(foreground: Color, background: Color): Double {
        val foregroundLuminance = calculateLuminance(foreground)
        val backgroundLuminance = calculateLuminance(background)
        
        val lighter = max(foregroundLuminance, backgroundLuminance)
        val darker = min(foregroundLuminance, backgroundLuminance)
        
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * Calculates relative luminance of a color
     */
    private fun calculateLuminance(color: Color): Double {
        val r = if (color.red <= 0.03928) color.red / 12.92 else ((color.red + 0.055) / 1.055).pow(2.4)
        val g = if (color.green <= 0.03928) color.green / 12.92 else ((color.green + 0.055) / 1.055).pow(2.4)
        val b = if (color.blue <= 0.03928) color.blue / 12.92 else ((color.blue + 0.055) / 1.055).pow(2.4)
        
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /**
     * Verifies that text has sufficient contrast
     * Note: This is a simplified implementation. In practice, you'd need to extract
     * actual colors from the rendered UI, which is complex in Compose testing.
     */
    protected fun SemanticsNodeInteractionsProvider.verifyTextContrast() {
        // This is a placeholder for contrast testing
        // In a real implementation, you would need to:
        // 1. Extract the actual rendered colors from the UI
        // 2. Calculate contrast ratios
        // 3. Verify they meet WCAG guidelines
        
        onAllNodes(hasText("", substring = true))
            .fetchSemanticsNodes()
            .forEach { node ->
                // For now, we just verify that text nodes exist and are visible
                assert(node.layoutInfo.isPlaced) {
                    "Text should be properly placed and visible"
                }
            }
    }

    /**
     * Verifies that the screen is navigable using keyboard/screen reader
     */
    protected fun SemanticsNodeInteractionsProvider.verifyKeyboardNavigation() {
        // Get all focusable elements
        val focusableNodes = onAllNodes(isFocusable())
            .fetchSemanticsNodes()
        
        // Verify that focusable elements exist
        assert(focusableNodes.isNotEmpty()) {
            "Screen should have focusable elements for keyboard navigation"
        }
        
        // Verify that focusable elements have proper identification
        focusableNodes.forEach { node ->
            val hasIdentification = node.config.contains(SemanticsProperties.ContentDescription) ||
                                  node.config.contains(SemanticsProperties.Text)
            
            assert(hasIdentification) {
                "Focusable element should have content description or text for screen readers"
            }
        }
    }

    /**
     * Runs all common accessibility checks
     */
    protected fun SemanticsNodeInteractionsProvider.runAllAccessibilityChecks() {
        verifyTouchTargetSizes()
        verifyContentDescriptions()
        verifySemanticRoles()
        verifyFormFieldLabels()
        verifyTextContrast()
        verifyKeyboardNavigation()
    }
}