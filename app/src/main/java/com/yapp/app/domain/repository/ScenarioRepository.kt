package com.yapp.app.domain.repository

import com.yapp.app.domain.model.PreviewHandle
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import kotlinx.coroutines.flow.Flow

interface ScenarioRepository {
    fun scenarios(): Flow<List<Scenario>>
    suspend fun save(scenario: Scenario): Result<Scenario>
    suspend fun preview(type: ScenarioType, text: String, voiceId: String): Result<PreviewHandle>
}
