package com.yapp.app.feature.voices

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.model.Voice
import com.yapp.app.domain.repository.ScenarioRepository
import com.yapp.app.domain.repository.VoiceRepository
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VoicePickerUiState(
    val voices: List<Voice> = emptyList(),
    val selectedVoiceId: String = "voice_en_1",
    val playingVoiceId: String? = null
)

@HiltViewModel
class VoicePickerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val scenarioRepository: ScenarioRepository,
    private val voiceRepository: VoiceRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<YappRoute.Voices>()
    private val scenarioType = ScenarioType.fromRouteArg(route.type)

    private val _uiState = MutableStateFlow(VoicePickerUiState())
    val uiState: StateFlow<VoicePickerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val currentScenario = scenarioRepository.scenarios().first()
                .firstOrNull { it.type == scenarioType }
            val language = currentScenario?.language ?: Language.English
            val selectedId = currentScenario?.voiceId ?: "voice_en_1"

            voiceRepository.voices(language).collect { list ->
                _uiState.update {
                    it.copy(
                        voices = list,
                        selectedVoiceId = selectedId
                    )
                }
            }
        }
    }

    fun togglePlay(voiceId: String) {
        _uiState.update { state ->
            val nextPlaying = if (state.playingVoiceId == voiceId) null else voiceId
            state.copy(playingVoiceId = nextPlaying)
        }
    }

    fun stopPlaying() {
        _uiState.update { it.copy(playingVoiceId = null) }
    }
}
