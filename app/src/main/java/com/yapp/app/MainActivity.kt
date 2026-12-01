package com.yapp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionPrefs
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.debug.registerDebugDestinations
import com.yapp.app.navigation.YappNavHost
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var motionPrefs: MotionPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val reducedMotion by motionPrefs.reducedFlow.collectAsStateWithLifecycle(initialValue = false)
            val scope = rememberCoroutineScope()

            YappTheme {
                CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                    YappNavHost(
                        startDestination = if (BuildConfig.DEBUG) YappRoute.MotionLab else YappRoute.Home,
                        debugDestinations = { navController, wipeController ->
                            registerDebugDestinations(
                                navController = navController,
                                wipeController = wipeController,
                                onToggleReducedMotion = { enabled ->
                                    scope.launch { motionPrefs.setInAppReduced(enabled) }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}
