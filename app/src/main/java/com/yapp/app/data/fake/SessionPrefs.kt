package com.yapp.app.data.fake

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yapp.app.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "yapp_session_prefs")

@Singleton
class SessionPrefs @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val seenOnboardingKey = booleanPreferencesKey("seen_onboarding")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userPhoneKey = stringPreferencesKey("user_phone")
    private val selectedLogoIdKey = stringPreferencesKey("selected_logo_id")

    val seenOnboarding: Flow<Boolean> = context.sessionDataStore.data
        .map { prefs -> prefs[seenOnboardingKey] ?: false }

    val selectedLogoId: Flow<String> = context.sessionDataStore.data
        .map { prefs -> prefs[selectedLogoIdKey] ?: "main" }

    val sessionUser: Flow<User?> = context.sessionDataStore.data
        .map { prefs ->
            val id = prefs[userIdKey]
            val name = prefs[userNameKey]
            val phone = prefs[userPhoneKey]
            if (id != null && name != null && phone != null) {
                User(id = id, name = name, phone = phone)
            } else {
                null
            }
        }

    suspend fun setSeenOnboarding(seen: Boolean) {
        context.sessionDataStore.edit { prefs ->
            prefs[seenOnboardingKey] = seen
        }
    }

    suspend fun saveUser(user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[userIdKey] = user.id
            prefs[userNameKey] = user.name
            prefs[userPhoneKey] = user.phone
        }
    }

    suspend fun saveSelectedLogoId(id: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[selectedLogoIdKey] = id
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(userIdKey)
            prefs.remove(userNameKey)
            prefs.remove(userPhoneKey)
        }
    }
}
