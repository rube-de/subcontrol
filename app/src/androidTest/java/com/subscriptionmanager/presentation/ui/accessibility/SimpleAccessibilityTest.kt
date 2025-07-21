package com.subscriptionmanager.presentation.ui.accessibility

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme

/**
 * Simple accessibility tests demonstrating key accessibility principles.
 * These tests verify basic accessibility requirements for UI components.
 */
@RunWith(AndroidJUnit4::class)
class SimpleAccessibilityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun button_hasProperContentDescription() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                TestButton()
            }
        }

        // Verify button has content description for screen readers
        composeTestRule.onNodeWithContentDescription("Add new subscription")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun button_hasSufficientTouchTargetSize() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                TestButton()
            }
        }

        // Verify button meets minimum touch target size (48dp)
        val buttonNode = composeTestRule.onNodeWithContentDescription("Add new subscription")
        buttonNode.assertExists()
        
        // Get the bounds and verify minimum size
        val bounds = buttonNode.fetchSemanticsNode().boundsInRoot
        assert(bounds.width >= 48f) { "Button width should be at least 48dp" }
        assert(bounds.height >= 48f) { "Button height should be at least 48dp" }
    }

    @Test
    fun textField_hasProperLabel() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                TestTextField()
            }
        }

        // Verify text field has proper labeling for screen readers
        composeTestRule.onNode(hasSetTextAction())
            .assertExists()
            .assertIsDisplayed()

        // Verify the label is accessible
        composeTestRule.onNodeWithText("Subscription Name")
            .assertExists()
    }

    @Test
    fun screen_supportsKeyboardNavigation() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                TestScreen()
            }
        }

        // Verify focusable elements exist
        val focusableNodes = composeTestRule.onAllNodes(isFocusable())
        focusableNodes.assertCountEquals(2) // Button and text field

        // Verify each focusable element has proper identification
        focusableNodes.fetchSemanticsNodes().forEach { node ->
            val hasIdentification = node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) ||
                                  node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text)
            
            assert(hasIdentification) {
                "Focusable element should have content description or text for screen readers"
            }
        }
    }

    @Test
    fun interactiveElements_haveProperSemantics() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                TestScreen()
            }
        }

        // Verify all clickable elements have proper semantics
        composeTestRule.onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            .forEach { node ->
                val hasSemantics = node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) ||
                                 node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text)
                
                assert(hasSemantics) {
                    "Interactive element should have semantic information for accessibility"
                }
            }
    }

    @Composable
    private fun TestButton() {
        Button(
            onClick = { },
            modifier = Modifier
                .size(56.dp)
                .semantics { contentDescription = "Add new subscription" }
        ) {
            Text("Add")
        }
    }

    @Composable
    private fun TestTextField() {
        OutlinedTextField(
            value = "",
            onValueChange = { },
            label = { Text("Subscription Name") },
            modifier = Modifier.fillMaxWidth()
        )
    }

    @Composable
    private fun TestScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TestTextField()
            TestButton()
        }
    }
}