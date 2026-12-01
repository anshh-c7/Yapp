package com.yapp.app.domain.repository

import com.yapp.app.domain.model.Language
import com.yapp.app.domain.model.Voice
import kotlinx.coroutines.flow.Flow

interface VoiceRepository {
    fun voices(language: Language): Flow<List<Voice>>
}
