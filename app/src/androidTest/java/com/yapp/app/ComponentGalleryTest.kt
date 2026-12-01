package com.yapp.app

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.theme.YappTheme
import org.junit.Rule
import org.junit.Test

class ComponentGalleryTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun interactiveComponentsMeetMinimumTouchTarget() {
        composeRule.setContent {
            YappTheme {
                Column {
                    BrutalButton(text = "Save message", onClick = {})
                    BrutalChip(label = "English", selected = true, onClick = {})
                    BrutalToggle(checked = true, onCheckedChange = {}, label = "Busy forwarding")
                }
            }
        }

        composeRule.onNodeWithText("Save message").assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("English").assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("Busy forwarding").assertHeightIsAtLeast(48.dp)
    }
}
