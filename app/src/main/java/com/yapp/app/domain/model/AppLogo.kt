package com.yapp.app.domain.model

import androidx.annotation.DrawableRes
import com.yapp.app.R

data class AppLogo(
    val id: String,
    val displayName: String,
    val tagline: String,
    @param:DrawableRes val image: Int,
    val aliasName: String
) {
    companion object {
        val Main = AppLogo(
            id = "main",
            displayName = "Ringo",
            tagline = "Always on the line",
            image = R.drawable.logo_main,
            aliasName = "com.yapp.app.LogoMain"
        )

        val all: List<AppLogo> = listOf(
            Main,
            AppLogo("jazz", "Jazz", "Smooth talker", R.drawable.logo_jazz, "com.yapp.app.LogoJazz"),
            AppLogo("jhumki", "Jhumki", "Swings by every call", R.drawable.logo_jhumki, "com.yapp.app.LogoJhumki"),
            AppLogo("lilac", "Lilac", "Calm, cool, connected", R.drawable.logo_lilac, "com.yapp.app.LogoLilac"),
            AppLogo("kiwi", "Kiwi", "Fresh news only", R.drawable.logo_kiwi, "com.yapp.app.LogoKiwi"),
            AppLogo("tango", "Tango", "Ready to talk", R.drawable.logo_tango, "com.yapp.app.LogoTango"),
            AppLogo("pixel", "Pixel", "Sharp and sassy", R.drawable.logo_pixel, "com.yapp.app.LogoPixel"),
            AppLogo("indigo", "Indigo", "Keeps it real", R.drawable.logo_indigo, "com.yapp.app.LogoIndigo"),
            AppLogo("echo", "Echo", "Loud and clear", R.drawable.logo_echo, "com.yapp.app.LogoEcho")
        )

        fun byId(id: String?): AppLogo = all.firstOrNull { it.id == id } ?: Main
    }
}
