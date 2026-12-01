package com.yapp.app.debug

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.yapp.app.core.designsystem.motion.WipeController
import com.yapp.app.navigation.YappRoute

fun NavGraphBuilder.registerDebugDestinations(
    navController: NavHostController,
    wipeController: WipeController,
    onToggleReducedMotion: (Boolean) -> Unit
) {
    composable<YappRoute.MotionLab> {
        MotionLabScreen(
            onTriggerWipe = {
                wipeController.navigateWithWipe {
                    // Swaps in-place or navigates to ComponentGallery and back
                }
            },
            onTriggerSlapPush = {
                navController.navigate(YappRoute.ComponentGallery)
            },
            onToggleReducedMotion = onToggleReducedMotion,
            onBack = { navController.popBackStack() }
        )
    }

    composable<YappRoute.ComponentGallery> {
        ComponentGalleryScreen()
    }
}
