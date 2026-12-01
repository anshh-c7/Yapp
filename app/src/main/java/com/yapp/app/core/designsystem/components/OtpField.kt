package com.yapp.app.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.brutalShake
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun OtpField(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    isError: Boolean = false,
    isSuccess: Boolean = false,
    shakeTrigger: Int = 0,
    reducedMotion: Boolean = false
) {
    val focusRequester = remember { FocusRequester() }
    val cursorTransition = rememberInfiniteTransition(label = "otp-cursor")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor-blink"
    )

    Box(
        modifier = modifier
            .brutalShake(trigger = shakeTrigger, reducedMotion = reducedMotion)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { focusRequester.requestFocus() }
    ) {
        // Hidden input capturing keyboard entry
        BasicTextField(
            value = code,
            onValueChange = { incoming ->
                val digits = incoming.filter(Char::isDigit).take(length)
                onCodeChange(digits)
            },
            modifier = Modifier
                .size(1.dp)
                .alpha(0f)
                .focusRequester(focusRequester),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm, Alignment.CenterHorizontally)
        ) {
            repeat(length) { index ->
                val char = code.getOrNull(index)
                val isActive = index == code.length.coerceAtMost(length - 1) && !isSuccess
                val lift by animateDpAsState(
                    targetValue = if (isActive && !reducedMotion) (-2).dp else 0.dp,
                    animationSpec = MotionTokens.springSnappyDp(),
                    label = "otp-lift-$index"
                )
                val boxColor by animateColorAsState(
                    targetValue = when {
                        isSuccess -> YappColors.Lime
                        isError -> YappColors.Pink.copy(alpha = 0.25f)
                        else -> YappColors.CardWhite
                    },
                    animationSpec = tween(
                        durationMillis = MotionTokens.Micro,
                        delayMillis = if (isSuccess && !reducedMotion) index * 45 else 0
                    ),
                    label = "otp-color-$index"
                )

                BrutalSurface(
                    modifier = Modifier
                        .weight(1f)
                        .offset(y = lift)
                        .semantics { contentDescription = "Digit ${index + 1}" },
                    shape = YappShapes.OtpBox,
                    color = boxColor,
                    borderColor = if (isError) YappColors.Danger else YappColors.Ink
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (char != null) {
                            Text(
                                text = char.toString(),
                                style = YappTextStyles.Headline
                            )
                        } else if (isActive) {
                            Box(
                                modifier = Modifier
                                    .size(width = 2.5.dp, height = 22.dp)
                                    .alpha(if (reducedMotion) 1f else cursorAlpha)
                                    .background(YappColors.Ink)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun OtpFieldPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
        ) {
            OtpField(code = "123", onCodeChange = {})
            Spacer(Modifier.height(YappSpacing.Xs))
            OtpField(code = "999999", onCodeChange = {}, isError = true)
            Spacer(Modifier.height(YappSpacing.Xs))
            OtpField(code = "123456", onCodeChange = {}, isSuccess = true)
        }
    }
}
