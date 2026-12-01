package com.yapp.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.yapp.app.domain.model.ScenarioType

fun ScenarioType.accentColor(): Color = when (this) {
    ScenarioType.Busy -> YappColors.Lavender
    ScenarioType.NoAnswer -> YappColors.SoftYellow
    ScenarioType.Unreachable -> YappColors.Lime
}
