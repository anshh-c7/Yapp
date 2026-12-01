package com.yapp.app.data.fake

import com.yapp.app.domain.model.User
import com.yapp.app.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeAuthRepository @Inject constructor(
    private val sessionPrefs: SessionPrefs
) : AuthRepository {

    private var pendingPhone: String = "+91 9876543210"

    override val session: Flow<User?> = sessionPrefs.sessionUser

    override suspend fun sendOtp(phone: String): Result<Unit> {
        delay(550L)
        pendingPhone = phone
        return Result.success(Unit)
    }

    override suspend fun verifyOtp(code: String): Result<User> {
        delay(450L)
        return if (code == VALID_OTP) {
            val user = User(
                id = "user_ansh",
                name = "Ansh",
                phone = pendingPhone
            )
            sessionPrefs.saveUser(user)
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("That code doesn't match. Try again."))
        }
    }

    override suspend fun logout(): Result<Unit> {
        delay(250L)
        sessionPrefs.clearSession()
        return Result.success(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        delay(400L)
        sessionPrefs.clearSession()
        return Result.success(Unit)
    }

    companion object {
        const val VALID_OTP = "123456"
    }
}
