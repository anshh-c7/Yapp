package com.yapp.app.feature.activity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalDialog
import com.yapp.app.core.designsystem.components.BrutalEmptyState
import com.yapp.app.core.designsystem.components.BrutalErrorState
import com.yapp.app.core.designsystem.components.BrutalLoadingSkeleton
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.core.designsystem.theme.accentColor
import com.yapp.app.data.fake.FakeData
import com.yapp.app.domain.model.ActivityEntry

@Composable
fun ActivityScreen(
    onWriteMessage: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivityViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ActivityContent(
        uiState = uiState,
        onRequestClear = viewModel::requestClear,
        onDismissClear = viewModel::dismissClear,
        onConfirmClear = viewModel::confirmClear,
        onWriteMessage = onWriteMessage,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@Composable
fun ActivityContent(
    uiState: ActivityUiState,
    onRequestClear: () -> Unit,
    onDismissClear: () -> Unit,
    onConfirmClear: () -> Unit,
    onWriteMessage: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
    ) {
        when (uiState.loadState) {
            ActivityLoadState.Loading -> BrutalLoadingSkeleton(reducedMotion = reducedMotion)
            ActivityLoadState.Error -> BrutalErrorState(
                title = stringResource(R.string.generic_error_title),
                body = stringResource(R.string.generic_error_body),
                retryLabel = stringResource(R.string.home_error_retry),
                onRetry = onRetry
            )
            ActivityLoadState.Empty -> BrutalEmptyState(
                title = stringResource(R.string.activity_empty_title),
                body = stringResource(R.string.activity_empty_body),
                actionLabel = stringResource(R.string.home_write_message_title),
                onAction = onWriteMessage
            )
            ActivityLoadState.Content -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(horizontal = YappSpacing.ScreenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
                ) {
                    item {
                        Spacer(Modifier.height(YappSpacing.Base))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.activity_title),
                                    style = YappTextStyles.Display
                                )
                                Text(
                                    text = stringResource(R.string.activity_calls_greeted, uiState.callsGreeted),
                                    style = YappTextStyles.Title.copy(color = YappColors.Muted)
                                )
                            }
                        }
                        Spacer(Modifier.height(YappSpacing.Sm))
                        BrutalButton(
                            text = stringResource(R.string.activity_clear_log),
                            onClick = onRequestClear,
                            variant = BrutalButtonVariant.Secondary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    itemsIndexed(
                        items = uiState.entries,
                        key = { _, item -> item.id }
                    ) { index, entry ->
                        AnimatedVisibility(
                            visible = !uiState.isClearing,
                            exit = if (reducedMotion) {
                                fadeOut(tween(MotionTokens.Micro))
                            } else {
                                slideOutVertically(tween(MotionTokens.Standard)) { it / 2 } + fadeOut()
                            }
                        ) {
                            ActivityRowCard(
                                entry = entry,
                                modifier = Modifier.staggeredEntrance(
                                    index = index.coerceAtMost(8),
                                    reducedMotion = reducedMotion
                                )
                            )
                        }
                    }

                    item {
                        Spacer(Modifier.height(104.dp))
                    }
                }
            }
        }

        if (uiState.showClearDialog) {
            BrutalDialog(
                title = stringResource(R.string.activity_clear_title),
                body = stringResource(R.string.activity_clear_body),
                confirmText = stringResource(R.string.activity_clear_confirm),
                dismissText = stringResource(R.string.activity_clear_cancel),
                onConfirm = onConfirmClear,
                onDismiss = onDismissClear
            )
        }
    }
}

@Composable
private fun ActivityRowCard(
    entry: ActivityEntry,
    modifier: Modifier = Modifier
) {
    BrutalCard(
        modifier = modifier.fillMaxWidth(),
        color = YappColors.CardWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(YappSpacing.Base),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(text = entry.maskedCaller, style = YappTextStyles.Title)
                Text(
                    text = entry.timestampLabel,
                    style = YappTextStyles.Label.copy(color = YappColors.Muted)
                )
            }
            Box(
                modifier = Modifier
                    .background(entry.scenarioType.accentColor(), CircleShape)
                    .border(2.dp, YappColors.Ink, CircleShape)
                    .padding(horizontal = YappSpacing.Md, vertical = YappSpacing.Xs)
            ) {
                Text(text = entry.scenarioType.label, style = YappTextStyles.Label)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityPreview() {
    YappTheme {
        ActivityContent(
            uiState = ActivityUiState(
                loadState = ActivityLoadState.Content,
                callsGreeted = 18,
                entries = FakeData.initialActivityEntries.take(5)
            ),
            onRequestClear = {},
            onDismissClear = {},
            onConfirmClear = {},
            onWriteMessage = {},
            onRetry = {}
        )
    }
}
