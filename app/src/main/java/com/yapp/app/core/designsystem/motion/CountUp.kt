package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlin.math.roundToInt

/**
 * Counts up from 0 to [target] with ease-out over [MotionTokens.Hero] ms.
 * Returns [target] immediately when [reducedMotion] is true.
 */
@Composable
fun rememberCountUpValue(
    target: Int,
    reducedMotion: Boolean = LocalReducedMotion.current
): Int {
    val anim = remember { Animatable(if (reducedMotion) target.toFloat() else 0f) }

    LaunchedEffect(target, reducedMotion) {
        if (reducedMotion) {
            anim.snapTo(target.toFloat())
        } else {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = target.toFloat(),
                animationSpec = tween(
                    durationMillis = MotionTokens.Hero,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    return anim.value.roundToInt()
}
