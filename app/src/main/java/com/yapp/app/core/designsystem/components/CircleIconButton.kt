package com.yapp.app.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun CircleIconButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    fillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrutalSurface(
            shape = YappShapes.Circle,
            color = if (enabled) fillColor else YappColors.DisabledFill,
            shadowOffset = if (enabled) YappSpacing.ShadowOffset else 0.dp,
            borderColor = if (enabled) YappColors.Ink else YappColors.Muted,
            pressed = isPressed && enabled
        ) {
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) YappColors.Ink else YappColors.Muted,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(Modifier.height(YappSpacing.Sm))
        Text(
            text = label,
            style = YappTextStyles.Label.copy(
                color = if (enabled) YappColors.Ink else YappColors.Muted
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun CircleIconButtonPreview() {
    YappTheme {
        Row(
            modifier = Modifier.padding(YappSpacing.Base),
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            CircleIconButton(
                icon = Icons.Rounded.PhoneInTalk,
                label = "Busy",
                contentDescription = "Busy scenario",
                fillColor = YappColors.Lavender,
                onClick = {}
            )
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.CallMissed,
                label = "No answer",
                contentDescription = "No answer scenario",
                fillColor = YappColors.SoftYellow,
                onClick = {}
            )
            CircleIconButton(
                icon = Icons.Rounded.PhoneDisabled,
                label = "Unreachable",
                contentDescription = "Unreachable scenario",
                fillColor = YappColors.Lime,
                onClick = {}
            )
            CircleIconButton(
                icon = Icons.Rounded.PlayArrow,
                label = "Test",
                contentDescription = "Test call",
                fillColor = YappColors.Pink,
                onClick = {}
            )
        }
    }
}
