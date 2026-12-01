package com.yapp.app.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlinx.coroutines.delay

@Composable
fun DotGridChart(
    filledCount: Int,
    modifier: Modifier = Modifier,
    columns: Int = 10,
    rows: Int = 3,
    dotRadius: Dp = 6.dp,
    reducedMotion: Boolean = false
) {
    val totalDots = columns * rows
    val target = filledCount.coerceIn(0, totalDots)
    var animatedFilled by remember(target, reducedMotion) {
        mutableIntStateOf(if (reducedMotion) target else 0)
    }

    LaunchedEffect(target, reducedMotion) {
        if (reducedMotion) {
            animatedFilled = target
        } else {
            animatedFilled = 0
            for (i in 1..target) {
                delay(12L)
                animatedFilled = i
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height((rows * 20).dp)
    ) {
        val radiusPx = dotRadius.toPx()
        val cellW = size.width / columns
        val cellH = size.height / rows
        val strokePx = 1.8.dp.toPx()

        for (r in 0 until rows) {
            for (c in 0 until columns) {
                val index = r * columns + c
                val center = Offset(
                    x = c * cellW + cellW / 2f,
                    y = r * cellH + cellH / 2f
                )
                val isFilled = index < animatedFilled
                drawCircle(
                    color = if (isFilled) YappColors.CardWhite else YappColors.CardWhite.copy(alpha = 0.35f),
                    radius = radiusPx,
                    center = center
                )
                if (isFilled) {
                    drawCircle(
                        color = YappColors.Ink,
                        radius = radiusPx,
                        center = center,
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DotGridChartPreview() {
    YappTheme {
        Box(
            modifier = Modifier
                .background(YappColors.Yellow)
                .padding(YappSpacing.Base)
        ) {
            DotGridChart(filledCount = 18, reducedMotion = true)
        }
    }
}
