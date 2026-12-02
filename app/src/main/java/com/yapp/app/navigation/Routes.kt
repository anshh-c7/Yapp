package com.yapp.app.navigation

import kotlinx.serialization.Serializable

sealed interface YappRoute {
    @Serializable
    data object Splash : YappRoute

    @Serializable
    data object Onboarding : YappRoute

    @Serializable
    data object SignIn : YappRoute

    @Serializable
    data class Otp(val phone: String = "") : YappRoute

    @Serializable
    data object Home : YappRoute

    @Serializable
    data class Scenario(val type: String) : YappRoute

    @Serializable
    data class Voices(val type: String) : YappRoute

    @Serializable
    data object Setup : YappRoute

    @Serializable
    data object TestCall : YappRoute

    @Serializable
    data object Status : YappRoute

    @Serializable
    data object Activity : YappRoute

    @Serializable
    data object Settings : YappRoute

    @Serializable
    data object Privacy : YappRoute

    @Serializable
    data object LogoPicker : YappRoute

    @Serializable
    data object MotionLab : YappRoute

    @Serializable
    data object ComponentGallery : YappRoute
}
