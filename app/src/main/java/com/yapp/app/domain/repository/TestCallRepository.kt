package com.yapp.app.domain.repository

import com.yapp.app.domain.model.TestCallStatus
import kotlinx.coroutines.flow.Flow

interface TestCallRepository {
    fun start(simulateFailure: Boolean = false): Flow<TestCallStatus>
}
