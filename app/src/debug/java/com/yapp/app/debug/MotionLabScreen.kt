package com.yapp.app.debug

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalBottomSheet
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.components.DotGridChart
import com.yapp.app.core.designsystem.components.StatusBanner
import com.yapp.app.core.designsystem.components.WaveformBars
import com.yapp.app.core.designsystem.doodles.AsteriskDoodle
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.motion.ConfettiBurst
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.brutalShake
import com.yapp.app.core.designsystem.motion.rememberCountUpValue
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MotionLabScreen(
    onTriggerWipe: () -> Unit = {},
    onTriggerSlapPush: () -> Unit = {},
    onToggleReducedMotion: (Boolean) -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var staggerKey by remember { mutableIntStateOf(0) }
    var countUpTarget by remember { mutableIntStateOf(18) }
    var sheetVisible by remember { mutableStateOf(false) }
    var cardExpanded by remember { mutableStateOf(false) }
    var toggleChecked by remember { mutableStateOf(true) }
    var waveformPlaying by remember { mutableStateOf(true) }

    val countUpValue = rememberCountUpValue(target = countUpTarget, reducedMotion = reducedMotion)

    val infiniteTransition = rememberInfiniteTransition(label = "motion-lab-idle")
    val bobY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val spinDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing)
        ),
        label = "spin"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.debug_motion_lab_title),
                    style = YappTextStyles.Display
                )
                if (onBack != null) {
                    BrutalChip(label = "Back", selected = false, onClick = onBack)
                }
            }

            BrutalCard(modifier = Modifier.fillMaxWidth(), color = YappColors.CardWhite) {
                Box(modifier = Modifier.padding(YappSpacing.Base)) {
                    BrutalToggle(
                        checked = reducedMotion,
                        onCheckedChange = onToggleReducedMotion,
                        label = "Reduce motion",
                        reducedMotion = reducedMotion
                    )
                }
            }

            // Signature transitions
            LabSection("Signature transitions") {
                BrutalButton(
                    text = "Brutal wipe",
                    onClick = onTriggerWipe,
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = "Slap-in push",
                    onClick = onTriggerSlapPush,
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = "Bottom sheet slam",
                    onClick = { sheetVisible = true },
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )

                // Success burst card
                Box(modifier = Modifier.fillMaxWidth()) {
                    BrutalCard(
                        modifier = Modifier.fillMaxWidth(),
                        color = YappColors.Lime
                    ) {
                        Column(
                            modifier = Modifier.padding(YappSpacing.Base),
                            verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                        ) {
                            Text("Success burst", style = YappTextStyles.Title)
                            BrutalButton(
                                text = "Fire confetti",
                                onClick = { confettiTrigger++ },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    ConfettiBurst(
                        trigger = confettiTrigger,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.matchParentSize()
                    )
                }

                // Shared-element card expansion preview
                SharedTransitionLayout {
                    AnimatedContent(
                        targetState = cardExpanded,
                        label = "lab-shared-card"
                    ) { expanded ->
                        if (!expanded) {
                            BrutalCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState("lab-card"),
                                        animatedVisibilityScope = this
                                    )
                                    .clickable { cardExpanded = true },
                                color = YappColors.Lavender
                            ) {
                                Text(
                                    text = "Tap to expand shared-element card",
                                    style = YappTextStyles.Title,
                                    modifier = Modifier.padding(YappSpacing.Base)
                                )
                            }
                        } else {
                            BrutalCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState("lab-card"),
                                        animatedVisibilityScope = this
                                    )
                                    .clickable { cardExpanded = false },
                                color = YappColors.Lavender,
                                shadowOffset = YappSpacing.HeroShadowOffset
                            ) {
                                Column(
                                    modifier = Modifier.padding(YappSpacing.Lg),
                                    verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                                ) {
                                    Text("Expanded Scenario Header", style = YappTextStyles.Headline)
                                    Text(
                                        "Border, colour, and shadow stay intact during expansion. Tap to collapse.",
                                        style = YappTextStyles.Body
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Micro-interactions
            LabSection("Micro-interactions") {
                BrutalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .brutalShake(trigger = shakeTrigger, reducedMotion = reducedMotion),
                    color = YappColors.CardWhite
                ) {
                    Column(
                        modifier = Modifier.padding(YappSpacing.Base),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        Text("Error shake", style = YappTextStyles.Title)
                        BrutalButton(
                            text = "Trigger shake",
                            onClick = { shakeTrigger++ },
                            variant = BrutalButtonVariant.Danger,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = YappColors.Yellow,
                    dashed = true
                ) {
                    Column(
                        modifier = Modifier.padding(YappSpacing.Base),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        Text("Count-up + Dot grid", style = YappTextStyles.Title)
                        Text(countUpValue.toString(), style = YappTextStyles.Number)
                        DotGridChart(filledCount = countUpValue, reducedMotion = reducedMotion)
                        BrutalButton(
                            text = "Replay count-up",
                            onClick = { countUpTarget = if (countUpTarget == 18) 24 else 18 },
                            variant = BrutalButtonVariant.Secondary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                StatusBanner(
                    isForwardingOn = true,
                    onClick = {},
                    reducedMotion = reducedMotion
                )

                BrutalCard(modifier = Modifier.fillMaxWidth(), color = YappColors.CardWhite) {
                    Column(
                        modifier = Modifier.padding(YappSpacing.Base),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        BrutalToggle(
                            checked = toggleChecked,
                            onCheckedChange = { toggleChecked = it },
                            label = "Squash & stretch toggle",
                            reducedMotion = reducedMotion
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Base)
                        ) {
                            WaveformBars(playing = waveformPlaying, reducedMotion = reducedMotion)
                            BrutalChip(
                                label = if (waveformPlaying) "Pause" else "Play",
                                selected = waveformPlaying,
                                onClick = { waveformPlaying = !waveformPlaying },
                                reducedMotion = reducedMotion
                            )
                        }
                    }
                }

                // Staggered entrance demo
                androidx.compose.runtime.key(staggerKey) {
                    Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
                        repeat(3) { idx ->
                            BrutalCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .staggeredEntrance(index = idx, reducedMotion = reducedMotion),
                                color = YappColors.SoftYellow
                            ) {
                                Text(
                                    text = "Staggered item ${idx + 1}",
                                    style = YappTextStyles.Label,
                                    modifier = Modifier.padding(YappSpacing.Md)
                                )
                            }
                        }
                    }
                }
                BrutalButton(
                    text = "Replay stagger",
                    onClick = { staggerKey++ },
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )

                // Idle bob + pull-to-refresh spinner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhoneMascotDoodle(
                        modifier = Modifier.offset(y = if (reducedMotion) 0.dp else bobY.dp)
                    )
                    AsteriskDoodle(
                        modifier = Modifier.graphicsLayer {
                            rotationZ = if (reducedMotion) 0f else spinDeg
                        }
                    )
                }
            }

            Spacer(Modifier.height(YappSpacing.Xl))
        }

        BrutalBottomSheet(
            visible = sheetVisible,
            onDismiss = { sheetVisible = false },
            reducedMotion = reducedMotion
        ) {
            Text("Bottom sheet slam", style = YappTextStyles.Headline)
            Spacer(Modifier.height(YappSpacing.Sm))
            Text(
                "Rises with SpringBouncy and a 40% ink scrim (instant fade when reduced motion is on).",
                style = YappTextStyles.Body
            )
            Spacer(Modifier.height(YappSpacing.Base))
            BrutalButton(
                text = "Close",
                onClick = { sheetVisible = false },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LabSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
        Text(text = title, style = YappTextStyles.Headline)
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun MotionLabPreview() {
    YappTheme {
        MotionLabScreen()
    }
}
