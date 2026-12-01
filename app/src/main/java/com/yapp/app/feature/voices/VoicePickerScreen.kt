package com.yapp.app.feature.voices

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.app.R
import com.yapp.app.core.designsystem.components.BrutalButton
import com.yapp.app.core.designsystem.components.BrutalButtonVariant
import com.yapp.app.core.designsystem.components.BrutalCard
import com.yapp.app.core.designsystem.components.BrutalChip
import com.yapp.app.core.designsystem.components.WaveformBars
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.MotionTokens
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.core.util.YappTtsPlayer
import com.yapp.app.data.fake.FakeVoiceRepository
import com.yapp.app.domain.model.Voice
import kotlinx.coroutines.delay

@Composable
fun VoicePickerScreen(
    onVoiceChosen: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VoicePickerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ttsPlayer = remember { YappTtsPlayer(context) }

    DisposableEffect(Unit) {
        onDispose { ttsPlayer.release() }
    }

    LaunchedEffect(uiState.playingVoiceId) {
        val activeId = uiState.playingVoiceId
        if (activeId != null) {
            val line = uiState.voices.firstOrNull { it.id == activeId }?.sampleLine.orEmpty()
            ttsPlayer.speak(line) {
                viewModel.stopPlaying()
            }
            delay(3000L)
            viewModel.stopPlaying()
        } else {
            ttsPlayer.stop()
        }
    }

    VoicePickerContent(
        uiState = uiState,
        onTogglePlay = viewModel::togglePlay,
        onChooseVoice = { voiceId ->
            ttsPlayer.stop()
            onVoiceChosen(voiceId)
        },
        onBack = {
            ttsPlayer.stop()
            onBack()
        },
        modifier = modifier
    )
}

@Composable
fun VoicePickerContent(
    uiState: VoicePickerUiState,
    onTogglePlay: (String) -> Unit,
    onChooseVoice: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
        verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
    ) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.voices_title), style = YappTextStyles.Display)
                Text(
                    text = stringResource(R.string.voices_subtitle),
                    style = YappTextStyles.Body.copy(color = YappColors.Muted)
                )
            }
        }

        uiState.voices.forEachIndexed { index, voice ->
            VoiceCard(
                voice = voice,
                isSelected = voice.id == uiState.selectedVoiceId,
                isPlaying = voice.id == uiState.playingVoiceId,
                reducedMotion = reducedMotion,
                onTogglePlay = { onTogglePlay(voice.id) },
                onChoose = { onChooseVoice(voice.id) },
                modifier = Modifier.staggeredEntrance(index = index, reducedMotion = reducedMotion)
            )
        }

        Spacer(Modifier.height(YappSpacing.Lg))
    }
}

@Composable
private fun VoiceCard(
    voice: Voice,
    isSelected: Boolean,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    onTogglePlay: () -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liftY by animateDpAsState(
        targetValue = if (isPlaying && !reducedMotion) (-4).dp else 0.dp,
        animationSpec = MotionTokens.springSnappyDp(),
        label = "voice-lift"
    )
    val shadowOffset = if (isPlaying) YappSpacing.HeroShadowOffset else YappSpacing.ShadowOffset

    BrutalCard(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = liftY),
        color = if (isSelected) YappColors.SoftYellow else YappColors.CardWhite,
        shadowOffset = shadowOffset
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = voice.name, style = YappTextStyles.Title)
                    Text(
                        text = voice.description,
                        style = YappTextStyles.Body.copy(color = YappColors.Muted)
                    )
                }
                if (isSelected) {
                    BrutalChip(
                        label = stringResource(R.string.voices_in_use),
                        selected = true,
                        onClick = {},
                        reducedMotion = reducedMotion
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.defaultMinSize(
                        minWidth = YappSpacing.MinTouchTarget,
                        minHeight = YappSpacing.MinTouchTarget
                    )
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = YappColors.Ink
                    )
                }
                WaveformBars(
                    playing = isPlaying,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.weight(1f)
                )
            }

            BrutalButton(
                text = stringResource(R.string.voices_use_this),
                onClick = onChoose,
                variant = if (isSelected) BrutalButtonVariant.Secondary else BrutalButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VoicePickerPreview() {
    YappTheme {
        VoicePickerContent(
            uiState = VoicePickerUiState(
                voices = FakeVoiceRepository.englishVoices,
                selectedVoiceId = "voice_en_1",
                playingVoiceId = "voice_en_2"
            ),
            onTogglePlay = {},
            onChooseVoice = {},
            onBack = {}
        )
    }
}
