package com.yapp.app.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    color: Color = YappColors.CardWhite,
    dashed: Boolean = false,
    shadowOffset: Dp = YappSpacing.ShadowOffset,
    content: @Composable BoxScope.() -> Unit
) {
    if (!dashed) {
        BrutalSurface(
            modifier = modifier,
            shape = YappShapes.Card,
            color = color,
            shadowOffset = shadowOffset,
            content = content
        )
    } else {
        Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
            if (shadowOffset > 0.dp) {
                Box(
                    Modifier
                        .matchParentSize()
                        .offset(shadowOffset, shadowOffset)
                        .background(YappColors.Ink, YappShapes.Card)
                )
            }
            Box(
                modifier = Modifier
                    .clip(YappShapes.Card)
                    .background(color, YappShapes.Card)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokePx = YappSpacing.DashedBorderWidth.toPx()
                    val dashPx = 8.dp.toPx()
                    val gapPx = 6.dp.toPx()
                    val radiusPx = 20.dp.toPx()
                    drawRoundRect(
                        color = YappColors.Ink,
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(
                            width = strokePx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                        )
                    )
                }
                content()
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalCardPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
        ) {
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                color = YappColors.Orange,
                shadowOffset = YappSpacing.HeroShadowOffset
            ) {
                Text(
                    text = "Write a message",
                    style = YappTextStyles.Title,
                    modifier = Modifier.padding(YappSpacing.Lg)
                )
            }
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                color = YappColors.Yellow,
                dashed = true
            ) {
                Text(
                    text = "Calls greeted this month",
                    style = YappTextStyles.Title,
                    modifier = Modifier.padding(YappSpacing.Lg)
                )
            }
            BrutalCard(
                modifier = Modifier.fillMaxWidth(),
                color = YappColors.CardWhite
            ) {
                Text(
                    text = "Standard white card",
                    style = YappTextStyles.Body,
                    modifier = Modifier.padding(YappSpacing.Base)
                )
            }
        }
    }
}
