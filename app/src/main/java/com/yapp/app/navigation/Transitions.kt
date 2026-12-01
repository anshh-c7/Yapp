package com.yapp.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.graphics.TransformOrigin
import com.yapp.app.core.designsystem.motion.MotionTokens

object YappTransitions {
    fun slapInEnter(reducedMotion: Boolean): EnterTransition {
        if (reducedMotion) return fadeIn(tween(MotionTokens.Micro))
        return slideInHorizontally(
            animationSpec = MotionTokens.springBouncy(),
            initialOffsetX = { fullWidth -> fullWidth }
        ) + scaleIn(
            animationSpec = MotionTokens.springBouncy(),
            initialScale = 0.96f,
            transformOrigin = TransformOrigin(0.5f, 0.5f)
        ) + fadeIn(tween(MotionTokens.Standard))
    }

    fun slapInExit(reducedMotion: Boolean): ExitTransition {
        if (reducedMotion) return fadeOut(tween(MotionTokens.Micro))
        return slideOutHorizontally(
            animationSpec = tween(MotionTokens.Emphasis),
            targetOffsetX = { fullWidth -> -(fullWidth * 0.15f).toInt() }
        ) + fadeOut(
            animationSpec = tween(MotionTokens.Emphasis),
            targetAlpha = 0.85f
        )
    }

    fun slapOutPopEnter(reducedMotion: Boolean): EnterTransition {
        if (reducedMotion) return fadeIn(tween(MotionTokens.Micro))
        return slideInHorizontally(
            animationSpec = tween(MotionTokens.Standard),
            initialOffsetX = { fullWidth -> -(fullWidth * 0.15f).toInt() }
        ) + fadeIn(tween(MotionTokens.Standard))
    }

    fun slapOutPopExit(reducedMotion: Boolean): ExitTransition {
        if (reducedMotion) return fadeOut(tween(MotionTokens.Micro))
        return slideOutHorizontally(
            animationSpec = tween(MotionTokens.Standard),
            targetOffsetX = { fullWidth -> fullWidth }
        ) + scaleOut(
            animationSpec = tween(MotionTokens.Standard),
            targetScale = 0.96f
        ) + fadeOut(tween(MotionTokens.Standard))
    }

    fun tabEnter(reducedMotion: Boolean): EnterTransition =
        fadeIn(tween(if (reducedMotion) MotionTokens.Micro else MotionTokens.Standard))

    fun tabExit(reducedMotion: Boolean): ExitTransition =
        fadeOut(tween(if (reducedMotion) MotionTokens.Micro else MotionTokens.Standard))
}
