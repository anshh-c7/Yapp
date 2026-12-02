package com.yapp.app.feature.settings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalBottomSheet
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalDialog
import com.yapp.app.core.designsystem.components.BrutalErrorState
import com.yapp.app.core.designsystem.components.BrutalLoadingSkeleton
import com.yapp.app.core.designsystem.components.BrutalToast
import com.yapp.app.core.designsystem.components.BrutalToastType
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.components.LocalAppLogo
import com.yapp.app.core.designsystem.components.YappMascot
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun SettingsScreen(
    onOpenStatus: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLogoPicker: () -> Unit = {},
    onLoggedOut: () -> Unit,
    onAccountDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        uiState = uiState,
        onToggleReduceMotion = viewModel::setReduceMotion,
        onOpenStatus = onOpenStatus,
        onOpenPrivacy = onOpenPrivacy,
        onOpenLogoPicker = onOpenLogoPicker,
        onOpenHelp = viewModel::openHelp,
        onDismissHelp = viewModel::dismissHelp,
        onRequestClearLog = viewModel::requestClearLog,
        onDismissClearLog = viewModel::dismissClearLog,
        onConfirmClearLog = viewModel::confirmClearLog,
        onRequestLogout = viewModel::requestLogout,
        onDismissLogout = viewModel::dismissLogout,
        onConfirmLogout = { viewModel.confirmLogout(onLoggedOut) },
        onRequestDelete = viewModel::requestDeleteAccount,
        onDismissDelete = viewModel::dismissDeleteAccount,
        onConfirmDelete = { viewModel.confirmDeleteAccount(onAccountDeleted) },
        onDismissToast = viewModel::dismissToast,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onToggleReduceMotion: (Boolean) -> Unit,
    onOpenStatus: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLogoPicker: () -> Unit = {},
    onOpenHelp: () -> Unit,
    onDismissHelp: () -> Unit,
    onRequestClearLog: () -> Unit,
    onDismissClearLog: () -> Unit,
    onConfirmClearLog: () -> Unit,
    onRequestLogout: () -> Unit,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
    onRequestDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissToast: () -> Unit,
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
            SettingsLoadState.Loading -> BrutalLoadingSkeleton(reducedMotion = reducedMotion)
            SettingsLoadState.Error -> BrutalErrorState(
                title = stringResource(R.string.generic_error_title),
                body = stringResource(R.string.generic_error_body),
                retryLabel = stringResource(R.string.home_error_retry),
                onRetry = onRetry
            )
            SettingsLoadState.Content -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YappSpacing.ScreenHorizontal)
                        .padding(top = YappSpacing.Base, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = YappTextStyles.Display
                    )

                    // Plain privacy summary card
                    BrutalCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 0, reducedMotion = reducedMotion),
                        color = YappColors.SoftYellow
                    ) {
                        Column(
                            modifier = Modifier.padding(YappSpacing.Base),
                            verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_store_title),
                                style = YappTextStyles.Title
                            )
                            Text(
                                text = stringResource(R.string.settings_store_body),
                                style = YappTextStyles.Body
                            )
                            Spacer(Modifier.height(YappSpacing.Xs))
                            Text(
                                text = stringResource(R.string.settings_dont_store_title),
                                style = YappTextStyles.Title
                            )
                            Text(
                                text = stringResource(R.string.settings_dont_store_body),
                                style = YappTextStyles.Body
                            )
                        }
                    }

                    // App logo row
                    val currentLogo = LocalAppLogo.current
                    BrutalCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 1, reducedMotion = reducedMotion)
                            .clickable(onClick = onOpenLogoPicker),
                        color = YappColors.Lavender
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                                .padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
                            ) {
                                YappMascot(size = 40.dp)
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_app_logo),
                                        style = YappTextStyles.Title
                                    )
                                    Text(
                                        text = currentLogo.displayName,
                                        style = YappTextStyles.Label.copy(color = YappColors.Muted)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = YappColors.Ink
                            )
                        }
                    }

                    // Reduce motion toggle
                    BrutalCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 1, reducedMotion = reducedMotion),
                        color = YappColors.CardWhite
                    ) {
                        Box(modifier = Modifier.padding(YappSpacing.Base)) {
                            BrutalToggle(
                                checked = uiState.reduceMotion,
                                onCheckedChange = onToggleReduceMotion,
                                label = stringResource(R.string.settings_reduce_motion),
                                reducedMotion = reducedMotion
                            )
                        }
                    }

                    SettingsNavRow(
                        title = stringResource(R.string.settings_forwarding_status),
                        color = YappColors.Lime,
                        onClick = onOpenStatus,
                        modifier = Modifier.staggeredEntrance(index = 2, reducedMotion = reducedMotion)
                    )

                    SettingsNavRow(
                        title = stringResource(R.string.settings_privacy_policy),
                        color = YappColors.Lavender,
                        onClick = onOpenPrivacy,
                        modifier = Modifier.staggeredEntrance(index = 3, reducedMotion = reducedMotion)
                    )

                    SettingsNavRow(
                        title = stringResource(R.string.settings_help),
                        color = YappColors.CardWhite,
                        onClick = onOpenHelp,
                        modifier = Modifier.staggeredEntrance(index = 4, reducedMotion = reducedMotion)
                    )

                    Spacer(Modifier.height(YappSpacing.Sm))

                    BrutalButton(
                        text = stringResource(R.string.activity_clear_log),
                        onClick = onRequestClearLog,
                        variant = BrutalButtonVariant.Secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 5, reducedMotion = reducedMotion)
                    )

                    BrutalButton(
                        text = stringResource(R.string.auth_log_out),
                        onClick = onRequestLogout,
                        variant = BrutalButtonVariant.Secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 6, reducedMotion = reducedMotion)
                    )

                    BrutalButton(
                        text = stringResource(R.string.settings_delete_account),
                        onClick = onRequestDelete,
                        variant = BrutalButtonVariant.Danger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 7, reducedMotion = reducedMotion)
                    )
                }
            }
        }

        BrutalToast(
            visible = uiState.toastMessage != null,
            message = uiState.toastMessage.orEmpty(),
            type = BrutalToastType.Success,
            onDismiss = onDismissToast,
            reducedMotion = reducedMotion,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = YappSpacing.Sm)
        )

        BrutalBottomSheet(
            visible = uiState.showHelpSheet,
            onDismiss = onDismissHelp,
            reducedMotion = reducedMotion
        ) {
            Text(stringResource(R.string.settings_help), style = YappTextStyles.Headline)
            Spacer(Modifier.height(YappSpacing.Sm))
            Text(stringResource(R.string.settings_help_body), style = YappTextStyles.Body)
            Spacer(Modifier.height(YappSpacing.Base))
            BrutalButton(
                text = "Got it",
                onClick = onDismissHelp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.showClearDialog) {
            BrutalDialog(
                title = stringResource(R.string.activity_clear_title),
                body = stringResource(R.string.activity_clear_body),
                confirmText = stringResource(R.string.activity_clear_confirm),
                dismissText = stringResource(R.string.activity_clear_cancel),
                onConfirm = onConfirmClearLog,
                onDismiss = onDismissClearLog
            )
        }

        if (uiState.showLogoutDialog) {
            BrutalDialog(
                title = stringResource(R.string.auth_log_out_title),
                body = stringResource(R.string.auth_log_out_body),
                confirmText = stringResource(R.string.auth_log_out_confirm),
                dismissText = stringResource(R.string.auth_log_out_cancel),
                onConfirm = onConfirmLogout,
                onDismiss = onDismissLogout
            )
        }

        if (uiState.showDeleteDialog) {
            BrutalDialog(
                title = stringResource(R.string.settings_delete_title),
                body = stringResource(R.string.settings_delete_body),
                confirmText = stringResource(R.string.settings_delete_confirm),
                dismissText = stringResource(R.string.settings_delete_cancel),
                onConfirm = onConfirmDelete,
                onDismiss = onDismissDelete
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BrutalCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = color
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                .padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = YappTextStyles.Title)
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = YappColors.Ink
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    YappTheme {
        SettingsContent(
            uiState = SettingsUiState(),
            onToggleReduceMotion = {},
            onOpenStatus = {},
            onOpenPrivacy = {},
            onOpenHelp = {},
            onDismissHelp = {},
            onRequestClearLog = {},
            onDismissClearLog = {},
            onConfirmClearLog = {},
            onRequestLogout = {},
            onDismissLogout = {},
            onConfirmLogout = {},
            onRequestDelete = {},
            onDismissDelete = {},
            onConfirmDelete = {},
            onDismissToast = {},
            onRetry = {}
        )
    }
}
