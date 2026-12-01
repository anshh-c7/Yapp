package com.yapp.app.domain.model

data class Voice(
    val id: String,
    val name: String,
    val description: String,
    val language: Language,
    val sampleLine: String
)
