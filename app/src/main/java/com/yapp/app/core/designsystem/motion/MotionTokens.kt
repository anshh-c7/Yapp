package com.yapp.app.core.designsystem.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp

object MotionTokens {
    const val Micro = 120
    const val Standard = 280
    const val Emphasis = 450
    const val Hero = 700
    const val StaggerStep = 60

    val EaseOutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    fun <T> springSnappy(): SpringSpec<T> = spring(
        dampingRatio = 0.55f,
        stiffness = 900f
    )

    fun <T> springBouncy(): SpringSpec<T> = spring(
        dampingRatio = 0.5f,
        stiffness = 400f
    )

    fun <T> springGentle(): SpringSpec<T> = spring(
        dampingRatio = 0.8f,
        stiffness = 200f
    )

    fun springSnappyDp(): SpringSpec<Dp> = spring(
        dampingRatio = 0.55f,
        stiffness = 900f
    )
}
