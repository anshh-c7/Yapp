package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val shape: Int, // 0 = square, 1 = circle
    val spinSpeed: Float
)

private val ConfettiPalette = listOf(
    YappColors.Orange,
    YappColors.Yellow,
    YappColors.Lavender,
    YappColors.Lime,
    YappColors.Pink,
    YappColors.Blue
)

private const val MAX_PARTICLES = 40

/**
 * Fires a neubrutalist confetti burst (capped at 40 particles) from the center of its bounds
 * whenever [trigger] increments above 0. Disabled when [reducedMotion] is true.
 */
@Composable
fun ConfettiBurst(
    trigger: Int,
    modifier: Modifier = Modifier,
    particleCount: Int = MAX_PARTICLES,
    reducedMotion: Boolean = LocalReducedMotion.current
) {
    val cappedCount = particleCount.coerceIn(1, MAX_PARTICLES)
    val progress = remember { Animatable(0f) }
    val particles = remember(trigger, cappedCount) {
        val rng = Random(trigger)
        List(cappedCount) {
            ConfettiParticle(
                angleRad = rng.nextFloat() * (2f * Math.PI.toFloat()),
                speed = 0.35f + rng.nextFloat() * 0.65f,
                sizeDp = 7f + rng.nextFloat() * 6f,
                color = ConfettiPalette[it % ConfettiPalette.size],
                shape = it % 2,
                spinSpeed = (rng.nextFloat() - 0.5f) * 360f
            )
        }
    }

    LaunchedEffect(trigger, reducedMotion) {
        if (trigger > 0 && !reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = MotionTokens.Hero, easing = LinearEasing)
            )
            progress.snapTo(0f)
        }
    }

    val p = progress.value
    if (p <= 0f || p >= 1f || reducedMotion) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxRadius = size.minDimension * 0.48f
        val gravity = 90.dp.toPx() * p * p
        val alpha = (1f - p).coerceIn(0f, 1f)
        val strokePx = 1.8.dp.toPx()

        particles.forEach { pt ->
            val dist = maxRadius * pt.speed * (1f - (1f - p) * (1f - p))
            val x = cx + cos(pt.angleRad) * dist
            val y = cy + sin(pt.angleRad) * dist + gravity
            val s = pt.sizeDp.dp.toPx()

            if (pt.shape == 0) {
                rotate(degrees = pt.spinSpeed * p, pivot = Offset(x, y)) {
                    drawRect(
                        color = pt.color.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f, y - s / 2f),
                        size = Size(s, s)
                    )
                    drawRect(
                        color = YappColors.Ink.copy(alpha = alpha),
                        topLeft = Offset(x - s / 2f, y - s / 2f),
                        size = Size(s, s),
                        style = Stroke(width = strokePx)
                    )
                }
            } else {
                drawCircle(
                    color = pt.color.copy(alpha = alpha),
                    radius = s / 2f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = YappColors.Ink.copy(alpha = alpha),
                    radius = s / 2f,
                    center = Offset(x, y),
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}
