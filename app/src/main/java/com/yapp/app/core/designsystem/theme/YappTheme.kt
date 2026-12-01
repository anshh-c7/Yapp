package com.yapp.app.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val YappColorScheme = lightColorScheme(
    primary = YappColors.Orange,
    onPrimary = YappColors.Ink,
    secondary = YappColors.Yellow,
    onSecondary = YappColors.Ink,
    background = YappColors.Cream,
    onBackground = YappColors.Ink,
    surface = YappColors.CardWhite,
    onSurface = YappColors.Ink,
    error = YappColors.Danger,
    onError = YappColors.CardWhite
)

@Composable
fun YappTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = YappColorScheme,
        typography = YappMaterialTypography,
        content = content
    )
}
