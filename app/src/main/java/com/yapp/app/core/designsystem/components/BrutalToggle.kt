package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BrutalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    reducedMotion: Boolean = false
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) tween(MotionTokens.Micro) else MotionTokens.springSnappy(),
        label = "toggle-progress"
    )
    // Squash-and-stretch: stretches to 1.3x width mid-travel (progress ~ 0.5)
    val stretchX = if (reducedMotion) 1f else 1f + 0.3f * sin(progress * Math.PI).toFloat()
    val stateText = if (checked) "On" else "Off"

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
            .semantics(mergeDescendants = true) {
                stateDescription = stateText
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(CircleShape)
                .border(YappSpacing.BorderWidth, if (enabled) YappColors.Ink else YappColors.Muted, CircleShape),
            contentAlignment = Alignment.CenterStart
        ) {
            // Track colour wipe from knob
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = if (enabled) YappColors.Cream else YappColors.DisabledFill,
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
                if (progress > 0.01f) {
                    val wipeWidth = size.width * progress
                    drawRoundRect(
                        color = if (enabled) YappColors.Lime else YappColors.DisabledFill,
                        size = Size(wipeWidth.coerceAtLeast(size.height * progress), size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }

            // Knob with squash & stretch
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .offset {
                        val maxTravelPx = 24.dp.toPx()
                        IntOffset((progress * maxTravelPx).roundToInt(), 0)
                    }
                    .graphicsLayer {
                        scaleX = stretchX
                    }
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(YappColors.CardWhite, CircleShape)
                    .border(2.dp, if (enabled) YappColors.Ink else YappColors.Muted, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Remove,
                    contentDescription = null,
                    tint = if (enabled) YappColors.Ink else YappColors.Muted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column {
            Text(
                text = label,
                style = YappTextStyles.Body.copy(
                    color = if (enabled) YappColors.Ink else YappColors.Muted
                )
            )
            Text(
                text = stateText,
                style = YappTextStyles.Label.copy(
                    color = if (enabled) YappColors.Muted else YappColors.Muted
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalTogglePreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            BrutalToggle(checked = true, onCheckedChange = {}, label = "Busy forwarding")
            BrutalToggle(checked = false, onCheckedChange = {}, label = "No answer forwarding")
            BrutalToggle(checked = false, onCheckedChange = {}, label = "Disabled", enabled = false)
        }
    }
}
