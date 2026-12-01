package com.yapp.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalTextField
import com.yapp.app.core.designsystem.doodles.SpeechBubbleDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun SignInScreen(
    onOtpSent: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignInViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val invalidError = stringResource(R.string.sign_in_error_invalid_phone)

    SignInContent(
        uiState = uiState,
        onPhoneChange = viewModel::onPhoneChange,
        onSendOtp = { viewModel.sendOtp(invalidError, onOtpSent) },
        modifier = modifier
    )
}

@Composable
fun SignInContent(
    uiState: SignInUiState,
    onPhoneChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
    ) {
        SpeechBubbleDoodle(
            modifier = Modifier.staggeredEntrance(index = 0, reducedMotion = reducedMotion)
        )

        Text(
            text = stringResource(R.string.sign_in_title),
            style = YappTextStyles.Display,
            modifier = Modifier.staggeredEntrance(index = 1, reducedMotion = reducedMotion)
        )

        Spacer(Modifier.height(YappSpacing.Sm))

        BrutalTextField(
            value = uiState.phoneDigits,
            onValueChange = onPhoneChange,
            label = stringResource(R.string.sign_in_field_label),
            placeholder = stringResource(R.string.sign_in_field_placeholder),
            errorText = uiState.errorText,
            shakeTrigger = uiState.shakeTrigger,
            singleLine = true,
            reducedMotion = reducedMotion,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSendOtp() }),
            leadingContent = {
                Box(
                    modifier = Modifier
                        .background(YappColors.SoftYellow, CircleShape)
                        .border(2.dp, YappColors.Ink, CircleShape)
                        .padding(horizontal = YappSpacing.Md, vertical = YappSpacing.Xs)
                ) {
                    Text(
                        text = stringResource(R.string.sign_in_country_code),
                        style = YappTextStyles.Label
                    )
                }
            },
            modifier = Modifier.staggeredEntrance(index = 2, reducedMotion = reducedMotion)
        )

        BrutalButton(
            text = stringResource(R.string.sign_in_send_otp),
            onClick = onSendOtp,
            loading = uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(index = 3, reducedMotion = reducedMotion)
        )

        Text(
            text = stringResource(R.string.sign_in_helper),
            style = YappTextStyles.Body.copy(color = YappColors.Muted),
            modifier = Modifier.staggeredEntrance(index = 4, reducedMotion = reducedMotion)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    YappTheme {
        SignInContent(
            uiState = SignInUiState(phoneDigits = "9876543210"),
            onPhoneChange = {},
            onSendOtp = {}
        )
    }
}
