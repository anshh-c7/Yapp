package com.yapp.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yapp.app.R
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles

@Composable
fun OfflineBanner(
    modifier: Modifier = Modifier
) {
    BrutalSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = YappSpacing.ScreenHorizontal),
        shape = YappShapes.Pill,
        color = YappColors.SoftYellow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YappSpacing.Base, vertical = YappSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = stringResource(R.string.offline_banner_text),
                tint = YappColors.Ink,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.offline_banner_text),
                style = YappTextStyles.Label
            )
        }
    }
}

@Composable
fun BrutalLoadingSkeleton(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = LocalReducedMotion.current
) {
    val pulseTransition = rememberInfiniteTransition(label = "skeleton-pulse")
    val alpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "skeleton-alpha"
    )
    val effectiveAlpha = if (reducedMotion) 0.65f else alpha

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base)
            .graphicsLayer { this.alpha = effectiveAlpha },
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Lg)
    ) {
        BrutalCard(modifier = Modifier.fillMaxWidth(0.6f).height(34.dp), color = YappColors.SoftYellow) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(52.dp), color = YappColors.CardWhite) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(140.dp), color = YappColors.Orange) {}
        BrutalCard(modifier = Modifier.fillMaxWidth().height(160.dp), color = YappColors.Yellow, dashed = true) {}
    }
}

@Composable
fun BrutalEmptyState(
    title: String,
    body: String,
    actionLabel: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        contentAlignment = Alignment.Center
    ) {
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            color = YappColors.CardWhite,
            dashed = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                PhoneMascotDoodle()
                Text(text = title, style = YappTextStyles.Headline, textAlign = TextAlign.Center)
                Text(
                    text = body,
                    style = YappTextStyles.Body.copy(color = YappColors.Muted),
                    textAlign = TextAlign.Center
                )
                if (actionLabel != null) {
                    BrutalButton(
                        text = actionLabel,
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun BrutalErrorState(
    title: String,
    body: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Xl),
        contentAlignment = Alignment.Center
    ) {
        BrutalCard(
            modifier = Modifier.fillMaxWidth(),
            color = YappColors.Pink
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YappSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                Text(text = title, style = YappTextStyles.Headline)
                Text(text = body, style = YappTextStyles.Body)
                BrutalButton(
                    text = retryLabel,
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
