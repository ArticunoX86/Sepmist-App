package com.sepmist.app.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sepmist_prefs")

class UserPreferences(private val context: Context) {

    companion object {
        private val ACTIVE_DRAFT_ID = longPreferencesKey("active_draft_id")
        private val IS_ADMIN_AUTHENTICATED = booleanPreferencesKey("is_admin_authenticated")
        private val LAST_ADMIN_AUTH_TIME = longPreferencesKey("last_admin_auth_time")
    }

    val activeDraftId: Flow<Long?> = context.dataStore.data.map { preferences ->
        val id = preferences[ACTIVE_DRAFT_ID] ?: -1L
        if (id > 0) id else null
    }

    suspend fun setActiveDraftId(draftId: Long?) {
        context.dataStore.edit { preferences ->
            if (draftId != null && draftId > 0) {
                preferences[ACTIVE_DRAFT_ID] = draftId
            } else {
                preferences.remove(ACTIVE_DRAFT_ID)
            }
        }
    }

    val isAdminAuthenticated: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val isAuth = preferences[IS_ADMIN_AUTHENTICATED] ?: false
        val lastAuth = preferences[LAST_ADMIN_AUTH_TIME] ?: 0L
        val timeoutMillis = 30 * 60 * 1000L // 30 minutes session
        isAuth && (System.currentTimeMillis() - lastAuth < timeoutMillis)
    }

    suspend fun setAdminAuthenticated(authenticated: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_ADMIN_AUTHENTICATED] = authenticated
            preferences[LAST_ADMIN_AUTH_TIME] = if (authenticated) System.currentTimeMillis() else 0L
        }
    }
}
