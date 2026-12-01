package com.yapp.app.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalDialog
import com.yapp.app.core.designsystem.components.FloatingNavBar
import com.yapp.app.core.designsystem.components.YappNavTab
import com.yapp.app.core.designsystem.motion.BrutalWipeOverlay
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.WipeController
import com.yapp.app.core.designsystem.motion.rememberWipeController
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.feature.auth.OtpScreen
import com.yapp.app.feature.auth.SessionLogoutViewModel
import com.yapp.app.feature.auth.SignInScreen
import com.yapp.app.feature.home.HomeScreen
import com.yapp.app.feature.onboarding.OnboardingScreen
import com.yapp.app.feature.onboarding.SplashScreen
import com.yapp.app.feature.scenario.ScenarioEditorScreen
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
    navController: NavHostController = rememberNavController(),
    debugDestinations: NavGraphBuilder.(NavHostController, WipeController) -> Unit = { _, _ -> }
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
                                }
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
                            PlaceholderRouteScreen(title = "Activity")
                        }
                    }

                    composable<YappRoute.Settings>(
                        enterTransition = { YappTransitions.tabEnter(reducedMotion) },
                        exitTransition = { YappTransitions.tabExit(reducedMotion) }
                    ) {
                        val logoutViewModel: SessionLogoutViewModel = hiltViewModel()
                        var showLogoutDialog by remember { mutableStateOf(false) }
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                PlaceholderRouteScreen(
                                    title = "Settings",
                                    primaryAction = "Privacy" to {
                                        navController.navigate(YappRoute.Privacy)
                                    },
                                    secondaryAction = "Log out" to {
                                        showLogoutDialog = true
                                    }
                                )
                                if (showLogoutDialog) {
                                    BrutalDialog(
                                        title = "Log out of Yapp?",
                                        body = "You'll need to verify your number again to sign back in.",
                                        confirmText = "Log out",
                                        dismissText = "Stay signed in",
                                        onConfirm = {
                                            showLogoutDialog = false
                                            logoutViewModel.logout {
                                                wipeController.navigateWithWipe {
                                                    navController.navigate(YappRoute.SignIn) {
                                                        popUpTo(0) { inclusive = true }
                                                    }
                                                }
                                            }
                                        },
                                        onDismiss = { showLogoutDialog = false }
                                    )
                                }
                            }
                        }
                    }

                    composable<YappRoute.Privacy> {
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                            PlaceholderRouteScreen(
                                title = "Privacy",
                                secondaryAction = "Back" to { navController.popBackStack() }
                            )
                        }
                    }

                    debugDestinations(navController, wipeController)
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
            }
        }
    }
}

@Composable
private fun PlaceholderRouteScreen(
    title: String,
    primaryAction: Pair<String, () -> Unit>? = null,
    secondaryAction: Pair<String, () -> Unit>? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
    ) {
        Text(text = title, style = YappTextStyles.Display)
        Text(
            text = "Placeholder screen wired into YappNavHost.",
            style = YappTextStyles.Body.copy(color = YappColors.Muted)
        )
        Spacer(Modifier.height(YappSpacing.Sm))
        if (primaryAction != null) {
            BrutalButton(
                text = primaryAction.first,
                onClick = primaryAction.second,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (secondaryAction != null) {
            BrutalButton(
                text = secondaryAction.first,
                onClick = secondaryAction.second,
                variant = BrutalButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
