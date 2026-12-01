package com.yapp.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.OtpField
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun OtpScreen(
    onVerified: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OtpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mismatchError = stringResource(R.string.otp_error_mismatch)
    val incompleteError = stringResource(R.string.otp_error_incomplete)

    OtpContent(
        uiState = uiState,
        onCodeChange = { code ->
            viewModel.onCodeChange(code, mismatchError = mismatchError, onVerified = onVerified)
        },
        onVerify = {
            viewModel.verify(
                incompleteError = incompleteError,
                mismatchError = mismatchError,
                onVerified = onVerified
            )
        },
        onResend = viewModel::resendCode,
        modifier = modifier
    )
}

@Composable
fun OtpContent(
    uiState: OtpUiState,
    onCodeChange: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val formattedTime = "0:%02d".format(uiState.resendSecondsLeft)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
    ) {
        Text(
            text = stringResource(R.string.otp_title),
            style = YappTextStyles.Display,
            modifier = Modifier.staggeredEntrance(index = 0, reducedMotion = reducedMotion)
        )

        Text(
            text = stringResource(R.string.otp_subtitle, uiState.phone.ifEmpty { "+91" }),
            style = YappTextStyles.Body.copy(color = YappColors.Muted),
            modifier = Modifier.staggeredEntrance(index = 1, reducedMotion = reducedMotion)
        )

        Spacer(Modifier.height(YappSpacing.Sm))

        OtpField(
            code = uiState.code,
            onCodeChange = onCodeChange,
            isError = uiState.isError,
            isSuccess = uiState.isSuccess,
            shakeTrigger = uiState.shakeTrigger,
            reducedMotion = reducedMotion,
            modifier = Modifier.staggeredEntrance(index = 2, reducedMotion = reducedMotion)
        )

        if (uiState.errorText != null) {
            Text(
                text = uiState.errorText,
                style = YappTextStyles.Label.copy(color = YappColors.Danger)
            )
        }

        BrutalButton(
            text = stringResource(R.string.otp_verify_action),
            onClick = onVerify,
            loading = uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(index = 3, reducedMotion = reducedMotion)
        )

        if (uiState.resendSecondsLeft > 0) {
            Text(
                text = stringResource(R.string.otp_resend_timer, formattedTime),
                style = YappTextStyles.Label.copy(color = YappColors.Muted)
            )
        } else {
            BrutalButton(
                text = stringResource(R.string.otp_resend_action),
                onClick = onResend,
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OtpPreview() {
    YappTheme {
        OtpContent(
            uiState = OtpUiState(phone = "+91 9876543210", code = "123"),
            onCodeChange = {},
            onVerify = {},
            onResend = {}
        )
    }
}
