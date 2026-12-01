package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlin.math.roundToInt

enum class BrutalButtonVariant {
    Primary,
    Secondary,
    Danger
}

@Composable
fun BrutalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: BrutalButtonVariant = BrutalButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    forcePressed: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectivePressed = (isPressed || forcePressed) && enabled && !loading

    val containerColor = when {
        !enabled -> YappColors.DisabledFill
        variant == BrutalButtonVariant.Primary -> YappColors.Orange
        variant == BrutalButtonVariant.Secondary -> YappColors.Cream
        else -> YappColors.Danger
    }

    val contentColor = when {
        !enabled -> YappColors.Muted
        variant == BrutalButtonVariant.Danger -> YappColors.CardWhite
        else -> YappColors.Ink
    }

    val shadow = if (enabled) YappSpacing.ShadowOffset else 0.dp

    BrutalSurface(
        modifier = modifier
            .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onClick
            ),
        shape = YappShapes.Pill,
        color = containerColor,
        shadowOffset = shadow,
        borderColor = if (enabled) YappColors.Ink else YappColors.Muted,
        pressed = effectivePressed
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                .padding(horizontal = YappSpacing.Xl, vertical = YappSpacing.Md),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                ThreeDotLoader(dotColor = contentColor)
            } else {
                Text(
                    text = text,
                    style = YappTextStyles.Title.copy(color = contentColor),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ThreeDotLoader(
    dotColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "three-dot-loader")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val offsetY by transition.animateFloat(
                initialValue = 0f,
                targetValue = -6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360, delayMillis = index * 100),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot-$index"
            )
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, offsetY.dp.toPx().roundToInt()) }
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalButtonStatesPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            BrutalButton(
                text = "Save message",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = "Pressed state",
                onClick = {},
                forcePressed = true,
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = "Not now",
                onClick = {},
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = "Turn off all",
                onClick = {},
                variant = BrutalButtonVariant.Danger,
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = "Loading",
                onClick = {},
                loading = true,
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = "Disabled",
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
