package com.yapp.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.yapp.app.core.designsystem.theme.YappColors
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class DesignSystemTokensTest {
    private fun contrastRatio(fg: Color, bg: Color): Float {
        val l1 = fg.luminance()
        val l2 = bg.luminance()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    @Test
    fun inkAndMutedPassWcagAaOnCream() {
        assertTrue(
            "Ink on Cream must be >= 4.5:1",
            contrastRatio(YappColors.Ink, YappColors.Cream) >= 4.5f
        )
        assertTrue(
            "Muted on Cream must be >= 4.5:1",
            contrastRatio(YappColors.Muted, YappColors.Cream) >= 4.5f
        )
    }

    @Test
    fun buttonTextPassesWcagAaOnFills() {
        assertTrue(
            "Ink on Orange must be >= 4.5:1",
            contrastRatio(YappColors.Ink, YappColors.Orange) >= 4.5f
        )
        assertTrue(
            "White on Danger must pass WCAG AA large bold text (>= 3.0:1)",
            contrastRatio(YappColors.CardWhite, YappColors.Danger) >= 3.0f
        )
        assertTrue(
            "Ink on Yellow must be >= 4.5:1",
            contrastRatio(YappColors.Ink, YappColors.Yellow) >= 4.5f
        )
        assertTrue(
            "Ink on Lime must be >= 4.5:1",
            contrastRatio(YappColors.Ink, YappColors.Lime) >= 4.5f
        )
    }
}
