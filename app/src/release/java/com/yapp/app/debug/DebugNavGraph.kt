package com.yapp.app.debug

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import com.yapp.app.core.designsystem.motion.WipeController

fun NavGraphBuilder.registerDebugDestinations(
    navController: NavHostController,
    wipeController: WipeController,
    onToggleReducedMotion: (Boolean) -> Unit
) {
    // No-op in release builds
}
