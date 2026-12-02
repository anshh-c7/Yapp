package com.yapp.app.feature.logos

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalSurface
import com.yapp.app.core.designsystem.components.BrutalToast
import com.yapp.app.core.designsystem.components.BrutalToastType
import com.yapp.app.core.designsystem.motion.ConfettiBurst
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.brutalShake
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.domain.model.AppLogo
import com.yapp.app.navigation.LocalNavAnimatedVisibilityScope
import com.yapp.app.navigation.LocalSharedTransitionScope

@Composable
fun LogoPickerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogoPickerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val updatedToast = stringResource(R.string.logo_picker_toast_updated)
    val errorToast = stringResource(R.string.logo_picker_toast_error)

    LogoPickerContent(
        uiState = uiState,
        onLogoTapped = { logo ->
            viewModel.onLogoTapped(
                logo = logo,
                updatedToast = updatedToast,
                errorToast = errorToast
            )
        },
        onDismissToast = viewModel::dismissToast,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun LogoPickerContent(
    uiState: LogoPickerUiState,
    onLogoTapped: (AppLogo) -> Unit,
    onDismissToast: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = YappSpacing.ScreenHorizontal)
        ) {
            Spacer(Modifier.height(YappSpacing.Base))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(
                        minWidth = YappSpacing.MinTouchTarget,
                        minHeight = YappSpacing.MinTouchTarget
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.scenario_back),
                        tint = YappColors.Ink
                    )
                }
                Text(
                    text = stringResource(R.string.logo_picker_title),
                    style = YappTextStyles.Display
                )
            }

            Spacer(Modifier.height(YappSpacing.Base))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = YappSpacing.Xl),
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Md),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = uiState.logos,
                    key = { _, item -> item.id }
                ) { index, logo ->
                    val isSelected = logo.id == uiState.selectedLogoId
                    val isJustSelected = logo.id == uiState.justSelectedId
                    val isDimmed = uiState.dimOthers && !isSelected

                    LogoGridCard(
                        logo = logo,
                        isSelected = isSelected,
                        confettiTrigger = if (isJustSelected) uiState.confettiTrigger else 0,
                        shakeTrigger = if (uiState.shakeLogoId == logo.id) uiState.shakeTrigger else 0,
                        isDimmed = isDimmed,
                        reducedMotion = reducedMotion,
                        onClick = { onLogoTapped(logo) },
                        modifier = Modifier.staggeredEntrance(
                            index = index,
                            reducedMotion = reducedMotion
                        )
                    )
                }
            }
        }

        BrutalToast(
            visible = uiState.toastMessage != null,
            message = uiState.toastMessage.orEmpty(),
            type = if (uiState.isToastError) BrutalToastType.Error else BrutalToastType.Success,
            onDismiss = onDismissToast,
            reducedMotion = reducedMotion,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = YappSpacing.Sm)
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun LogoGridCard(
    logo: AppLogo,
    isSelected: Boolean,
    confettiTrigger: Int,
    shakeTrigger: Int,
    isDimmed: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val popScale = remember { Animatable(1f) }

    LaunchedEffect(confettiTrigger) {
        if (confettiTrigger > 0 && !reducedMotion) {
            popScale.snapTo(1f)
            popScale.animateTo(1.08f, tween(MotionTokens.Micro / 2))
            popScale.animateTo(1f, MotionTokens.springBouncy())
        }
    }

    val cardAlpha by animateFloatAsState(
        targetValue = if (isDimmed && !reducedMotion) 0.85f else 1f,
        animationSpec = tween(200),
        label = "logo-dim"
    )

    val cd = if (isSelected) {
        "${logo.displayName} logo, selected"
    } else {
        "${logo.displayName} logo"
    }

    val sharedScope = LocalSharedTransitionScope.current
    val visScope = LocalNavAnimatedVisibilityScope.current
    val sharedAvatarModifier = if (isSelected && sharedScope != null && visScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "yapp-logo-avatar"),
                animatedVisibilityScope = visScope
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .brutalShake(trigger = shakeTrigger, reducedMotion = reducedMotion)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                alpha = cardAlpha
            }
    ) {
        BrutalSurface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                .semantics(mergeDescendants = true) {
                    contentDescription = cd
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = onClick
                ),
            shape = YappShapes.Card,
            color = if (isSelected) YappColors.Yellow else YappColors.CardWhite,
            shadowOffset = if (isSelected) YappSpacing.HeroShadowOffset else YappSpacing.ShadowOffset,
            pressed = isPressed
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = YappSpacing.Sm, vertical = YappSpacing.Md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(logo.image),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = sharedAvatarModifier
                            .size(64.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .border(2.dp, YappColors.Ink, CircleShape)
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = YappColors.Ink,
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.TopEnd)
                        )
                    }
                }

                Text(
                    text = logo.displayName,
                    style = YappTextStyles.Title,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = logo.tagline,
                    style = YappTextStyles.Label.copy(color = YappColors.Muted),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(32.dp)
                )

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .background(YappColors.Lime, CircleShape)
                            .border(1.5.dp, YappColors.Ink, CircleShape)
                            .padding(horizontal = YappSpacing.Sm, vertical = 2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.logo_picker_in_use),
                            style = YappTextStyles.Label,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        ConfettiBurst(
            trigger = confettiTrigger,
            particleCount = 20,
            reducedMotion = reducedMotion,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LogoPickerPreview() {
    YappTheme {
        LogoPickerContent(
            uiState = LogoPickerUiState(),
            onLogoTapped = {},
            onDismissToast = {},
            onBack = {}
        )
    }
}
