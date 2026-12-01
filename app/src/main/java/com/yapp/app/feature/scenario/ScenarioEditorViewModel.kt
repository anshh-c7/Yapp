package com.yapp.app.feature.scenario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.yapp.app.data.fake.FakeVoiceRepository
import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ScenarioRepository
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScenarioEditorUiState(
    val type: ScenarioType = ScenarioType.Busy,
    val text: String = "",
    val language: Language = Language.English,
    val voiceId: String = "voice_en_1",
    val voiceName: String = "Riya",
    val templates: List<String> = emptyList(),
    val isPreviewPlaying: Boolean = false,
    val isSaving: Boolean = false,
    val isSavedMorph: Boolean = false,
    val confettiTrigger: Int = 0,
    val toastVisible: Boolean = false,
    val errorText: String? = null,
    val shakeTrigger: Int = 0
)

@HiltViewModel
class ScenarioEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val scenarioRepository: ScenarioRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<YappRoute.Scenario>()
    private val scenarioType = ScenarioType.fromRouteArg(route.type)

    private val _uiState = MutableStateFlow(
        ScenarioEditorUiState(
            type = scenarioType,
            templates = templatesFor(scenarioType)
        )
    )
    val uiState: StateFlow<ScenarioEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val current = scenarioRepository.scenarios().first()
                .firstOrNull { it.type == scenarioType }
            if (current != null) {
                val voiceName = FakeVoiceRepository.allVoices
                    .firstOrNull { it.id == current.voiceId }?.name ?: "Riya"
                _uiState.update {
                    it.copy(
                        text = current.text,
                        language = current.language,
                        voiceId = current.voiceId,
                        voiceName = voiceName
                    )
                }
            }
        }
    }

    fun onTextChange(value: String) {
        _uiState.update {
            it.copy(
                text = value,
                errorText = null,
                isSavedMorph = false
            )
        }
    }

    fun onLanguageSelected(language: Language) {
        _uiState.update { it.copy(language = language, isSavedMorph = false) }
    }

    fun onTemplateSelected(template: String) {
        _uiState.update {
            it.copy(
                text = template,
                errorText = null,
                isSavedMorph = false
            )
        }
    }

    fun onVoiceSelected(voiceId: String) {
        val voiceName = FakeVoiceRepository.allVoices
            .firstOrNull { it.id == voiceId }?.name ?: "Riya"
        _uiState.update {
            it.copy(
                voiceId = voiceId,
                voiceName = voiceName,
                isSavedMorph = false
            )
        }
    }

    fun setPreviewPlaying(playing: Boolean) {
        _uiState.update { it.copy(isPreviewPlaying = playing) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastVisible = false) }
    }

    fun save(
        emptyError: String,
        tooLongError: String,
        rejectedError: String,
        onSaved: () -> Unit = {}
    ) {
        val state = _uiState.value
        val trimmed = state.text.trim()

        val validationError = when {
            trimmed.isEmpty() -> emptyError
            trimmed.length > MAX_LENGTH -> tooLongError
            containsRejectedWord(trimmed) -> rejectedError
            else -> null
        }

        if (validationError != null) {
            _uiState.update {
                it.copy(
                    errorText = validationError,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorText = null) }
            val result = scenarioRepository.save(
                Scenario(
                    type = state.type,
                    text = trimmed,
                    voiceId = state.voiceId,
                    language = state.language,
                    updatedAtLabel = "Updated just now"
                )
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSavedMorph = true,
                        confettiTrigger = it.confettiTrigger + 1,
                        toastVisible = true
                    )
                }
                delay(900L)
                _uiState.update { it.copy(isSavedMorph = false) }
                onSaved()
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorText = result.exceptionOrNull()?.message ?: rejectedError,
                        shakeTrigger = it.shakeTrigger + 1
                    )
                }
            }
        }
    }

    private fun containsRejectedWord(text: String): Boolean {
        val lower = text.lowercase()
        return REJECTED_WORDS.any { it in lower }
    }

    companion object {
        const val MAX_LENGTH = 160
        private val REJECTED_WORDS = listOf("otp", "bank", "spam", "password")

        fun templatesFor(type: ScenarioType): List<String> = when (type) {
            ScenarioType.Busy -> listOf(
                "Hey! I'm on another call right now. Text me and I'll ring back.",
                "In a meeting at the moment — drop a message if it's urgent.",
                "On the other line! Will call you right after."
            )
            ScenarioType.NoAnswer -> listOf(
                "Sorry I missed your call! Leave me a text and I'll reply soon.",
                "Away from my phone right now — I'll get back to you shortly.",
                "Couldn't get to the phone in time. Drop me a message!"
            )
            ScenarioType.Unreachable -> listOf(
                "My phone's out of network right now. Text me and I'll see it soon.",
                "Currently in a low-signal spot — I'll call back once I'm back online.",
                "Phone's unreachable at the moment. Send a quick message instead!"
            )
        }
    }
}
