package com.yapp.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yapp.app.data.fake.SessionPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val sessionPrefs: SessionPrefs
) : ViewModel() {

    fun markOnboardingSeen(onComplete: () -> Unit) {
        viewModelScope.launch {
            sessionPrefs.setSeenOnboarding(true)
            onComplete()
        }
    }
}
