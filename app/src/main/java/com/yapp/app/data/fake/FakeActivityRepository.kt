package com.yapp.app.data.fake

import com.yapp.app.domain.model.ActivitySummary
import com.yapp.app.domain.repository.ActivityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeActivityRepository @Inject constructor() : ActivityRepository {

    private val _summary = MutableStateFlow(FakeData.initialActivitySummary)

    override fun summary(): Flow<ActivitySummary> = _summary.asStateFlow()

    override suspend fun clear(): Result<Unit> {
        delay(450L)
        _summary.value = ActivitySummary(
            callsGreetedThisMonth = 0,
            entries = emptyList()
        )
        return Result.success(Unit)
    }
}
