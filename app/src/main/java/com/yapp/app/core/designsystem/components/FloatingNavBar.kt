package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTheme

enum class YappNavTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Rounded.Home),
    Activity("Activity", Icons.Rounded.History),
    Settings("Settings", Icons.Rounded.Settings)
}

@Composable
fun FloatingNavBar(
    selectedTab: YappNavTab,
    onTabSelected: (YappNavTab) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val tabs = YappNavTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    BrutalSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = YappSpacing.ScreenHorizontal),
        shape = YappShapes.Pill,
        color = YappColors.CardWhite
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YappSpacing.Sm, vertical = 6.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val indicatorSize = 48.dp
            val targetX = tabWidth * selectedIndex + (tabWidth - indicatorSize) / 2
            val indicatorOffset by animateDpAsState(
                targetValue = targetX,
                animationSpec = if (reducedMotion) {
                    tween(MotionTokens.Micro)
                } else {
                    MotionTokens.springSnappyDp()
                },
                label = "nav-indicator"
            )

            // Sliding yellow circle behind selected tab
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .size(indicatorSize)
                    .background(YappColors.Yellow, CircleShape)
                    .border(2.dp, YappColors.Ink, CircleShape)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                            .height(indicatorSize)
                            .semantics {
                                contentDescription = tab.label
                                selected = isSelected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onTabSelected(tab) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = YappColors.Ink,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun FloatingNavBarPreview() {
    YappTheme {
        Box(modifier = Modifier.padding(vertical = YappSpacing.Base)) {
            FloatingNavBar(selectedTab = YappNavTab.Home, onTabSelected = {})
        }
    }
}
