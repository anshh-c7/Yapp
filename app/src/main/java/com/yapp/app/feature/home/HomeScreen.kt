package com.yapp.app.feature.home

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalSurface
import com.yapp.app.core.designsystem.components.CircleIconButton
import com.yapp.app.core.designsystem.components.DotGridChart
import com.yapp.app.core.designsystem.components.StatusBanner
import com.yapp.app.core.designsystem.components.YappMascot
import com.yapp.app.core.designsystem.doodles.AsteriskDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.rememberCountUpValue
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.data.fake.FakeData
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.navigation.LocalNavAnimatedVisibilityScope
import com.yapp.app.navigation.LocalSharedTransitionScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onOpenScenario: (ScenarioType) -> Unit,
    onOpenTestCall: () -> Unit,
    onOpenStatus: () -> Unit,
    onOpenLogoPicker: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenDebugFlags: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onOpenScenario = onOpenScenario,
        onOpenTestCall = onOpenTestCall,
        onOpenStatus = onOpenStatus,
        onOpenLogoPicker = onOpenLogoPicker,
        onOpenSettings = onOpenSettings,
        onOpenDebugFlags = onOpenDebugFlags,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onEntrancePlayed = viewModel::markEntrancePlayed,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onOpenScenario: (ScenarioType) -> Unit,
    onOpenTestCall: () -> Unit,
    onOpenStatus: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onEntrancePlayed: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLogoPicker: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenDebugFlags: () -> Unit = {}
) {
    val reducedMotion = LocalReducedMotion.current
    val pullState = rememberPullToRefreshState()

    val spinTransition = rememberInfiniteTransition(label = "refresh-spin")
    val refreshSpin by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "asterisk-spin"
    )

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream),
        indicator = {
            if (uiState.isRefreshing || pullState.distanceFraction > 0.05f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .safeDrawingPadding()
                        .padding(top = YappSpacing.Sm)
                ) {
                    BrutalSurface(
                        shape = YappShapes.Circle,
                        color = YappColors.Yellow
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsteriskDoodle(
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        rotationZ = if (reducedMotion) 0f else {
                                            if (uiState.isRefreshing) refreshSpin else pullState.distanceFraction * 180f
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    ) {
        when (uiState.loadState) {
            HomeLoadState.Loading -> HomeLoadingSkeleton(reducedMotion = reducedMotion)
            HomeLoadState.Empty -> HomeEmptyState(onWriteFirst = { onOpenScenario(ScenarioType.Busy) })
            HomeLoadState.Error -> HomeErrorState(
                message = uiState.errorMessage ?: stringResource(R.string.home_error_title),
                onRetry = onRetry
            )
            HomeLoadState.Content -> HomeBody(
                uiState = uiState,
                reducedMotion = reducedMotion,
                onOpenScenario = onOpenScenario,
                onOpenTestCall = onOpenTestCall,
                onOpenStatus = onOpenStatus,
                onOpenLogoPicker = onOpenLogoPicker,
                onOpenSettings = onOpenSettings,
                onOpenDebugFlags = onOpenDebugFlags,
                onEntrancePlayed = onEntrancePlayed
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalFoundationApi::class)
@Composable
private fun HomeBody(
    uiState: HomeUiState,
    reducedMotion: Boolean,
    onOpenScenario: (ScenarioType) -> Unit,
    onOpenTestCall: () -> Unit,
    onOpenStatus: () -> Unit,
    onOpenLogoPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDebugFlags: () -> Unit,
    onEntrancePlayed: () -> Unit
) {
    val shouldAnimate = !uiState.hasPlayedEntrance && !reducedMotion

    val welcomeX = remember { Animatable(if (shouldAnimate) -40f else 0f) }
    val welcomeAlpha = remember { Animatable(if (shouldAnimate) 0f else 1f) }
    val bannerY = remember { Animatable(if (shouldAnimate) -32f else 0f) }
    val bannerAlpha = remember { Animatable(if (shouldAnimate) 0f else 1f) }
    val shortcutScales = remember { List(4) { Animatable(if (shouldAnimate) 0.5f else 1f) } }
    val shortcutAlphas = remember { List(4) { Animatable(if (shouldAnimate) 0f else 1f) } }
    val orangeY = remember { Animatable(if (shouldAnimate) 60f else 0f) }
    val orangeAlpha = remember { Animatable(if (shouldAnimate) 0f else 1f) }
    val yellowX = remember { Animatable(if (shouldAnimate) 60f else 0f) }
    val yellowAlpha = remember { Animatable(if (shouldAnimate) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (shouldAnimate) {
            launch {
                welcomeAlpha.animateTo(1f, tween(MotionTokens.Standard))
            }
            launch {
                welcomeX.animateTo(0f, MotionTokens.springBouncy())
            }
            launch {
                delay(60L)
                launch { bannerAlpha.animateTo(1f, tween(MotionTokens.Standard)) }
                launch { bannerY.animateTo(0f, MotionTokens.springBouncy()) }
            }
            shortcutScales.indices.forEach { idx ->
                launch {
                    delay(120L + idx * MotionTokens.StaggerStep.toLong())
                    launch { shortcutAlphas[idx].animateTo(1f, tween(MotionTokens.Standard)) }
                    launch { shortcutScales[idx].animateTo(1f, MotionTokens.springBouncy()) }
                }
            }
            launch {
                delay(280L)
                launch { orangeAlpha.animateTo(1f, tween(MotionTokens.Standard)) }
                launch { orangeY.animateTo(0f, MotionTokens.springBouncy()) }
            }
            launch {
                delay(360L)
                launch { yellowAlpha.animateTo(1f, tween(MotionTokens.Standard)) }
                launch { yellowX.animateTo(0f, MotionTokens.springBouncy()) }
            }
            onEntrancePlayed()
        }
    }

    val countUp = rememberCountUpValue(
        target = uiState.callsGreetedThisMonth,
        reducedMotion = reducedMotion
    )

    val sharedScope = LocalSharedTransitionScope.current
    val visScope = LocalNavAnimatedVisibilityScope.current
    val sharedModifier = if (sharedScope != null && visScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(
                    key = "scenario-${uiState.featuredScenarioType.routeArg}"
                ),
                animatedVisibilityScope = visScope
            )
        }
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal)
            .padding(top = YappSpacing.Base, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
    ) {
        // Welcome row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = welcomeAlpha.value
                    translationX = welcomeX.value.dp.toPx()
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_welcome, uiState.userName),
                style = YappTextStyles.Headline,
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = onOpenDebugFlags
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                val avatarSharedModifier = if (sharedScope != null && visScope != null) {
                    with(sharedScope) {
                        Modifier.sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "yapp-logo-avatar"),
                            animatedVisibilityScope = visScope
                        )
                    }
                } else {
                    Modifier
                }
                BrutalSurface(
                    modifier = avatarSharedModifier
                        .defaultMinSize(
                            minWidth = YappSpacing.MinTouchTarget,
                            minHeight = YappSpacing.MinTouchTarget
                        )
                        .clickable(onClick = onOpenLogoPicker),
                    shape = YappShapes.Circle,
                    color = YappColors.Lavender
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        YappMascot(size = 38.dp)
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.defaultMinSize(
                        minWidth = YappSpacing.MinTouchTarget,
                        minHeight = YappSpacing.MinTouchTarget
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                        tint = YappColors.Ink
                    )
                }
            }
        }

        // Status banner
        Box(
            modifier = Modifier.graphicsLayer {
                alpha = bannerAlpha.value
                translationY = bannerY.value.dp.toPx()
            }
        ) {
            StatusBanner(
                isForwardingOn = uiState.isForwardingOn,
                onClick = onOpenStatus,
                reducedMotion = reducedMotion
            )
        }

        // Four circle shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleIconButton(
                icon = Icons.Rounded.PhoneInTalk,
                label = stringResource(R.string.home_shortcut_busy),
                contentDescription = stringResource(R.string.home_shortcut_busy),
                fillColor = YappColors.Lavender,
                onClick = { onOpenScenario(ScenarioType.Busy) },
                modifier = Modifier.graphicsLayer {
                    alpha = shortcutAlphas[0].value
                    scaleX = shortcutScales[0].value
                    scaleY = shortcutScales[0].value
                }
            )
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.CallMissed,
                label = stringResource(R.string.home_shortcut_no_answer),
                contentDescription = stringResource(R.string.home_shortcut_no_answer),
                fillColor = YappColors.SoftYellow,
                onClick = { onOpenScenario(ScenarioType.NoAnswer) },
                modifier = Modifier.graphicsLayer {
                    alpha = shortcutAlphas[1].value
                    scaleX = shortcutScales[1].value
                    scaleY = shortcutScales[1].value
                }
            )
            CircleIconButton(
                icon = Icons.Rounded.PhoneDisabled,
                label = stringResource(R.string.home_shortcut_unreachable),
                contentDescription = stringResource(R.string.home_shortcut_unreachable),
                fillColor = YappColors.Lime,
                onClick = { onOpenScenario(ScenarioType.Unreachable) },
                modifier = Modifier.graphicsLayer {
                    alpha = shortcutAlphas[2].value
                    scaleX = shortcutScales[2].value
                    scaleY = shortcutScales[2].value
                }
            )
            CircleIconButton(
                icon = Icons.Rounded.PlayArrow,
                label = stringResource(R.string.home_shortcut_test),
                contentDescription = stringResource(R.string.home_shortcut_test),
                fillColor = YappColors.Pink,
                onClick = onOpenTestCall,
                modifier = Modifier.graphicsLayer {
                    alpha = shortcutAlphas[3].value
                    scaleX = shortcutScales[3].value
                    scaleY = shortcutScales[3].value
                }
            )
        }

        // Orange "Write a message" hero card
        BrutalCard(
            modifier = Modifier
                .fillMaxWidth()
                .then(sharedModifier)
                .graphicsLayer {
                    alpha = orangeAlpha.value
                    translationY = orangeY.value.dp.toPx()
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onOpenScenario(uiState.featuredScenarioType) }
                ),
            color = YappColors.Orange,
            shadowOffset = YappSpacing.HeroShadowOffset
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                Text(
                    text = stringResource(R.string.home_write_message_title),
                    style = YappTextStyles.Title
                )
                BrutalCard(
                    modifier = Modifier.fillMaxWidth(),
                    color = YappColors.CardWhite
                ) {
                    Text(
                        text = uiState.latestMessagePreview
                            ?: stringResource(R.string.home_write_message_empty),
                        style = YappTextStyles.Body,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(YappSpacing.Md)
                    )
                }
            }
        }

        // Yellow dashed stats card
        BrutalCard(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = yellowAlpha.value
                    translationX = yellowX.value.dp.toPx()
                },
            color = YappColors.Yellow,
            dashed = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
            ) {
                Text(
                    text = stringResource(R.string.home_stats_title),
                    style = YappTextStyles.Title
                )
                Text(
                    text = countUp.toString(),
                    style = YappTextStyles.Number
                )
                DotGridChart(
                    filledCount = uiState.callsGreetedThisMonth,
                    reducedMotion = reducedMotion
                )
            }
        }
    }
}

@Composable
private fun HomeLoadingSkeleton(reducedMotion: Boolean) {
    val pulseTransition = rememberInfiniteTransition(label = "skeleton-pulse")
    val alpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skeleton-alpha"
    )
    val effectiveAlpha = if (reducedMotion) 0.65f else alpha

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base)
            .graphicsLayer { this.alpha = effectiveAlpha },
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
    ) {
        BrutalCard(modifier = Modifier.fillMaxWidth(0.6f).height(34.dp), color = YappColors.SoftYellow) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(48.dp), color = YappColors.CardWhite) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(150.dp), color = YappColors.Orange) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(170.dp), color = YappColors.Yellow, dashed = true) {}
    }
}

@Composable
private fun HomeEmptyState(onWriteFirst: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            color = YappColors.CardWhite,
            dashed = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                YappMascot(size = 88.dp)
                Text(stringResource(R.string.home_empty_title), style = YappTextStyles.Headline)
                Text(
                    stringResource(R.string.home_empty_body),
                    style = YappTextStyles.Body.copy(color = YappColors.Muted)
                )
                BrutalButton(
                    text = stringResource(R.string.home_write_message_title),
                    onClick = onWriteFirst,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun HomeErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        verticalArrangement = Arrangement.Center
    ) {
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            color = YappColors.Pink
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                Text(message, style = YappTextStyles.Headline)
                BrutalButton(
                    text = stringResource(R.string.home_error_retry),
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    YappTheme {
        HomeContent(
            uiState = HomeUiState(
                loadState = HomeLoadState.Content,
                userName = "Ansh",
                isForwardingOn = true,
                scenarios = FakeData.initialScenarios,
                latestMessagePreview = "Busy: Hey! I'm on another call right now.",
                callsGreetedThisMonth = 18,
                hasPlayedEntrance = true
            ),
            onOpenScenario = {},
            onOpenTestCall = {},
            onOpenStatus = {},
            onRefresh = {},
            onRetry = {},
            onEntrancePlayed = {}
        )
    }
}
