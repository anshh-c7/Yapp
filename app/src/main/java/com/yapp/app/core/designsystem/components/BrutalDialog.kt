package com.yapp.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme

@Composable
fun BrutalDialog(
    title: String,
    body: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmVariant: BrutalButtonVariant = BrutalButtonVariant.Danger
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(YappSpacing.Lg),
        contentAlignment = Alignment.Center
    ) {
        BrutalSurface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = YappShapes.Card,
            color = YappColors.Cream,
            shadowOffset = YappSpacing.HeroShadowOffset
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                Text(text = title, style = YappTextStyles.Headline)
                Text(text = body, style = YappTextStyles.Body)
                Spacer(Modifier.height(YappSpacing.Xs))
                BrutalButton(
                    text = confirmText,
                    onClick = onConfirm,
                    variant = confirmVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = dismissText,
                    onClick = onDismiss,
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalDialogPreview() {
    YappTheme {
        BrutalDialog(
            title = "Turn off Yapp?",
            body = "Your calls will go back to the operator's messages.",
            confirmText = "Turn off all",
            dismissText = "Keep Yapp on",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
