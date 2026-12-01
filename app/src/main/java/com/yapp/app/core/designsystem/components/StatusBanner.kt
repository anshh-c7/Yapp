package com.yapp.app.core.designsystem.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun StatusBanner(
    isForwardingOn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    marqueeText: String = "Forwarding is on, missed calls get yapped",
    offText: String = "Forwarding is off",
    reducedMotion: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val fillColor = if (isForwardingOn) YappColors.Lime else YappColors.Cream
    val icon = if (isForwardingOn) Icons.Rounded.CheckCircle else Icons.Rounded.PauseCircle
    val labelText = if (isForwardingOn) "Forwarding is on" else offText

    BrutalSurface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        shape = YappShapes.Pill,
        color = fillColor,
        pressed = isPressed
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = labelText,
                tint = YappColors.Ink,
                modifier = Modifier.size(20.dp)
            )
            if (isForwardingOn && !reducedMotion) {
                Text(
                    text = "$marqueeText   •   $marqueeText   •   ",
                    style = YappTextStyles.Label,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(iterations = Int.MAX_VALUE)
                )
            } else {
                Text(
                    text = labelText,
                    style = YappTextStyles.Label,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun StatusBannerPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            StatusBanner(isForwardingOn = true, onClick = {})
            StatusBanner(isForwardingOn = false, onClick = {})
        }
    }
}
