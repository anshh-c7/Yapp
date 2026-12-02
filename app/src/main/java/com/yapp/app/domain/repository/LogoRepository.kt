package com.yapp.app.domain.repository

import com.yapp.app.domain.model.AppLogo
import kotlinx.coroutines.flow.Flow

interface LogoRepository {
    val current: Flow<AppLogo>
    suspend fun select(logo: AppLogo): Result<Unit>
    suspend fun reconcile()
}
