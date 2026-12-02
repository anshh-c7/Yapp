package com.yapp.app.feature.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.YappMascot
import com.yapp.app.core.designsystem.doodles.SpeechBubbleDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.navigation.YappRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onNavigate: (YappRoute) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reducedMotion = LocalReducedMotion.current

    SplashContent(
        reducedMotion = reducedMotion,
        nextRoute = uiState.nextRoute,
        onNavigate = onNavigate,
        modifier = modifier
    )
}

@Composable
fun SplashContent(
    reducedMotion: Boolean,
    nextRoute: YappRoute?,
    onNavigate: (YappRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val letters = listOf("Y", "a", "p", "p")
    val letterOffsets = remember { letters.map { Animatable(if (reducedMotion) 0f else -80f) } }
    val letterAlphas = remember { letters.map { Animatable(if (reducedMotion) 1f else 0f) } }
    val bubbleScale = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            letters.indices.forEach { index ->
                launch {
                    delay(index * 50L)
                    launch { letterAlphas[index].animateTo(1f, tween(MotionTokens.Standard)) }
                    launch { letterOffsets[index].animateTo(0f, MotionTokens.springBouncy()) }
                }
            }
            delay(letters.size * 50L + 160L)
            bubbleScale.animateTo(1f, MotionTokens.springBouncy())
        }
    }

    LaunchedEffect(nextRoute) {
        if (nextRoute != null) {
            delay(if (reducedMotion) 350L else 1100L)
            onNavigate(nextRoute)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            YappMascot(size = 88.dp)
            Spacer(Modifier.height(YappSpacing.Md))
            Box(contentAlignment = Alignment.TopEnd) {
                Row(
                    modifier = Modifier.padding(top = 24.dp, end = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    letters.forEachIndexed { index, ch ->
                        Text(
                            text = ch,
                            style = YappTextStyles.Display.copy(fontSize = 56.sp, lineHeight = 60.sp),
                            modifier = Modifier.graphicsLayer {
                                alpha = letterAlphas[index].value
                                translationY = letterOffsets[index].value.dp.toPx()
                            }
                        )
                    }
                }
                SpeechBubbleDoodle(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = bubbleScale.value
                            scaleY = bubbleScale.value
                        }
                )
            }
            Spacer(Modifier.height(YappSpacing.Md))
            Text(
                text = stringResource(R.string.splash_tagline),
                style = YappTextStyles.Body.copy(color = YappColors.Muted)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() {
    YappTheme {
        SplashContent(
            reducedMotion = true,
            nextRoute = null,
            onNavigate = {}
        )
    }
}
