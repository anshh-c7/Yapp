package com.yapp.app.domain.repository

import com.yapp.app.domain.model.ActivitySummary
import kotlinx.coroutines.flow.Flow

interface ActivityRepository {
    fun summary(): Flow<ActivitySummary>
    suspend fun clear(): Result<Unit>
}
