package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kutubxona_prefs")

class SessionPreferences(private val context: Context) {
    private val keyUserId = longPreferencesKey("current_user_id")
    private val keySnowEnabled = booleanPreferencesKey("snow_enabled")

    val currentUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        val id = prefs[keyUserId] ?: -1L
        if (id > 0L) id else null
    }

    val snowEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keySnowEnabled] ?: true
    }

    suspend fun saveUserId(userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[keyUserId] = userId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(keyUserId)
        }
    }

    suspend fun setSnowEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keySnowEnabled] = enabled
        }
    }
}
