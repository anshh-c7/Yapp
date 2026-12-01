package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * Triggers a neubrutalist error shake (three oscillations of horizontal translation + slight rotation)
 * over [MotionTokens.Standard] ms whenever [trigger] increments above 0.
 */
@Composable
fun Modifier.brutalShake(
    trigger: Int,
    reducedMotion: Boolean = false
): Modifier {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0 && !reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = MotionTokens.Standard,
                    easing = LinearEasing
                )
            )
            progress.snapTo(0f)
        }
    }

    return this.graphicsLayer {
        val p = progress.value
        if (p > 0f && p < 1f) {
            val decay = 1f - p
            val wave = sin(p * 3f * 2f * Math.PI).toFloat()
            translationX = wave * 12.dp.toPx() * decay
            rotationZ = wave * 2.5f * decay
        }
    }
}
