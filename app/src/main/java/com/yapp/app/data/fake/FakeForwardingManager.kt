package com.yapp.app.data.fake

import com.yapp.app.domain.model.ForwardingCode
import com.yapp.app.domain.model.ForwardingState
import com.yapp.app.domain.model.ScenarioType
import com.yapp.app.domain.repository.ForwardingManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeForwardingManager @Inject constructor() : ForwardingManager {

    private val _state = MutableStateFlow(FakeData.initialForwardingState)
    override val state: Flow<ForwardingState> = _state.asStateFlow()

    override suspend fun enable(types: Set<ScenarioType>): Result<Unit> {
        delay(600L)
        _state.value = ForwardingState(
            isEnabled = types.isNotEmpty(),
            activeTypes = types,
            lastCheckedLabel = "Last checked just now"
        )
        return Result.success(Unit)
    }

    override suspend fun disableAll(): Result<Unit> {
        delay(500L)
        _state.value = ForwardingState(
            isEnabled = false,
            activeTypes = emptySet(),
            lastCheckedLabel = "Turned off just now"
        )
        return Result.success(Unit)
    }

    override fun codesFor(types: Set<ScenarioType>): List<ForwardingCode> =
        FakeData.forwardingCodes.filter { it.type in types }
}
