package com.yapp.app.feature.scenario

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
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
import com.yapp.app.core.designsystem.components.BrutalSurface
import com.yapp.app.core.designsystem.components.BrutalTextField
import com.yapp.app.core.designsystem.components.BrutalToast
import com.yapp.app.core.designsystem.components.BrutalToastType
import com.yapp.app.core.designsystem.components.WaveformBars
import com.yapp.app.core.designsystem.motion.ConfettiBurst
import com.yapp.app.core.designsystem.motion.LocalReducedMotion
import com.yapp.app.core.designsystem.motion.staggeredEntrance
import com.yapp.app.core.designsystem.theme.YappColors
import com.yapp.app.core.designsystem.theme.YappShapes
import com.yapp.app.core.designsystem.theme.YappSpacing
import com.yapp.app.core.designsystem.theme.YappTextStyles
import com.yapp.app.core.designsystem.theme.YappTheme
import com.yapp.app.core.designsystem.theme.accentColor
import com.yapp.app.core.util.YappTtsPlayer
import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.navigation.LocalNavAnimatedVisibilityScope
import com.yapp.app.navigation.LocalSharedTransitionScope
import kotlinx.coroutines.delay

@Composable
fun ScenarioEditorScreen(
    selectedVoiceId: String?,
    onChooseVoice: (ScenarioType, Language) -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScenarioEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ttsPlayer = remember { YappTtsPlayer(context) }

    DisposableEffect(Unit) {
        onDispose { ttsPlayer.release() }
    }

    LaunchedEffect(selectedVoiceId) {
        if (selectedVoiceId != null) {
            viewModel.onVoiceSelected(selectedVoiceId)
        }
    }

    LaunchedEffect(uiState.isPreviewPlaying) {
        if (uiState.isPreviewPlaying) {
            ttsPlayer.speak(uiState.text) {
                viewModel.setPreviewPlaying(false)
            }
            delay(2800L)
            viewModel.setPreviewPlaying(false)
        } else {
            ttsPlayer.stop()
        }
    }

    val emptyErr = stringResource(R.string.scenario_error_empty)
    val tooLongErr = stringResource(R.string.scenario_error_too_long)
    val rejectedErr = stringResource(R.string.scenario_error_rejected)

    ScenarioEditorContent(
        uiState = uiState,
        onBack = onBack,
        onTextChange = viewModel::onTextChange,
        onLanguageSelected = viewModel::onLanguageSelected,
        onTemplateSelected = viewModel::onTemplateSelected,
        onChooseVoice = { onChooseVoice(uiState.type, uiState.language) },
        onTogglePreview = { viewModel.setPreviewPlaying(!uiState.isPreviewPlaying) },
        onSave = { viewModel.save(emptyErr, tooLongErr, rejectedErr, onSaved = onSaved) },
        onDismissToast = viewModel::dismissToast,
        modifier = modifier
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ScenarioEditorContent(
    uiState: ScenarioEditorUiState,
    onBack: () -> Unit,
    onTextChange: (String) -> Unit,
    onLanguageSelected: (Language) -> Unit,
    onTemplateSelected: (String) -> Unit,
    onChooseVoice: () -> Unit,
    onTogglePreview: () -> Unit,
    onSave: () -> Unit,
    onDismissToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val sharedScope = LocalSharedTransitionScope.current
    val visScope = LocalNavAnimatedVisibilityScope.current
    val sharedModifier = if (sharedScope != null && visScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(
                    key = "scenario-${uiState.type.routeArg}"
                ),
                animatedVisibilityScope = visScope
            )
        }
    } else {
        Modifier
    }

    val headerTitle = when (uiState.type) {
        ScenarioType.Busy -> stringResource(R.string.scenario_busy_title)
        ScenarioType.NoAnswer -> stringResource(R.string.scenario_no_answer_title)
        ScenarioType.Unreachable -> stringResource(R.string.scenario_unreachable_title)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(YappColors.Cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YappSpacing.ScreenHorizontal, vertical = YappSpacing.Base),
            verticalArrangement = Arrangement.spacedBy(YappSpacing.Base)
        ) {
            // Shared-element header card
            BrutalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(sharedModifier),
                color = uiState.type.accentColor(),
                shadowOffset = YappSpacing.HeroShadowOffset
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = YappSpacing.Sm, vertical = YappSpacing.Md),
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
                        text = headerTitle,
                        style = YappTextStyles.Headline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Text field with live counter
            BrutalTextField(
                value = uiState.text,
                onValueChange = onTextChange,
                label = stringResource(R.string.scenario_field_label),
                placeholder = stringResource(R.string.scenario_field_placeholder),
                maxLength = ScenarioEditorViewModel.MAX_LENGTH,
                errorText = uiState.errorText,
                shakeTrigger = uiState.shakeTrigger,
                minLines = 3,
                maxLines = 5,
                reducedMotion = reducedMotion,
                modifier = Modifier.staggeredEntrance(index = 0, reducedMotion = reducedMotion)
            )

            // Language chips
            Column(
                modifier = Modifier.staggeredEntrance(index = 1, reducedMotion = reducedMotion),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(
                    text = stringResource(R.string.scenario_language_label),
                    style = YappTextStyles.Label
                )
                Row(horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)) {
                    Language.entries.forEach { lang ->
                        BrutalChip(
                            label = lang.label,
                            selected = uiState.language == lang,
                            onClick = { onLanguageSelected(lang) },
                            reducedMotion = reducedMotion
                        )
                    }
                }
            }

            // Template chips (3 per scenario)
            Column(
                modifier = Modifier.staggeredEntrance(index = 2, reducedMotion = reducedMotion),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.Xs)
            ) {
                Text(
                    text = stringResource(R.string.scenario_templates_label),
                    style = YappTextStyles.Label
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                ) {
                    uiState.templates.forEachIndexed { idx, template ->
                        BrutalChip(
                            label = "Template ${idx + 1}",
                            selected = uiState.text == template,
                            onClick = { onTemplateSelected(template) },
                            reducedMotion = reducedMotion
                        )
                    }
                }
            }

            // Voice selector row
            BrutalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 3, reducedMotion = reducedMotion),
                color = YappColors.CardWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(YappSpacing.Base),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(YappSpacing.Sm)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = YappColors.Ink
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.scenario_voice_label),
                                style = YappTextStyles.Label.copy(color = YappColors.Muted)
                            )
                            Text(
                                text = uiState.voiceName,
                                style = YappTextStyles.Title
                            )
                        }
                    }
                    BrutalChip(
                        label = stringResource(R.string.scenario_choose_voice),
                        selected = true,
                        onClick = onChooseVoice,
                        reducedMotion = reducedMotion
                    )
                }
            }

            // Preview + Save
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 4, reducedMotion = reducedMotion),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YappSpacing.Md)
            ) {
                BrutalButton(
                    text = if (uiState.isPreviewPlaying) {
                        stringResource(R.string.scenario_stop_preview)
                    } else {
                        stringResource(R.string.scenario_preview)
                    },
                    onClick = onTogglePreview,
                    variant = BrutalButtonVariant.Secondary,
                    enabled = uiState.text.isNotBlank() && !uiState.isSaving
                )
                WaveformBars(
                    playing = uiState.isPreviewPlaying,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.weight(1f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 5, reducedMotion = reducedMotion)
            ) {
                AnimatedContent(
                    targetState = uiState.isSavedMorph,
                    label = "save-morph"
                ) { saved ->
                    if (saved) {
                        BrutalSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = YappShapes.Pill,
                            color = YappColors.Lime
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = YappSpacing.MinTouchTarget)
                                    .padding(vertical = YappSpacing.Md),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = YappColors.Ink,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.size(YappSpacing.Sm))
                                Text(
                                    text = stringResource(R.string.scenario_saved_badge),
                                    style = YappTextStyles.Title
                                )
                            }
                        }
                    } else {
                        BrutalButton(
                            text = stringResource(R.string.scenario_save_message),
                            onClick = onSave,
                            loading = uiState.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                ConfettiBurst(
                    trigger = uiState.confettiTrigger,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.matchParentSize()
                )
            }

            Spacer(Modifier.height(YappSpacing.Lg))
        }

        BrutalToast(
            visible = uiState.toastVisible,
            message = stringResource(R.string.scenario_saved_toast),
            type = BrutalToastType.Success,
            onDismiss = onDismissToast,
            reducedMotion = reducedMotion,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = YappSpacing.Sm)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioEditorPreview() {
    YappTheme {
        ScenarioEditorContent(
            uiState = ScenarioEditorUiState(
                type = ScenarioType.Busy,
                text = "Hey! I'm on another call right now.",
                templates = ScenarioEditorViewModel.templatesFor(ScenarioType.Busy)
            ),
            onBack = {},
            onTextChange = {},
            onLanguageSelected = {},
            onTemplateSelected = {},
            onChooseVoice = {},
            onTogglePreview = {},
            onSave = {},
            onDismissToast = {}
        )
    }
}
