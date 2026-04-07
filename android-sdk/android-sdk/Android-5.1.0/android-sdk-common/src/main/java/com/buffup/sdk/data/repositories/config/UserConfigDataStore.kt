package com.buffup.sdk.data.repositories.config

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.config.ComponentPositionConfig
import com.buffup.sdk.data.api.models.config.OrientationComponentPositionConfig
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

internal interface UserConfigDataStore {
    suspend fun loadUserPositionConfig(): Flow<OrientationComponentPositionConfig?>
    suspend fun saveComponentPositionConfigForLandscape(componentPositionConfig: ComponentPositionConfig)
    suspend fun saveComponentPositionConfigForPortrait(componentPositionConfig: ComponentPositionConfig)
}

internal class UserConfigDataStorePreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val supervisorJob: Job
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME,
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), UserConfigDataStore {
    private val positionConfigKey = stringPreferencesKey(name = "user-position-config")

    override suspend fun loadUserPositionConfig(): Flow<OrientationComponentPositionConfig?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[positionConfigKey])?.let {
                gson.fromJson(it, OrientationComponentPositionConfig::class.java)
            }
        }
    }

    override suspend fun saveComponentPositionConfigForLandscape(componentPositionConfig: ComponentPositionConfig) {
        saveToPreferences { preferences ->
            val savedConfigJson = preferences[positionConfigKey]
            var savedConfig =
                gson.fromJson(savedConfigJson, OrientationComponentPositionConfig::class.java)
                    ?: OrientationComponentPositionConfig(null, null)
            savedConfig = savedConfig.copy(landscape = componentPositionConfig)
            preferences[positionConfigKey] = gson.toJson(savedConfig)
        }
    }

    override suspend fun saveComponentPositionConfigForPortrait(componentPositionConfig: ComponentPositionConfig) {
        saveToPreferences { preferences ->
            val savedConfigJson = preferences[positionConfigKey]
            var savedConfig =
                gson.fromJson(savedConfigJson, OrientationComponentPositionConfig::class.java)
                    ?: OrientationComponentPositionConfig(null, null)
            savedConfig = savedConfig.copy(portrait = componentPositionConfig)
            preferences[positionConfigKey] = gson.toJson(savedConfig)
        }
    }

    companion object {
        private const val FILE_NAME = "buff-user-config"
    }
}
