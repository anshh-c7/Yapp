package com.yapp.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.core.designsystem.motion.MotionPrefs
import com.yapp.app.data.fake.DebugFlags
import com.yapp.app.domain.repository.ActivityRepository
import com.yapp.app.domain.repository.AuthRepository
import com.yapp.app.domain.repository.ForwardingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SettingsLoadState {
    Loading,
    Content,
    Error
}

data class SettingsUiState(
    val loadState: SettingsLoadState = SettingsLoadState.Content,
    val reduceMotion: Boolean = false,
    val showClearDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val showHelpSheet: Boolean = false,
    val toastMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val motionPrefs: MotionPrefs,
    private val activityRepository: ActivityRepository,
    private val forwardingManager: ForwardingManager,
    private val authRepository: AuthRepository,
    private val debugFlags: DebugFlags
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(motionPrefs.reducedFlow, debugFlags.state) { reduced, flags ->
                val state = when {
                    flags.forceLoading -> SettingsLoadState.Loading
                    flags.forceError -> SettingsLoadState.Error
                    else -> SettingsLoadState.Content
                }
                _uiState.value.copy(
                    loadState = state,
                    reduceMotion = reduced
                )
            }.collect { _uiState.value = it }
        }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch {
            motionPrefs.setInAppReduced(enabled)
        }
    }

    fun openHelp() {
        _uiState.update { it.copy(showHelpSheet = true) }
    }

    fun dismissHelp() {
        _uiState.update { it.copy(showHelpSheet = false) }
    }

    fun requestClearLog() {
        _uiState.update { it.copy(showClearDialog = true) }
    }

    fun dismissClearLog() {
        _uiState.update { it.copy(showClearDialog = false) }
    }

    fun confirmClearLog() {
        viewModelScope.launch {
            _uiState.update { it.copy(showClearDialog = false) }
            activityRepository.clear()
            _uiState.update { it.copy(toastMessage = "Activity log cleared.") }
        }
    }

    fun requestLogout() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogout() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun confirmLogout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(showLogoutDialog = false) }
            authRepository.logout()
            onLoggedOut()
        }
    }

    fun requestDeleteAccount() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun dismissDeleteAccount() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun confirmDeleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(showDeleteDialog = false) }
            forwardingManager.disableAll()
            activityRepository.clear()
            authRepository.deleteAccount()
            onDeleted()
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun retry() {
        debugFlags.setForceError(false)
    }
}
