package com.yapp.app.feature.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.domain.model.ForwardingCode
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ForwardingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SetupUiState(
    val step: Int = 0, // 0, 1, 2
    val selectedSimIndex: Int = 0,
    val codes: List<ForwardingCode> = emptyList(),
    val showSimSheet: Boolean = false,
    val showPermissionSheet: Boolean = false,
    val isEnabling: Boolean = false
)

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val forwardingManager: ForwardingManager
) : ViewModel() {

    private val allTypes = ScenarioType.entries.toSet()

    private val _uiState = MutableStateFlow(
        SetupUiState(codes = forwardingManager.codesFor(allTypes))
    )
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    fun nextStep() {
        _uiState.update { it.copy(step = (it.step + 1).coerceAtMost(2)) }
    }

    fun previousStep() {
        _uiState.update { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    fun openSimSheet() {
        _uiState.update { it.copy(showSimSheet = true) }
    }

    fun dismissSimSheet() {
        _uiState.update { it.copy(showSimSheet = false) }
    }

    fun selectSim(index: Int) {
        _uiState.update { it.copy(selectedSimIndex = index, showSimSheet = false) }
    }

    fun openPermissionSheet() {
        _uiState.update { it.copy(showPermissionSheet = true) }
    }

    fun dismissPermissionSheet() {
        _uiState.update { it.copy(showPermissionSheet = false) }
    }

    fun confirmEnableForwarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isEnabling = true) }
            forwardingManager.enable(allTypes)
            _uiState.update { it.copy(isEnabling = false, showPermissionSheet = false) }
            onSuccess()
        }
    }
}
