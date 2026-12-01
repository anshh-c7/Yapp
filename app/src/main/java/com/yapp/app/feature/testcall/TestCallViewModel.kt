package com.yapp.app.feature.testcall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.domain.model.TestCallStatus
import com.yapp.app.domain.repository.TestCallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TestCallUiState(
    val status: TestCallStatus = TestCallStatus.Waiting,
    val confettiTrigger: Int = 0,
    val simulateFailure: Boolean = false
)

@HiltViewModel
class TestCallViewModel @Inject constructor(
    private val testCallRepository: TestCallRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestCallUiState())
    val uiState: StateFlow<TestCallUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    init {
        startTestCall()
    }

    fun startTestCall() {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            testCallRepository.start(simulateFailure = _uiState.value.simulateFailure)
                .collect { status ->
                    _uiState.update { state ->
                        val nextConfetti = if (status is TestCallStatus.Played) {
                            state.confettiTrigger + 1
                        } else {
                            state.confettiTrigger
                        }
                        state.copy(status = status, confettiTrigger = nextConfetti)
                    }
                }
        }
    }

    fun toggleSimulateFailure() {
        _uiState.update { it.copy(simulateFailure = !it.simulateFailure) }
        startTestCall()
    }
}
