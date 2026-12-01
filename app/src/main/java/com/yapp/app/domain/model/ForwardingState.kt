package com.yapp.app.domain.model

data class ForwardingState(
    val isEnabled: Boolean,
    val activeTypes: Set<ScenarioType>,
    val lastCheckedLabel: String
)

data class ForwardingCode(
    val type: ScenarioType,
    val code: String,
    val description: String
)
