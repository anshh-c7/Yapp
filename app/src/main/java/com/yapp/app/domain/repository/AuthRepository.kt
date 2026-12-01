package com.yapp.app.domain.repository

import com.yapp.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun sendOtp(phone: String): Result<Unit>
    suspend fun verifyOtp(code: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
    val session: Flow<User?>
}
