package com.yapp.app.domain.model

data class ActivityEntry(
    val id: String,
    val timestampLabel: String,
    val scenarioType: ScenarioType,
    val maskedCaller: String
)

data class ActivitySummary(
    val callsGreetedThisMonth: Int,
    val entries: List<ActivityEntry>
)
