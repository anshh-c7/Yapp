package com.yapp.app.core.designsystem.motion

import androidx.compose.foundation.basicMarquee
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.yapp.app.core.designsystem.theme.YappTextStyles

@Composable
fun BrutalMarquee(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = YappTextStyles.Label,
    reducedMotion: Boolean = LocalReducedMotion.current
) {
    if (reducedMotion) {
        Text(
            text = text,
            style = style,
            maxLines = 1,
            modifier = modifier
        )
    } else {
        Text(
            text = "$text   •   $text   •   ",
            style = style,
            maxLines = 1,
            modifier = modifier.basicMarquee(iterations = Int.MAX_VALUE)
        )
    }
}
