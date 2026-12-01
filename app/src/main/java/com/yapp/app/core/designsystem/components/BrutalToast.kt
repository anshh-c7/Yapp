package com.yapp.app.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlinx.coroutines.delay

enum class BrutalToastType {
    Success,
    Error
}

@Composable
fun BrutalToast(
    visible: Boolean,
    message: String,
    type: BrutalToastType,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMs: Long = 2600L,
    reducedMotion: Boolean = false
) {
    LaunchedEffect(visible, message) {
        if (visible) {
            delay(autoDismissMs)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reducedMotion) fadeIn() else slideInVertically(
            animationSpec = MotionTokens.springBouncy(),
            initialOffsetY = { -it * 2 }
        ),
        exit = if (reducedMotion) fadeOut() else slideOutVertically(
            targetOffsetY = { -it * 2 }
        )
    ) {
        val fillColor = if (type == BrutalToastType.Success) YappColors.Lime else YappColors.Pink
        val icon = if (type == BrutalToastType.Success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline

        BrutalSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YappSpacing.ScreenHorizontal),
            shape = YappShapes.Pill,
            color = fillColor
        ) {
            Row(
                modifier = Modifier.padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = if (type == BrutalToastType.Success) "Success" else "Error",
                    tint = YappColors.Ink,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    style = YappTextStyles.Label
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF6E5)
@Composable
private fun BrutalToastPreview() {
    YappTheme {
        Column(
            modifier = Modifier.padding(vertical = YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            BrutalToast(
                visible = true,
                message = "Greeting saved!",
                type = BrutalToastType.Success,
                onDismiss = {}
            )
            BrutalToast(
                visible = true,
                message = "Couldn't save right now. Try again.",
                type = BrutalToastType.Error,
                onDismiss = {}
            )
        }
    }
}
