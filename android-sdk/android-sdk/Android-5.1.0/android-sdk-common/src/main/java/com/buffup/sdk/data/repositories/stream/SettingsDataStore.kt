package com.buffup.sdk.data.repositories.stream

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.config.UserSettings
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

internal interface SettingsDataStore {
    suspend fun loadUserSettings(): Flow<UserSettings?>
    suspend fun saveUserSettings(settings: UserSettings)
}

internal class SettingsPreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val supervisorJob: Job,
    streamId: String,
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME_FORMAT.format(streamId),
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), SettingsDataStore {
    private val userSettingsKey = stringPreferencesKey(name = "user-settings")

    override suspend fun loadUserSettings(): Flow<UserSettings?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences preferences[userSettingsKey]?.let {
                gson.fromJson(it, UserSettings::class.java)
            } ?: UserSettings().also { saveUserSettings(settings = it) }
        }
    }

    override suspend fun saveUserSettings(settings: UserSettings) {
        saveToPreferences { preferences ->
            preferences[userSettingsKey] = gson.toJson(settings).toString()
        }
    }

    private companion object {
        private const val FILE_NAME_FORMAT = "buff-stream-%s-settings"
    }
}
