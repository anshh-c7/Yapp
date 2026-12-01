package com.yapp.app.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yapp.app.core.designsystem.components.BrutalBottomSheet
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalToggle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.data.fake.DebugFlagsState

@Composable
fun DebugFlagsSheet(
    visible: Boolean,
    state: DebugFlagsState,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onToggleLoading: (Boolean) -> Unit,
    onToggleEmpty: (Boolean) -> Unit,
    onToggleError: (Boolean) -> Unit,
    onToggleOffline: (Boolean) -> Unit,
    onToggleLargeFont: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onOpenMotionLab: () -> Unit,
    onOpenComponentGallery: () -> Unit,
    onResetAll: () -> Unit
) {
    BrutalBottomSheet(
        visible = visible,
        onDismiss = onDismiss,
        reducedMotion = LocalReducedMotion.current
    ) {
        Text("Debug Flags", style = YappTextStyles.Headline)
        Spacer(Modifier.height(YappSpacing.Sm))
        Column(verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)) {
            BrutalToggle(checked = state.forceLoading, onCheckedChange = onToggleLoading, label = "Force loading")
            BrutalToggle(checked = state.forceEmpty, onCheckedChange = onToggleEmpty, label = "Force empty")
            BrutalToggle(checked = state.forceError, onCheckedChange = onToggleError, label = "Force error")
            BrutalToggle(checked = state.forceOffline, onCheckedChange = onToggleOffline, label = "Force offline banner")
            BrutalToggle(checked = state.largeFontPreview, onCheckedChange = onToggleLargeFont, label = "Large font preview (1.45x)")
            BrutalToggle(checked = reducedMotion, onCheckedChange = onToggleReducedMotion, label = "Reduced motion")
        }
        Spacer(Modifier.height(YappSpacing.Md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            BrutalButton(
                text = "Motion Lab",
                onClick = { onDismiss(); onOpenMotionLab() },
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.weight(1f)
            )
            BrutalButton(
                text = "Gallery",
                onClick = { onDismiss(); onOpenComponentGallery() },
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(YappSpacing.Sm))
        BrutalButton(
            text = "Reset all flags",
            onClick = onResetAll,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
