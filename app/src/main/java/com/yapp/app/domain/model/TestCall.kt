package com.yapp.app.domain.model

sealed interface TestCallStatus {
    data object Waiting : TestCallStatus
    data object Received : TestCallStatus
    data object Played : TestCallStatus
    data class Failed(val reason: String) : TestCallStatus
}
