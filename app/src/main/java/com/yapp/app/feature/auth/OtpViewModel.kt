package com.yapp.app.feature.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.yapp.app.domain.repository.AuthRepository
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OtpUiState(
    val phone: String = "",
    val code: String = "",
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isSuccess: Boolean = false,
    val errorText: String? = null,
    val shakeTrigger: Int = 0,
    val resendSecondsLeft: Int = 30
)

@HiltViewModel
class OtpViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<YappRoute.Otp>()

    private val _uiState = MutableStateFlow(OtpUiState(phone = route.phone))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    init {
        startResendTimer()
    }

    private fun startResendTimer() {
        viewModelScope.launch {
            _uiState.update { it.copy(resendSecondsLeft = 30) }
            while (_uiState.value.resendSecondsLeft > 0) {
                delay(1000L)
                _uiState.update {
                    it.copy(resendSecondsLeft = (it.resendSecondsLeft - 1).coerceAtLeast(0))
                }
            }
        }
    }

    fun onCodeChange(newCode: String, mismatchError: String, onVerified: () -> Unit) {
        if (_uiState.value.isLoading || _uiState.value.isSuccess) return
        _uiState.update {
            it.copy(
                code = newCode,
                isError = false,
                errorText = null
            )
        }
        if (newCode.length == 6) {
            verify(mismatchError = mismatchError, incompleteError = mismatchError, onVerified = onVerified)
        }
    }

    fun verify(incompleteError: String, mismatchError: String, onVerified: () -> Unit) {
        val currentCode = _uiState.value.code
        if (currentCode.length != 6) {
            _uiState.update {
                it.copy(
                    isError = true,
                    errorText = incompleteError,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false, errorText = null) }
            val result = authRepository.verifyOtp(currentCode)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                // Pause briefly so the boxes flip to Lime one by one before the wipe
                delay(460L)
                onVerified()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isError = true,
                        errorText = mismatchError,
                        shakeTrigger = it.shakeTrigger + 1
                    )
                }
            }
        }
    }

    fun resendCode() {
        if (_uiState.value.resendSecondsLeft > 0) return
        viewModelScope.launch {
            authRepository.sendOtp(_uiState.value.phone)
            startResendTimer()
        }
    }
}
