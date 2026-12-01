package com.yapp.app.feature.status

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalDialog
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.components.StatusBanner
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.core.designsystem.theme.accentColor
import com.yapp.app.domain.model.ScenarioType

@Composable
fun StatusScreen(
    onRunSetup: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StatusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StatusContent(
        uiState = uiState,
        onToggleScenario = viewModel::toggleScenario,
        onRequestTurnOffAll = viewModel::requestTurnOffAll,
        onDismissTurnOffDialog = viewModel::dismissTurnOffDialog,
        onConfirmTurnOffAll = viewModel::confirmTurnOffAll,
        onTurnOnAll = viewModel::turnOnAll,
        onRunSetup = onRunSetup,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun StatusContent(
    uiState: StatusUiState,
    onToggleScenario: (ScenarioType, Boolean) -> Unit,
    onRequestTurnOffAll: () -> Unit,
    onDismissTurnOffDialog: () -> Unit,
    onConfirmTurnOffAll: () -> Unit,
    onTurnOnAll: () -> Unit,
    onRunSetup: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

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
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
        ) {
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
                Text(
                    text = stringResource(R.string.status_title),
                    style = YappTextStyles.Display
                )
            }

            StatusBanner(
                isForwardingOn = uiState.isForwardingOn,
                onClick = {},
                reducedMotion = reducedMotion
            )

            ScenarioType.entries.forEachIndexed { index, type ->
                val checked = type in uiState.activeTypes
                BrutalCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = index, reducedMotion = reducedMotion),
                    color = type.accentColor()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(YappSpacing.Base),
                        verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
                    ) {
                        BrutalToggle(
                            checked = checked,
                            onCheckedChange = { onToggleScenario(type, it) },
                            label = type.label,
                            reducedMotion = reducedMotion
                        )
                        if (uiState.lastCheckedLabel.isNotBlank()) {
                            Text(
                                text = uiState.lastCheckedLabel,
                                style = YappTextStyles.Label.copy(color = YappColors.Muted)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(YappSpacing.Sm))

            // Turn off is always as visible as Turn on
            BrutalButton(
                text = stringResource(R.string.status_turn_off_all),
                onClick = onRequestTurnOffAll,
                variant = BrutalButtonVariant.Danger,
                enabled = uiState.isForwardingOn && !uiState.isTurningOff,
                modifier = Modifier.fillMaxWidth()
            )
            BrutalButton(
                text = if (uiState.isForwardingOn) {
                    stringResource(R.string.status_run_setup)
                } else {
                    stringResource(R.string.status_turn_on_all)
                },
                onClick = if (uiState.isForwardingOn) onRunSetup else onTurnOnAll,
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.showTurnOffDialog) {
            BrutalDialog(
                title = stringResource(R.string.status_dialog_title),
                body = stringResource(R.string.status_dialog_body),
                confirmText = stringResource(R.string.status_dialog_confirm),
                dismissText = stringResource(R.string.status_dialog_cancel),
                onConfirm = onConfirmTurnOffAll,
                onDismiss = onDismissTurnOffDialog
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusPreview() {
    YappTheme {
        StatusContent(
            uiState = StatusUiState(
                isForwardingOn = true,
                activeTypes = setOf(ScenarioType.Busy),
                lastCheckedLabel = "Last checked just now"
            ),
            onToggleScenario = { _, _ -> },
            onRequestTurnOffAll = {},
            onDismissTurnOffDialog = {},
            onConfirmTurnOffAll = {},
            onTurnOnAll = {},
            onRunSetup = {},
            onBack = {}
        )
    }
}
