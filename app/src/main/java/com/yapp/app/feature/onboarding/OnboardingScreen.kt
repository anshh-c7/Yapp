package com.yapp.app.feature.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.doodles.AsteriskDoodle
import com.yapp.app.core.designsystem.doodles.OnboardingCharacterDoodle
import com.yapp.app.core.designsystem.doodles.PhoneMascotDoodle
import com.yapp.app.core.designsystem.doodles.SparkleDoodle
import com.yapp.app.core.designsystem.doodles.SpeechBubbleDoodle
import com.yapp.app.core.designsystem.doodles.SquiggleDoodle
import com.yapp.app.core.designsystem.doodles.StarDoodle
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val titleRes: Int,
    val cardColor: Color,
    val characterVariant: Int
)

private val Slides = listOf(
    OnboardingSlide(R.string.onboarding_slide_1_title, YappColors.Orange, 0),
    OnboardingSlide(R.string.onboarding_slide_2_title, YappColors.Yellow, 1),
    OnboardingSlide(R.string.onboarding_slide_3_title, YappColors.Lavender, 0)
)

@Composable
fun OnboardingScreen(
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val reducedMotion = LocalReducedMotion.current
    OnboardingContent(
        reducedMotion = reducedMotion,
        onSignIn = {
            viewModel.markOnboardingSeen(onSignIn)
        },
        modifier = modifier
    )
}

@Composable
fun OnboardingContent(
    reducedMotion: Boolean,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { Slides.size })
    val scope = rememberCoroutineScope()
    val buttonBounce = remember { Animatable(1f) }

    LaunchedEffect(pagerState.settledPage, reducedMotion) {
        if (pagerState.settledPage == Slides.lastIndex && !reducedMotion) {
            buttonBounce.snapTo(1f)
            buttonBounce.animateTo(1.06f, tween(110))
            buttonBounce.animateTo(1f, MotionTokens.springBouncy())
        }
    }

    val idleTransition = rememberInfiniteTransition(label = "onboarding-idle")
    val bobOffset by idleTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val stickerRot by idleTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sticker-rot"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .padding(vertical = YappSpacing.Xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val slide = Slides[page]
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = YappSpacing.ScreenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Illustration card with parallax (0.6x) & tilt as it leaves
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Floating stickers (0.3x parallax + idle bob)
                    if (!reducedMotion) {
                        AsteriskDoodle(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 8.dp)
                                .graphicsLayer {
                                    translationX = pageOffset * 40f
                                    translationY = bobOffset.dp.toPx()
                                    rotationZ = stickerRot
                                }
                        )
                        StarDoodle(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 16.dp, top = 16.dp)
                                .graphicsLayer {
                                    translationX = pageOffset * 40f
                                    translationY = (-bobOffset).dp.toPx()
                                    rotationZ = -stickerRot
                                }
                        )
                        SquiggleDoodle(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 18.dp, bottom = 10.dp)
                                .graphicsLayer {
                                    translationX = pageOffset * 35f
                                    translationY = (-bobOffset * 0.6f).dp.toPx()
                                }
                        )
                        SparkleDoodle(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 18.dp, bottom = 12.dp)
                                .graphicsLayer {
                                    translationX = pageOffset * 35f
                                    translationY = (bobOffset * 0.6f).dp.toPx()
                                }
                        )
                    }

                    BrutalCard(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(210.dp)
                            .graphicsLayer {
                                if (!reducedMotion) {
                                    translationX = pageOffset * 80f
                                    rotationZ = -pageOffset * 5f
                                }
                            },
                        color = slide.cardColor,
                        shadowOffset = YappSpacing.HeroShadowOffset
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Base),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (page == 0) {
                                    PhoneMascotDoodle()
                                    SpeechBubbleDoodle()
                                } else {
                                    OnboardingCharacterDoodle(variant = slide.characterVariant)
                                    SpeechBubbleDoodle(
                                        color = if (page == 1) YappColors.Lime else YappColors.Yellow
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(YappSpacing.Xl))

                // Headline (1.0x parallax)
                Text(
                    text = stringResource(slide.titleRes),
                    style = YappTextStyles.Display,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        if (!reducedMotion) {
                            translationX = pageOffset * 130f
                        }
                    }
                )
                Spacer(Modifier.height(YappSpacing.Md))
                Text(
                    text = stringResource(R.string.onboarding_subtitle),
                    style = YappTextStyles.Body.copy(color = YappColors.Muted),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = YappSpacing.Base)
                )
            }
        }

        // Stretching page dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(Slides.size) { index ->
                val isSelected = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (isSelected) 28.dp else 10.dp,
                    animationSpec = if (reducedMotion) tween(MotionTokens.Micro) else MotionTokens.springSnappyDp(),
                    label = "dot-width-$index"
                )
                Box(
                    modifier = Modifier
                        .height(10.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (isSelected) YappColors.Yellow else YappColors.Cream, CircleShape)
                        .border(2.dp, YappColors.Ink, CircleShape)
                )
            }
        }

        Spacer(Modifier.height(YappSpacing.Xl))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YappSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
        ) {
            if (pagerState.currentPage < Slides.lastIndex) {
                BrutalButton(
                    text = stringResource(R.string.onboarding_next),
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalButton(
                    text = stringResource(R.string.onboarding_sign_in),
                    onClick = onSignIn,
                    variant = BrutalButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                BrutalButton(
                    text = stringResource(R.string.onboarding_sign_in),
                    onClick = onSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = buttonBounce.value
                            scaleY = buttonBounce.value
                        }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreview() {
    YappTheme {
        OnboardingContent(
            reducedMotion = true,
            onSignIn = {}
        )
    }
}
