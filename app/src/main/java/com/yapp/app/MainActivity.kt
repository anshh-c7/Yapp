package com.yapp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.core.designsystem.components.LocalAppLogo
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionPrefs
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.data.fake.DebugFlags
import com.yapp.app.debug.DebugFlagsSheet
import com.yapp.app.debug.registerDebugDestinations
import com.yapp.app.domain.model.AppLogo
import com.yapp.app.domain.repository.LogoRepository
import com.yapp.app.navigation.YappNavHost
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var motionPrefs: MotionPrefs

    @Inject
    lateinit var debugFlags: DebugFlags

    @Inject
    lateinit var logoRepository: LogoRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val reducedMotion by motionPrefs.reducedFlow.collectAsStateWithLifecycle(initialValue = false)
            val flags by debugFlags.state.collectAsStateWithLifecycle()
            val currentLogo by logoRepository.current.collectAsStateWithLifecycle(initialValue = AppLogo.Main)
            var showDebugSheet by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val baseDensity = LocalDensity.current
            val effectiveDensity = if (flags.largeFontPreview) {
                Density(density = baseDensity.density, fontScale = 1.45f)
            } else {
                baseDensity
            }

            YappTheme {
                CompositionLocalProvider(
                    LocalReducedMotion provides reducedMotion,
                    LocalDensity provides effectiveDensity,
                    LocalAppLogo provides currentLogo
                ) {
                    YappNavHost(
                        startDestination = YappRoute.Splash,
                        isOffline = flags.forceOffline,
                        onOpenDebugFlags = {
                            if (BuildConfig.DEBUG) {
                                showDebugSheet = true
                            }
                        },
                        debugDestinations = { navController, wipeController ->
                            registerDebugDestinations(
                                navController = navController,
                                wipeController = wipeController,
                                onToggleReducedMotion = { enabled ->
                                    scope.launch { motionPrefs.setInAppReduced(enabled) }
                                }
                            )
                        },
                        debugOverlay = { navController ->
                            DebugFlagsSheet(
                                visible = showDebugSheet,
                                state = flags,
                                reducedMotion = reducedMotion,
                                onDismiss = { showDebugSheet = false },
                                onToggleLoading = debugFlags::setForceLoading,
                                onToggleEmpty = debugFlags::setForceEmpty,
                                onToggleError = debugFlags::setForceError,
                                onToggleOffline = debugFlags::setForceOffline,
                                onToggleLargeFont = debugFlags::setLargeFontPreview,
                                onToggleReducedMotion = { enabled ->
                                    scope.launch { motionPrefs.setInAppReduced(enabled) }
                                },
                                onOpenMotionLab = { navController.navigate(YappRoute.MotionLab) },
                                onOpenComponentGallery = { navController.navigate(YappRoute.ComponentGallery) },
                                onResetAll = {
                                    debugFlags.resetAll()
                                    scope.launch { motionPrefs.setInAppReduced(false) }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}
