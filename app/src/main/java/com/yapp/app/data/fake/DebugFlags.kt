package com.yapp.app.data.fake

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class DebugFlagsState(
    val forceLoading: Boolean = false,
    val forceEmpty: Boolean = false,
    val forceError: Boolean = false,
    val forceOffline: Boolean = false,
    val largeFontPreview: Boolean = false,
    val slowNetwork: Boolean = false
)

@Singleton
class DebugFlags @Inject constructor() {
    private val _state = MutableStateFlow(DebugFlagsState())
    val state: StateFlow<DebugFlagsState> = _state.asStateFlow()

    fun setForceLoading(enabled: Boolean) {
        _state.update { it.copy(forceLoading = enabled, forceEmpty = false, forceError = false) }
    }

    fun setForceEmpty(enabled: Boolean) {
        _state.update { it.copy(forceEmpty = enabled, forceLoading = false, forceError = false) }
    }

    fun setForceError(enabled: Boolean) {
        _state.update { it.copy(forceError = enabled, forceLoading = false, forceEmpty = false) }
    }

    fun setForceOffline(enabled: Boolean) {
        _state.update { it.copy(forceOffline = enabled) }
    }

    fun setLargeFontPreview(enabled: Boolean) {
        _state.update { it.copy(largeFontPreview = enabled) }
    }

    fun setSlowNetwork(enabled: Boolean) {
        _state.update { it.copy(slowNetwork = enabled) }
    }

    fun resetAll() {
        _state.value = DebugFlagsState()
    }
}
