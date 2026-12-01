package com.yapp.app.data.fake

import com.yapp.app.domain.model.PreviewHandle
import com.yapp.app.domain.model.Scenario
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ScenarioRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeScenarioRepository @Inject constructor() : ScenarioRepository {

    private val _scenarios = MutableStateFlow(FakeData.initialScenarios)

    override fun scenarios(): Flow<List<Scenario>> = _scenarios.asStateFlow()

    override suspend fun save(scenario: Scenario): Result<Scenario> {
        delay(1500L)
        val saved = scenario.copy(updatedAtLabel = "Updated just now")
        _scenarios.update { list ->
            list.map { if (it.type == saved.type) saved else it }
        }
        return Result.success(saved)
    }

    override suspend fun preview(type: ScenarioType, text: String, voiceId: String): Result<PreviewHandle> {
        delay(450L)
        return Result.success(
            PreviewHandle(
                id = "preview_${type.routeArg}_${System.currentTimeMillis()}",
                text = text,
                durationMs = 2400L
            )
        )
    }
}
