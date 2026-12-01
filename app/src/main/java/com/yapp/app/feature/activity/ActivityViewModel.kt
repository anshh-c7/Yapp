package com.yapp.app.feature.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.data.fake.DebugFlags
import com.yapp.app.domain.model.ActivityEntry
import com.yapp.app.domain.repository.ActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ActivityLoadState {
    Loading,
    Content,
    Empty,
    Error
}

data class ActivityUiState(
    val loadState: ActivityLoadState = ActivityLoadState.Loading,
    val callsGreeted: Int = 0,
    val entries: List<ActivityEntry> = emptyList(),
    val showClearDialog: Boolean = false,
    val isClearing: Boolean = false
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val debugFlags: DebugFlags
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(activityRepository.summary(), debugFlags.state) { summary, flags ->
                val state = when {
                    flags.forceLoading -> ActivityLoadState.Loading
                    flags.forceError -> ActivityLoadState.Error
                    flags.forceEmpty || summary.entries.isEmpty() -> ActivityLoadState.Empty
                    else -> ActivityLoadState.Content
                }
                _uiState.value.copy(
                    loadState = state,
                    callsGreeted = if (flags.forceEmpty) 0 else summary.callsGreetedThisMonth,
                    entries = if (flags.forceEmpty) emptyList() else summary.entries
                )
            }.collect { _uiState.value = it }
        }
    }

    fun requestClear() {
        _uiState.update { it.copy(showClearDialog = true) }
    }

    fun dismissClear() {
        _uiState.update { it.copy(showClearDialog = false) }
    }

    fun confirmClear() {
        viewModelScope.launch {
            _uiState.update { it.copy(showClearDialog = false, isClearing = true) }
            delay(280L)
            activityRepository.clear()
            _uiState.update { it.copy(isClearing = false) }
        }
    }

    fun retry() {
        debugFlags.setForceError(false)
    }
}
