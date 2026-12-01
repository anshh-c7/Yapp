package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTheme

private val BarSeeds = listOf(0.45f, 0.85f, 0.6f, 1.0f, 0.55f, 0.9f, 0.4f, 0.75f, 0.5f)

@Composable
fun WaveformBars(
    playing: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = YappColors.Ink,
    maxHeight: Dp = 28.dp,
    reducedMotion: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "waveform")

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarSeeds.forEachIndexed { index, seed ->
            val animatedFraction by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = seed,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 260 + (index % 3) * 90,
                        delayMillis = index * 45
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar-$index"
            )
            val fraction = when {
                !playing -> 0.18f
                reducedMotion -> seed * 0.7f
                else -> animatedFraction
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(maxHeight * fraction)
                    .background(barColor, CircleShape)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun WaveformBarsPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            WaveformBars(playing = true)
            WaveformBars(playing = false)
        }
    }
}
