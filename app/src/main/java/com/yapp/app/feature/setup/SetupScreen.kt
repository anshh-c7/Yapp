package com.yapp.app.feature.setup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.components.BrutalBottomSheet
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.data.fake.FakeData
import kotlinx.coroutines.delay

@Composable
fun SetupScreen(
    onFinished: () -> Unit,
    onNotNow: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SetupContent(
        uiState = uiState,
        onBack = {
            if (uiState.step == 0) onNotNow() else viewModel.previousStep()
        },
        onNext = viewModel::nextStep,
        onNotNow = onNotNow,
        onOpenSimSheet = viewModel::openSimSheet,
        onDismissSimSheet = viewModel::dismissSimSheet,
        onSelectSim = viewModel::selectSim,
        onOpenPermissionSheet = viewModel::openPermissionSheet,
        onDismissPermissionSheet = viewModel::dismissPermissionSheet,
        onConfirmEnable = { viewModel.confirmEnableForwarding(onFinished) },
        modifier = modifier
    )
}

@Composable
fun SetupContent(
    uiState: SetupUiState,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onNotNow: () -> Unit,
    onOpenSimSheet: () -> Unit,
    onDismissSimSheet: () -> Unit,
    onSelectSim: (Int) -> Unit,
    onOpenPermissionSheet: () -> Unit,
    onDismissPermissionSheet: () -> Unit,
    onConfirmEnable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val simLabels = listOf(
        stringResource(R.string.setup_sim_1),
        stringResource(R.string.setup_sim_2)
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
                .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
        ) {
            // Top bar + 3 progress blocks
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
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
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    repeat(3) { index ->
                        ProgressBlock(
                            filled = index <= uiState.step,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Step content with horizontal slap-in push
            AnimatedContent(
                targetState = uiState.step,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(MotionTokens.Micro)) togetherWith fadeOut(tween(MotionTokens.Micro))
                    } else {
                        val forward = targetState >= initialState
                        (slideInHorizontally(MotionTokens.springBouncy()) { if (forward) it else -it } + fadeIn()) togetherWith
                            (slideOutHorizontally(tween(MotionTokens.Standard)) { if (forward) -it / 3 else it / 3 } + fadeOut())
                    }
                },
                label = "setup-step"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
                ) {
                    when (step) {
                        0 -> SetupStepOne()
                        1 -> SetupStepTwo(codes = uiState.codes, reducedMotion = reducedMotion)
                        else -> SetupStepThree(
                            selectedSimLabel = simLabels.getOrElse(uiState.selectedSimIndex) { simLabels.first() },
                            onOpenSimSheet = onOpenSimSheet
                        )
                    }
                }
            }

            // Bottom action buttons
            Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
                if (uiState.step < 2) {
                    BrutalButton(
                        text = stringResource(R.string.setup_next),
                        onClick = onNext,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    BrutalButton(
                        text = stringResource(R.string.setup_turn_on),
                        onClick = onOpenPermissionSheet,
                        loading = uiState.isEnabling,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                BrutalButton(
                    text = stringResource(R.string.setup_not_now),
                    onClick = onNotNow,
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // SIM chooser sheet
        BrutalBottomSheet(
            visible = uiState.showSimSheet,
            onDismiss = onDismissSimSheet,
            reducedMotion = reducedMotion
        ) {
            Text(stringResource(R.string.setup_sim_sheet_title), style = YappTextStyles.Headline)
            Spacer(Modifier.height(YappSpacing.Xs))
            Text(
                stringResource(R.string.setup_sim_sheet_body),
                style = YappTextStyles.Body.copy(color = YappColors.Muted)
            )
            Spacer(Modifier.height(YappSpacing.Base))
            simLabels.forEachIndexed { idx, label ->
                BrutalButton(
                    text = label,
                    onClick = { onSelectSim(idx) },
                    variant = if (idx == uiState.selectedSimIndex) BrutalButtonVariant.Primary else BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(YappSpacing.Sm))
            }
        }

        // Permission rationale sheet
        BrutalBottomSheet(
            visible = uiState.showPermissionSheet,
            onDismiss = onDismissPermissionSheet,
            reducedMotion = reducedMotion
        ) {
            Text(stringResource(R.string.setup_perm_sheet_title), style = YappTextStyles.Headline)
            Spacer(Modifier.height(YappSpacing.Xs))
            Text(
                stringResource(R.string.setup_perm_sheet_body),
                style = YappTextStyles.Body.copy(color = YappColors.Muted)
            )
            Spacer(Modifier.height(YappSpacing.Base))
            BrutalButton(
                text = stringResource(R.string.setup_perm_allow),
                onClick = onConfirmEnable,
                loading = uiState.isEnabling,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(YappSpacing.Sm))
            BrutalButton(
                text = stringResource(R.string.setup_not_now),
                onClick = onDismissPermissionSheet,
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProgressBlock(
    filled: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(filled) {
        if (filled && !reducedMotion) {
            scale.snapTo(1f)
            scale.animateTo(1.1f, tween(90))
            scale.animateTo(1f, MotionTokens.springBouncy())
        }
    }
    val color by animateColorAsState(
        targetValue = if (filled) YappColors.Yellow else YappColors.Cream,
        animationSpec = tween(MotionTokens.Micro),
        label = "progress-color"
    )
    Box(
        modifier = modifier
            .height(14.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(RoundedCornerShape(6.dp))
            .background(color, RoundedCornerShape(6.dp))
            .border(2.dp, YappColors.Ink, RoundedCornerShape(6.dp))
    )
}

@Composable
private fun SetupStepOne() {
    PhoneMascotDoodle()
    Text(text = stringResource(R.string.setup_step_1_title), style = YappTextStyles.Display)
    BrutalCard(modifier = Modifier.fillMaxWidth(), color = YappColors.SoftYellow) {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            Text(text = stringResource(R.string.setup_step_1_body), style = YappTextStyles.Body)
            Text(text = stringResource(R.string.setup_step_1_safe), style = YappTextStyles.Title)
        }
    }
}

@Composable
private fun SetupStepTwo(
    codes: List<com.yapp.app.domain.model.ForwardingCode>,
    reducedMotion: Boolean
) {
    val fullText = remember(codes) {
        codes.joinToString("\n") { "${it.type.label}: ${it.code}" }
    }
    var visibleChars by remember(fullText, reducedMotion) {
        mutableIntStateOf(if (reducedMotion) fullText.length else 0)
    }

    LaunchedEffect(fullText, reducedMotion) {
        if (reducedMotion) {
            visibleChars = fullText.length
        } else {
            visibleChars = 0
            for (i in 1..fullText.length) {
                delay(18L)
                visibleChars = i
            }
        }
    }

    Text(text = stringResource(R.string.setup_step_2_title), style = YappTextStyles.Display)
    BrutalCard(modifier = Modifier.fillMaxWidth(), color = YappColors.CardWhite) {
        Text(
            text = fullText.take(visibleChars),
            style = YappTextStyles.Mono,
            modifier = Modifier
                .fillMaxWidth()
                .padding(YappSpacing.Base)
        )
    }
    Text(
        text = stringResource(R.string.setup_step_2_note),
        style = YappTextStyles.Body.copy(color = YappColors.Muted)
    )
}

@Composable
private fun SetupStepThree(
    selectedSimLabel: String,
    onOpenSimSheet: () -> Unit
) {
    Text(text = stringResource(R.string.setup_step_3_title), style = YappTextStyles.Display)
    BrutalCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenSimSheet),
        color = YappColors.Lavender
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(YappSpacing.Base),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SimCard,
                    contentDescription = null,
                    tint = YappColors.Ink
                )
                Column {
                    Text(
                        text = stringResource(R.string.setup_step_3_sim_label),
                        style = YappTextStyles.Label.copy(color = YappColors.Muted)
                    )
                    Text(text = selectedSimLabel, style = YappTextStyles.Title)
                }
            }
            BrutalChip(label = "Change", selected = false, onClick = onOpenSimSheet)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SetupPreview() {
    YappTheme {
        SetupContent(
            uiState = SetupUiState(step = 1, codes = FakeData.forwardingCodes),
            onBack = {},
            onNext = {},
            onNotNow = {},
            onOpenSimSheet = {},
            onDismissSimSheet = {},
            onSelectSim = {},
            onOpenPermissionSheet = {},
            onDismissPermissionSheet = {},
            onConfirmEnable = {}
        )
    }
}
