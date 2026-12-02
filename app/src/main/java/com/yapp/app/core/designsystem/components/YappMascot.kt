package com.yapp.app.core.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.domain.model.AppLogo

val LocalAppLogo = compositionLocalOf { AppLogo.Main }

@Composable
fun YappMascot(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    logo: AppLogo = LocalAppLogo.current
) {
    val reducedMotion = LocalReducedMotion.current

    AnimatedContent(
        targetState = logo,
        modifier = modifier.size(size),
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(tween(MotionTokens.Micro)) togetherWith fadeOut(tween(MotionTokens.Micro))
            } else {
                (scaleIn(MotionTokens.springBouncy(), initialScale = 0.6f) + fadeIn(tween(MotionTokens.Micro))) togetherWith
                    (scaleOut(tween(MotionTokens.Micro), targetScale = 0.6f) + fadeOut(tween(MotionTokens.Micro)))
            }
        },
        label = "yapp-mascot-flip"
    ) { currentLogo ->
        Image(
            painter = painterResource(currentLogo.image),
            contentDescription = "${currentLogo.displayName} mascot",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    }
}
