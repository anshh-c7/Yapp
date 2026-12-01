package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun BrutalChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    reducedMotion: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(selected) {
        if (selected && !reducedMotion) {
            scale.snapTo(1f)
            scale.animateTo(1.08f, tween(MotionTokens.Micro / 2))
            scale.animateTo(1f, MotionTokens.springSnappy())
        }
    }

    val fillColor = when {
        !enabled -> YappColors.DisabledFill
        selected -> YappColors.Yellow
        else -> YappColors.Cream
    }
    val shadow = if (selected && enabled) YappSpacing.ShadowOffset else 0.dp

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        BrutalSurface(
            shape = YappShapes.Pill,
            color = fillColor,
            shadowOffset = shadow,
            borderColor = if (enabled) YappColors.Ink else YappColors.Muted,
            pressed = isPressed && selected && enabled
        ) {
            Box(
                modifier = Modifier.padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Sm),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = YappTextStyles.Label.copy(
                        color = if (enabled) YappColors.Ink else YappColors.Muted
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalChipPreview() {
    YappTheme {
        Row(
            modifier = Modifier.padding(YappSpacing.Base),
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            BrutalChip(label = "English", selected = true, onClick = {})
            BrutalChip(label = "Hindi", selected = false, onClick = {})
            BrutalChip(label = "Hinglish", selected = false, enabled = false, onClick = {})
        }
    }
}
