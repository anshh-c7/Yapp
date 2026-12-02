package com.yapp.app.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yapp.app.core.designsystem.components.FloatingNavBar
import com.yapp.app.core.designsystem.components.OfflineBanner
import com.yapp.app.core.designsystem.components.YappNavTab
import com.yapp.app.core.designsystem.motion.BrutalWipeOverlay
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.WipeController
import com.yapp.app.core.designsystem.motion.rememberWipeController
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.feature.activity.ActivityScreen
import com.yapp.app.feature.auth.OtpScreen
import com.yapp.app.feature.auth.SignInScreen
import com.yapp.app.feature.home.HomeScreen
import com.yapp.app.feature.logos.LogoPickerScreen
import com.yapp.app.feature.onboarding.OnboardingScreen
import com.yapp.app.feature.onboarding.SplashScreen
import com.yapp.app.feature.scenario.ScenarioEditorScreen
import com.yapp.app.feature.settings.PrivacyScreen
import com.yapp.app.feature.settings.SettingsScreen
import com.yapp.app.feature.setup.SetupScreen
import com.yapp.app.feature.status.StatusScreen
import com.yapp.app.feature.testcall.TestCallScreen
import com.yapp.app.feature.voices.VoicePickerScreen

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

val LocalWipeController = compositionLocalOf<WipeController?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun YappNavHost(
    modifier: Modifier = Modifier,
    startDestination: YappRoute = YappRoute.Home,
    isOffline: Boolean = false,
    onOpenDebugFlags: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    debugDestinations: NavGraphBuilder.(NavHostController, WipeController) -> Unit = { _, _ -> },
    debugOverlay: @Composable (NavHostController) -> Unit = {}
) {
    val reducedMotion = LocalReducedMotion.current
    val wipeController = rememberWipeController(reducedMotion = reducedMotion)
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val currentTab = when {
        currentDest?.hasRoute<YappRoute.Home>() == true -> YappNavTab.Home
        currentDest?.hasRoute<YappRoute.Activity>() == true -> YappNavTab.Activity
        currentDest?.hasRoute<YappRoute.Settings>() == true -> YappNavTab.Settings
        else -> null
    }

    SharedTransitionLayout(modifier = modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalWipeController provides wipeController
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(YappColors.Cream)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    enterTransition = { YappTransitions.slapInEnter(reducedMotion) },
                    exitTransition = { YappTransitions.slapInExit(reducedMotion) },
                    popEnterTransition = { YappTransitions.slapOutPopEnter(reducedMotion) },
                    popExitTransition = { YappTransitions.slapOutPopExit(reducedMotion) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable<YappRoute.Splash> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            SplashScreen(
                                onNavigate = { destination ->
                                    navController.navigate(destination) {
                                        popUpTo<YappRoute.Splash> { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    composable<YappRoute.Onboarding> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            OnboardingScreen(
                                onSignIn = {
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.SignIn) {
                                            popUpTo<YappRoute.Onboarding> { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    composable<YappRoute.SignIn> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            SignInScreen(
                                onOtpSent = { phone ->
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.Otp(phone))
                                    }
                                }
                            )
                        }
                    }

                    composable<YappRoute.Otp> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            OtpScreen(
                                onVerified = {
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.Home) {
                                            popUpTo<YappRoute.SignIn> { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    composable<YappRoute.Home>(
                        enterTransition = { YappTransitions.tabEnter(reducedMotion) },
                        exitTransition = { YappTransitions.tabExit(reducedMotion) }
                    ) {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            HomeScreen(
                                onOpenScenario = { scenarioType ->
                                    navController.navigate(YappRoute.Scenario(scenarioType.routeArg))
                                },
                                onOpenTestCall = {
                                    navController.navigate(YappRoute.TestCall)
                                },
                                onOpenStatus = {
                                    navController.navigate(YappRoute.Status)
                                },
                                onOpenLogoPicker = {
                                    navController.navigate(YappRoute.LogoPicker)
                                },
                                onOpenSettings = {
                                    navController.navigate(YappRoute.Settings) {
                                        popUpTo<YappRoute.Home> { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenDebugFlags = onOpenDebugFlags
                            )
                        }
                    }

                    composable<YappRoute.Scenario> { entry ->
                        val selectedVoiceId by entry.savedStateHandle
                            .getStateFlow<String?>("selected_voice_id", null)
                            .collectAsStateWithLifecycle()
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            ScenarioEditorScreen(
                                selectedVoiceId = selectedVoiceId,
                                onChooseVoice = { type, _ ->
                                    navController.navigate(YappRoute.Voices(type.routeArg))
                                },
                                onSaved = {
                                    navController.popBackStack(YappRoute.Home, inclusive = false)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<YappRoute.Voices> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            VoicePickerScreen(
                                onVoiceChosen = { voiceId ->
                                    navController.previousBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("selected_voice_id", voiceId)
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<YappRoute.Setup> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            SetupScreen(
                                onFinished = {
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.TestCall) {
                                            popUpTo<YappRoute.Setup> { inclusive = true }
                                        }
                                    }
                                },
                                onNotNow = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<YappRoute.TestCall> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            TestCallScreen(
                                onOpenStatus = {
                                    navController.navigate(YappRoute.Status)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<YappRoute.Status> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            StatusScreen(
                                onRunSetup = {
                                    navController.navigate(YappRoute.Setup)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable<YappRoute.Activity>(
                        enterTransition = { YappTransitions.tabEnter(reducedMotion) },
                        exitTransition = { YappTransitions.tabExit(reducedMotion) }
                    ) {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            ActivityScreen(
                                onWriteMessage = {
                                    navController.navigate(YappRoute.Scenario(ScenarioType.Busy.routeArg))
                                }
                            )
                        }
                    }

                    composable<YappRoute.Settings>(
                        enterTransition = { YappTransitions.tabEnter(reducedMotion) },
                        exitTransition = { YappTransitions.tabExit(reducedMotion) }
                    ) {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            SettingsScreen(
                                onOpenStatus = { navController.navigate(YappRoute.Status) },
                                onOpenPrivacy = { navController.navigate(YappRoute.Privacy) },
                                onOpenLogoPicker = { navController.navigate(YappRoute.LogoPicker) },
                                onLoggedOut = {
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.SignIn) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                },
                                onAccountDeleted = {
                                    wipeController.navigateWithWipe {
                                        navController.navigate(YappRoute.Onboarding) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    composable<YappRoute.Privacy> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            PrivacyScreen(onBack = { navController.popBackStack() })
                        }
                    }

                    composable<YappRoute.LogoPicker> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            LogoPickerScreen(onBack = { navController.popBackStack() })
                        }
                    }

                    debugDestinations(navController, wipeController)
                }

                if (isOffline) {
                    OfflineBanner(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .safeDrawingPadding()
                            .padding(top = YappSpacing.Xs)
                    )
                }

                if (currentTab != null) {
                    FloatingNavBar(
                        selectedTab = currentTab,
                        onTabSelected = { tab ->
                            val target: YappRoute = when (tab) {
                                YappNavTab.Home -> YappRoute.Home
                                YappNavTab.Activity -> YappRoute.Activity
                                YappNavTab.Settings -> YappRoute.Settings
                            }
                            navController.navigate(target) {
                                popUpTo<YappRoute.Home> { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = YappSpacing.Base)
                    )
                }

                BrutalWipeOverlay(controller = wipeController)
                debugOverlay(navController)
            }
        }
    }
}
