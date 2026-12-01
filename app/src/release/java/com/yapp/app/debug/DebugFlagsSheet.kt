package com.yapp.app.debug

import androidx.compose.runtime.Composable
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
    // No-op in release builds
}
