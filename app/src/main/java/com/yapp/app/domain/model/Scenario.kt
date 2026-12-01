package com.yapp.app.domain.model

enum class ScenarioType(val routeArg: String, val label: String) {
    Busy("busy", "Busy"),
    NoAnswer("no_answer", "No answer"),
    Unreachable("unreachable", "Unreachable");

    companion object {
        fun fromRouteArg(arg: String): ScenarioType =
            entries.firstOrNull { it.routeArg.equals(arg, ignoreCase = true) } ?: Busy
    }
}

enum class Language(val label: String) {
    English("English"),
    Hindi("Hindi"),
    Hinglish("Hinglish")
}

data class Scenario(
    val type: ScenarioType,
    val text: String,
    val voiceId: String,
    val language: Language,
    val updatedAtLabel: String
)

data class PreviewHandle(
    val id: String,
    val text: String,
    val durationMs: Long
)
