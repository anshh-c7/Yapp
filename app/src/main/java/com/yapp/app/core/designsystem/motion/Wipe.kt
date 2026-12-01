package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.theme.YappColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Stable
class WipeController(
    private val scope: CoroutineScope,
    private val isReducedMotion: () -> Boolean
) {
    var isWiping by mutableStateOf(false)
        private set

    val blockProgress = listOf(
        Animatable(-1f),
        Animatable(-1f),
        Animatable(-1f)
    )

    fun navigateWithWipe(onSwapDestination: () -> Unit) {
        if (isWiping) return
        if (isReducedMotion()) {
            onSwapDestination()
            return
        }

        scope.launch {
            isWiping = true
            blockProgress.forEach { it.snapTo(-1f) }

            // Phase 1: three blocks slide in from left (-1 -> 0) staggered by 80 ms
            val inJobs = blockProgress.mapIndexed { index, anim ->
                launch {
                    delay(index * 80L)
                    anim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            }
            inJobs.forEach { it.join() }

            // Swap destination while blocks cover the screen
            onSwapDestination()
            delay(40L)

            // Phase 2: blocks exit to the right (0 -> 1)
            val outJobs = blockProgress.mapIndexed { index, anim ->
                launch {
                    delay(index * 60L)
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                    )
                }
            }
            outJobs.forEach { it.join() }
            isWiping = false
        }
    }
}

@Composable
fun rememberWipeController(
    reducedMotion: Boolean = LocalReducedMotion.current
): WipeController {
    val scope = rememberCoroutineScope()
    val reducedState = remember(reducedMotion) { { reducedMotion } }
    return remember(scope, reducedState) {
        WipeController(scope = scope, isReducedMotion = reducedState)
    }
}

private val WipeColors = listOf(
    YappColors.Orange,
    YappColors.Yellow,
    YappColors.Lavender
)

@Composable
fun BrutalWipeOverlay(
    controller: WipeController,
    modifier: Modifier = Modifier
) {
    if (!controller.isWiping) return

    Box(modifier = modifier.fillMaxSize()) {
        WipeColors.forEachIndexed { index, color ->
            val progress = controller.blockProgress[index].value
            WipeBlock(color = color, progress = progress)
        }
    }
}

@Composable
private fun WipeBlock(
    color: Color,
    progress: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .graphicsLayer {
                translationX = progress * size.width
            }
            .background(color)
            .border(width = 2.5.dp, color = YappColors.Ink)
    )
}
