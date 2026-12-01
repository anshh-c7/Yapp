package com.yapp.app.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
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
fun BrutalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    maxLength: Int? = null,
    errorText: String? = null,
    shakeTrigger: Int = 0,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    enabled: Boolean = true,
    reducedMotion: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val shadowOffset by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            isFocused -> YappSpacing.HeroShadowOffset
            else -> YappSpacing.ShadowOffset
        },
        animationSpec = tween(MotionTokens.Micro),
        label = "field-shadow"
    )
    val labelNudge by animateDpAsState(
        targetValue = if (isFocused && !reducedMotion) (-2).dp else 0.dp,
        animationSpec = tween(MotionTokens.Micro),
        label = "label-nudge"
    )

    val nearLimit = maxLength != null && (maxLength - value.length) <= 10
    val counterColor by animateColorAsState(
        targetValue = when {
            errorText != null -> YappColors.Danger
            nearLimit -> YappColors.Pink
            else -> YappColors.Muted
        },
        animationSpec = tween(MotionTokens.Micro),
        label = "counter-color"
    )

    Column(
        modifier = modifier.brutalShake(trigger = shakeTrigger, reducedMotion = reducedMotion)
    ) {
        Text(
            text = label,
            style = YappTextStyles.Label.copy(
                color = if (errorText != null) YappColors.Danger else YappColors.Ink
            ),
            modifier = Modifier.offset(y = labelNudge)
        )
        Spacer(Modifier.height(YappSpacing.Xs))

        BrutalSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = YappShapes.TextField,
            color = if (enabled) YappColors.CardWhite else YappColors.DisabledFill,
            shadowOffset = shadowOffset,
            borderColor = if (errorText != null) YappColors.Danger else YappColors.Ink
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                    .padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Md),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
            ) {
                if (leadingContent != null) {
                    leadingContent()
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = YappTextStyles.Body.copy(color = YappColors.Muted)
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        textStyle = YappTextStyles.Body,
                        cursorBrush = SolidColor(YappColors.Ink),
                        interactionSource = interactionSource,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions
                    )
                }
            }
        }

        if (errorText != null || maxLength != null) {
            Spacer(Modifier.height(YappSpacing.Xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = errorText ?: "",
                    style = YappTextStyles.Label.copy(color = YappColors.Danger),
                    modifier = Modifier.weight(1f)
                )
                if (maxLength != null) {
                    Text(
                        text = "${value.length}/$maxLength",
                        style = YappTextStyles.Label.copy(color = counterColor)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalTextFieldPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
        ) {
            BrutalTextField(
                value = "Hey! I'm on another call right now.",
                onValueChange = {},
                label = "What should callers hear?",
                maxLength = 160
            )
            BrutalTextField(
                value = "",
                onValueChange = {},
                label = "What should callers hear?",
                placeholder = "Write a short greeting...",
                maxLength = 160,
                errorText = "Write a short message first."
            )
        }
    }
}
