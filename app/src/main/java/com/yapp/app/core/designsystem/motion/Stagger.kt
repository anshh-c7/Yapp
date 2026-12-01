package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Staggered entrance animation: slides in from [offsetYDp] with [MotionTokens.springBouncy]
 * and fades in after `index * MotionTokens.StaggerStep` ms.
 * When [reducedMotion] is true, performs only a short fade.
 */
@Composable
fun Modifier.staggeredEntrance(
    index: Int,
    visible: Boolean = true,
    offsetYDp: Float = 24f,
    reducedMotion: Boolean = LocalReducedMotion.current
): Modifier {
    val alphaAnim = remember { Animatable(if (visible) 0f else 1f) }
    val offsetAnim = remember { Animatable(if (visible && !reducedMotion) offsetYDp else 0f) }

    LaunchedEffect(visible, reducedMotion) {
        if (!visible) return@LaunchedEffect
        if (reducedMotion) {
            offsetAnim.snapTo(0f)
            alphaAnim.animateTo(1f, tween(MotionTokens.Micro))
        } else {
            delay(index * MotionTokens.StaggerStep.toLong())
            launch { alphaAnim.animateTo(1f, tween(MotionTokens.Standard)) }
            launch { offsetAnim.animateTo(0f, MotionTokens.springBouncy()) }
        }
    }

    return this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = offsetAnim.value.dp.toPx()
    }
}
