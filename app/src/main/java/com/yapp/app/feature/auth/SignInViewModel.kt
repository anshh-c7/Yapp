package com.yapp.app.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SignInUiState(
    val phoneDigits: String = "",
    val isLoading: Boolean = false,
    val errorText: String? = null,
    val shakeTrigger: Int = 0
)

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onPhoneChange(input: String) {
        val digits = input.filter(Char::isDigit).take(10)
        _uiState.update { it.copy(phoneDigits = digits, errorText = null) }
    }

    fun sendOtp(invalidErrorText: String, onSuccess: (String) -> Unit) {
        val digits = _uiState.value.phoneDigits
        if (digits.length != 10) {
            _uiState.update {
                it.copy(
                    errorText = invalidErrorText,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
            return
        }

        val fullPhone = "+91 $digits"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorText = null) }
            val result = authRepository.sendOtp(fullPhone)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false) }
                onSuccess(fullPhone)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorText = result.exceptionOrNull()?.message ?: invalidErrorText,
                        shakeTrigger = it.shakeTrigger + 1
                    )
                }
            }
        }
    }
}
