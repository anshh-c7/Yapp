package com.yapp.app.data.fake

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.yapp.app.domain.model.AppLogo
import com.yapp.app.domain.repository.LogoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogoRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val sessionPrefs: SessionPrefs
) : LogoRepository {

    private val mutex = Mutex()

    override val current: Flow<AppLogo> = sessionPrefs.selectedLogoId
        .map { id -> AppLogo.byId(id) }

    override suspend fun select(logo: AppLogo): Result<Unit> = mutex.withLock {
        runCatching {
            applyAlias(target = logo)
            sessionPrefs.saveSelectedLogoId(logo.id)
        }
    }

    override suspend fun reconcile() {
        mutex.withLock {
            val savedId = sessionPrefs.selectedLogoId.first()
            val expected = AppLogo.byId(savedId)
            val pm = context.packageManager

            val enabledAliases = AppLogo.all.filter { logo ->
                val state = pm.getComponentEnabledSetting(ComponentName(context, logo.aliasName))
                when (state) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                    PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> logo.id == AppLogo.Main.id
                    else -> false
                }
            }

            if (enabledAliases.size != 1 || enabledAliases.first().id != expected.id) {
                runCatching { applyAlias(target = expected) }
            }
        }
    }

    private fun applyAlias(target: AppLogo) {
        val pm = context.packageManager
        // Enable target first so there is never a moment with no launcher entry
        pm.setComponentEnabledSetting(
            ComponentName(context, target.aliasName),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )
        AppLogo.all.filter { it.id != target.id }.forEach { other ->
            pm.setComponentEnabledSetting(
                ComponentName(context, other.aliasName),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }
    }
}
