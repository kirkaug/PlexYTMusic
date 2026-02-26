package com.example.plexytmusic.util

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "plex_config")

@Singleton
class PlexConfig @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private val KEY_BASE_URL = stringPreferencesKey("plex_base_url")
        private val KEY_TOKEN = stringPreferencesKey("plex_token")
    }

    val baseUrl: String
        get() = runBlocking {
            context.dataStore.data.map { it[KEY_BASE_URL] ?: "" }.first()
        }

    val token: String
        get() = runBlocking {
            context.dataStore.data.map { it[KEY_TOKEN] ?: "" }.first()
        }

    val isConfigured: Boolean
        get() = baseUrl.isNotBlank() && token.isNotBlank()

    suspend fun save(baseUrl: String, token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = baseUrl.trimEnd('/')
            prefs[KEY_TOKEN] = token
        }
    }
}
