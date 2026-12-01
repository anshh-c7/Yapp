package com.yapp.app.domain.repository

import com.yapp.app.domain.model.ForwardingCode
import com.yapp.app.domain.model.ForwardingState
import com.yapp.app.domain.model.ScenarioType
import kotlinx.coroutines.flow.Flow

interface ForwardingManager {
    val state: Flow<ForwardingState>
    suspend fun enable(types: Set<ScenarioType>): Result<Unit>
    suspend fun disableAll(): Result<Unit>
    fun codesFor(types: Set<ScenarioType>): List<ForwardingCode>
}
