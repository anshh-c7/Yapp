package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun BrutalSurface(
    modifier: Modifier = Modifier,
    shape: Shape = YappShapes.Card,
    color: Color = YappColors.CardWhite,
    shadowOffset: Dp = YappSpacing.ShadowOffset,
    borderWidth: Dp = YappSpacing.BorderWidth,
    borderColor: Color = YappColors.Ink,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val travel by animateDpAsState(
        targetValue = if (pressed) shadowOffset else 0.dp,
        animationSpec = MotionTokens.springSnappyDp(),
        label = "brutal-press"
    )
    Box(
        modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset),
        propagateMinConstraints = true
    ) {
        if (shadowOffset > 0.dp) {
            Box(
                Modifier
                    .matchParentSize()
                    .offset(shadowOffset, shadowOffset)
                    .background(YappColors.Ink, shape)
            )
        }
        Box(
            Modifier
                .offset(travel, travel)
                .clip(shape)
                .background(color, shape)
                .border(borderWidth, borderColor, shape),
            content = content
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalSurfaceDefaultPreview() {
    YappTheme {
        BrutalSurface(
            modifier = Modifier.padding(YappSpacing.Base),
            color = YappColors.Orange
        ) {
            Text(
                text = "Default surface",
                style = YappTextStyles.Title,
                modifier = Modifier.padding(YappSpacing.Base)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalSurfacePressedPreview() {
    YappTheme {
        BrutalSurface(
            modifier = Modifier.padding(YappSpacing.Base),
            color = YappColors.Orange,
            pressed = true
        ) {
            Text(
                text = "Pressed surface",
                style = YappTextStyles.Title,
                modifier = Modifier.padding(YappSpacing.Base)
            )
        }
    }
}
