package com.yapp.app.feature.status

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ForwardingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatusUiState(
    val isForwardingOn: Boolean = false,
    val activeTypes: Set<ScenarioType> = emptySet(),
    val lastCheckedLabel: String = "",
    val showTurnOffDialog: Boolean = false,
    val isTurningOff: Boolean = false
)

@HiltViewModel
class StatusViewModel @Inject constructor(
    private val forwardingManager: ForwardingManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatusUiState())
    val uiState: StateFlow<StatusUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            forwardingManager.state.collect { state ->
                if (!_uiState.value.isTurningOff) {
                    _uiState.update {
                        it.copy(
                            isForwardingOn = state.isEnabled,
                            activeTypes = state.activeTypes,
                            lastCheckedLabel = state.lastCheckedLabel
                        )
                    }
                }
            }
        }
    }

    fun toggleScenario(type: ScenarioType, enabled: Boolean) {
        viewModelScope.launch {
            val next = if (enabled) {
                _uiState.value.activeTypes + type
            } else {
                _uiState.value.activeTypes - type
            }
            if (next.isEmpty()) {
                forwardingManager.disableAll()
            } else {
                forwardingManager.enable(next)
            }
        }
    }

    fun requestTurnOffAll() {
        _uiState.update { it.copy(showTurnOffDialog = true) }
    }

    fun dismissTurnOffDialog() {
        _uiState.update { it.copy(showTurnOffDialog = false) }
    }

    fun confirmTurnOffAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(showTurnOffDialog = false, isTurningOff = true) }
            // Sequential toggle flip per spec 6.4
            ScenarioType.entries.forEach { type ->
                if (type in _uiState.value.activeTypes) {
                    delay(120L)
                    _uiState.update { it.copy(activeTypes = it.activeTypes - type) }
                }
            }
            forwardingManager.disableAll()
            _uiState.update {
                it.copy(
                    isTurningOff = false,
                    isForwardingOn = false,
                    activeTypes = emptySet()
                )
            }
        }
    }

    fun turnOnAll() {
        viewModelScope.launch {
            forwardingManager.enable(ScenarioType.entries.toSet())
        }
    }
}
