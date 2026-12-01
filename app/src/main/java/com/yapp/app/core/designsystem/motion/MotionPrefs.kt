package com.yapp.app.core.designsystem.motion

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.motionDataStore: DataStore<Preferences> by preferencesDataStore(name = "yapp_motion_prefs")

val LocalReducedMotion = compositionLocalOf { false }

@Singleton
class MotionPrefs @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val reduceMotionKey = booleanPreferencesKey("reduce_motion_in_app")
    private val debugOverride = MutableStateFlow<Boolean?>(null)

    val inAppReducedFlow: Flow<Boolean> = context.motionDataStore.data
        .map { prefs -> prefs[reduceMotionKey] ?: false }

    val reducedFlow: Flow<Boolean> = combine(inAppReducedFlow, debugOverride) { inApp, override ->
        override ?: (inApp || isSystemAnimatorDisabled())
    }

    fun isSystemAnimatorDisabled(): Boolean {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        return scale == 0f
    }

    suspend fun setInAppReduced(reduced: Boolean) {
        context.motionDataStore.edit { prefs ->
            prefs[reduceMotionKey] = reduced
        }
    }

    fun setDebugOverride(override: Boolean?) {
        debugOverride.value = override
    }
}
