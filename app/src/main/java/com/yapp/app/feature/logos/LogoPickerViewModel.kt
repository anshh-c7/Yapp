package com.yapp.app.feature.logos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.domain.model.AppLogo
import com.yapp.app.domain.repository.LogoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LogoPickerUiState(
    val logos: List<AppLogo> = AppLogo.all,
    val selectedLogoId: String = AppLogo.Main.id,
    val justSelectedId: String? = null,
    val confettiTrigger: Int = 0,
    val dimOthers: Boolean = false,
    val shakeLogoId: String? = null,
    val shakeTrigger: Int = 0,
    val toastMessage: String? = null,
    val isToastError: Boolean = false
)

@HiltViewModel
class LogoPickerViewModel @Inject constructor(
    private val logoRepository: LogoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogoPickerUiState())
    val uiState: StateFlow<LogoPickerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            logoRepository.current.collect { current ->
                _uiState.update { it.copy(selectedLogoId = current.id) }
            }
        }
    }

    fun onLogoTapped(
        logo: AppLogo,
        updatedToast: String,
        errorToast: String
    ) {
        if (logo.id == _uiState.value.selectedLogoId) {
            _uiState.update {
                it.copy(
                    shakeLogoId = logo.id,
                    shakeTrigger = it.shakeTrigger + 1
                )
            }
            return
        }

        viewModelScope.launch {
            val result = logoRepository.select(logo)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        selectedLogoId = logo.id,
                        justSelectedId = logo.id,
                        confettiTrigger = it.confettiTrigger + 1,
                        dimOthers = true,
                        toastMessage = updatedToast,
                        isToastError = false
                    )
                }
                delay(200L)
                _uiState.update { it.copy(dimOthers = false) }
            } else {
                _uiState.update {
                    it.copy(
                        toastMessage = errorToast,
                        isToastError = true
                    )
                }
            }
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
