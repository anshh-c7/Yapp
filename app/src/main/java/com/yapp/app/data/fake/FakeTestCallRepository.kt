package com.yapp.app.data.fake

import com.yapp.app.domain.model.TestCallStatus
import com.yapp.app.domain.repository.TestCallRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeTestCallRepository @Inject constructor() : TestCallRepository {

    override fun start(simulateFailure: Boolean): Flow<TestCallStatus> = flow {
        emit(TestCallStatus.Waiting)
        delay(2600L)
        if (simulateFailure) {
            emit(TestCallStatus.Failed("We didn't detect a forwarded call. Check your SIM forwarding and try again."))
        } else {
            emit(TestCallStatus.Received)
            delay(1800L)
            emit(TestCallStatus.Played)
        }
    }
}
