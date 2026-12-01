package com.yapp.app.feature.testcall

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.doodles.SpeechBubbleDoodle
import com.yapp.app.core.designsystem.motion.ConfettiBurst
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.domain.model.TestCallStatus
import kotlin.math.sin

@Composable
fun TestCallScreen(
    onOpenStatus: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TestCallViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TestCallContent(
        uiState = uiState,
        onRetry = viewModel::startTestCall,
        onToggleSimulateFailure = viewModel::toggleSimulateFailure,
        onOpenStatus = onOpenStatus,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun TestCallContent(
    uiState: TestCallUiState,
    onRetry: () -> Unit,
    onToggleSimulateFailure: () -> Unit,
    onOpenStatus: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val isWaiting = uiState.status is TestCallStatus.Waiting

    val ringTransition = rememberInfiniteTransition(label = "ring-mascot")
    val ringPhase by ringTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring-phase"
    )
    val shakeAngle = if (isWaiting && !reducedMotion) {
        sin(ringPhase * 6f * Math.PI).toFloat() * 7f
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(
                        minWidth = YappSpacing.MinTouchTarget,
                        minHeight = YappSpacing.MinTouchTarget
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.scenario_back),
                        tint = YappColors.Ink
                    )
                }
                BrutalChip(
                    label = stringResource(R.string.testcall_simulate_fail),
                    selected = uiState.simulateFailure,
                    onClick = onToggleSimulateFailure,
                    reducedMotion = reducedMotion
                )
            }

            Text(
                text = stringResource(R.string.testcall_title),
                style = YappTextStyles.Display,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.testcall_instruction),
                style = YappTextStyles.Body.copy(color = YappColors.Muted),
                textAlign = TextAlign.Center
            )

            // Center visual stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isWaiting && !reducedMotion) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxR = size.minDimension * 0.46f
                        for (i in 0..1) {
                            val p = (ringPhase + i * 0.5f) % 1f
                            val radius = 36.dp.toPx() + p * maxR
                            val alpha = (1f - p).coerceIn(0f, 1f)
                            drawCircle(
                                color = YappColors.Orange.copy(alpha = alpha * 0.65f),
                                radius = radius,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    if (uiState.status is TestCallStatus.Received || uiState.status is TestCallStatus.Played) {
                        SpeechBubbleDoodle(color = YappColors.Lime)
                    }
                    PhoneMascotDoodle(
                        modifier = Modifier
                            .size(104.dp)
                            .graphicsLayer { rotationZ = shakeAngle },
                        bodyColor = when (uiState.status) {
                            is TestCallStatus.Played -> YappColors.Lime
                            is TestCallStatus.Failed -> YappColors.Pink
                            else -> YappColors.Orange
                        }
                    )
                }

                ConfettiBurst(
                    trigger = uiState.confettiTrigger,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Status card
            AnimatedContent(
                targetState = uiState.status,
                label = "testcall-status"
            ) { status ->
                val cardColor = when (status) {
                    is TestCallStatus.Waiting -> YappColors.SoftYellow
                    is TestCallStatus.Received -> YappColors.Lavender
                    is TestCallStatus.Played -> YappColors.Lime
                    is TestCallStatus.Failed -> YappColors.Pink
                }
                BrutalCard(modifier = Modifier.fillMaxWidth(), color = cardColor) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(YappSpacing.Lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
                    ) {
                        Text(
                            text = when (status) {
                                is TestCallStatus.Waiting -> stringResource(R.string.testcall_waiting)
                                is TestCallStatus.Received -> stringResource(R.string.testcall_received)
                                is TestCallStatus.Played -> stringResource(R.string.testcall_played)
                                is TestCallStatus.Failed -> stringResource(R.string.testcall_failed)
                            },
                            style = YappTextStyles.Headline,
                            textAlign = TextAlign.Center
                        )
                        if (status is TestCallStatus.Played) {
                            Text(
                                text = stringResource(R.string.testcall_played_sub),
                                style = YappTextStyles.Body,
                                textAlign = TextAlign.Center
                            )
                        } else if (status is TestCallStatus.Failed) {
                            Text(
                                text = status.reason,
                                style = YappTextStyles.Body,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
                if (uiState.status is TestCallStatus.Failed) {
                    BrutalButton(
                        text = stringResource(R.string.testcall_try_again),
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                BrutalButton(
                    text = stringResource(R.string.testcall_view_status),
                    onClick = onOpenStatus,
                    variant = if (uiState.status is TestCallStatus.Failed) {
                        BrutalButtonVariant.Secondary
                    } else {
                        BrutalButtonVariant.Primary
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TestCallPreview() {
    YappTheme {
        TestCallContent(
            uiState = TestCallUiState(status = TestCallStatus.Played),
            onRetry = {},
            onToggleSimulateFailure = {},
            onOpenStatus = {},
            onBack = {}
        )
    }
}
