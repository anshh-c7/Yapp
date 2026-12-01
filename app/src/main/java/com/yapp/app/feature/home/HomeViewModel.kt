package com.yapp.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.data.fake.DebugFlags
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ActivityRepository
import com.yapp.app.domain.repository.AuthRepository
import com.yapp.app.domain.repository.ForwardingManager
import com.yapp.app.domain.repository.ScenarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HomeLoadState {
    Loading,
    Content,
    Empty,
    Error
}

data class HomeUiState(
    val loadState: HomeLoadState = HomeLoadState.Loading,
    val userName: String = "Ansh",
    val isForwardingOn: Boolean = false,
    val scenarios: List<Scenario> = emptyList(),
    val latestMessagePreview: String? = null,
    val featuredScenarioType: ScenarioType = ScenarioType.Busy,
    val callsGreetedThisMonth: Int = 0,
    val isRefreshing: Boolean = false,
    val hasPlayedEntrance: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val scenarioRepository: ScenarioRepository,
    private val forwardingManager: ForwardingManager,
    private val activityRepository: ActivityRepository,
    private val debugFlags: DebugFlags
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeHome()
    }

    private fun observeHome() {
        viewModelScope.launch {
            combine(
                authRepository.session,
                scenarioRepository.scenarios(),
                forwardingManager.state,
                activityRepository.summary(),
                debugFlags.state
            ) { user, scenarios, forwarding, activity, flags ->
                val latestWithText = scenarios.firstOrNull { it.text.isNotBlank() }
                val preview = latestWithText?.let { "${it.type.label}: ${it.text}" }
                val featured = latestWithText?.type ?: ScenarioType.Busy
                val loadState = when {
                    flags.forceLoading -> HomeLoadState.Loading
                    flags.forceError -> HomeLoadState.Error
                    flags.forceEmpty || scenarios.isEmpty() -> HomeLoadState.Empty
                    else -> HomeLoadState.Content
                }
                HomeUiState(
                    loadState = loadState,
                    userName = user?.name ?: "Ansh",
                    isForwardingOn = forwarding.isEnabled,
                    scenarios = scenarios,
                    latestMessagePreview = preview,
                    featuredScenarioType = featured,
                    callsGreetedThisMonth = activity.callsGreetedThisMonth,
                    isRefreshing = _uiState.value.isRefreshing,
                    hasPlayedEntrance = _uiState.value.hasPlayedEntrance
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun markEntrancePlayed() {
        _uiState.update { it.copy(hasPlayedEntrance = true) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(750L)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun retry() {
        debugFlags.setForceError(false)
        _uiState.update { it.copy(loadState = HomeLoadState.Loading, errorMessage = null) }
        observeHome()
    }
}
