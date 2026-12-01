package com.yapp.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.data.fake.SessionPrefs
import com.yapp.app.navigation.YappRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SplashUiState(
    val nextRoute: YappRoute? = null
)

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val sessionPrefs: SessionPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = sessionPrefs.sessionUser.first()
            val seenOnboarding = sessionPrefs.seenOnboarding.first()
            val destination = when {
                user != null -> YappRoute.Home
                seenOnboarding -> YappRoute.SignIn
                else -> YappRoute.Onboarding
            }
            _uiState.value = SplashUiState(nextRoute = destination)
        }
    }
}
