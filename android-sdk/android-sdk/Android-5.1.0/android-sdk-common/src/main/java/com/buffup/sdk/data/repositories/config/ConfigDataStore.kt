package com.buffup.sdk.data.repositories.config

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.common.extensions.takeUnlessBlank
import com.buffup.sdk.data.api.models.config.StreamConfig
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.buffup.sdk.data.repositories.media.MediaDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

internal interface ConfigDataStore {
    suspend fun loadStreamConfig(): Flow<StreamConfig?>

    suspend fun saveStreamConfig(config: StreamConfig?): StreamConfig?

    suspend fun getStreamConfig(): StreamConfig?
}

internal class ConfigPreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val mediaDataStore: MediaDataStore,
    private val supervisorJob: Job,
    streamId: String,
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME_FORMAT.format(streamId),
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), ConfigDataStore {
    private val configurationsKey = stringPreferencesKey(name = "stream-configurations")

    private val defaultStreamConfig: StreamConfig by lazy {
        val json = try {
            context.assets.open("stream_config.json").bufferedReader().use { it.readText() }
        } catch (ex: Exception) {
            Timber.e(ex)
            "{}"
        }
        return@lazy gson.fromJson(json, StreamConfig::class.java)
    }

    override suspend fun loadStreamConfig(): Flow<StreamConfig?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[configurationsKey])?.let {
                gson.fromJson(it, StreamConfig::class.java)
            }
        }
    }

    override suspend fun saveStreamConfig(config: StreamConfig?): StreamConfig? {
        val streamConfig = config ?: return null
        saveToPreferences { preferences ->
            preferences[configurationsKey] = gson.toJson(streamConfig).toString()
        }
        streamConfig.config.votableSound?.let { url ->
            mediaDataStore.saveMedia(url = url)
        }
        return streamConfig
    }

    override suspend fun getStreamConfig(): StreamConfig? {
        return getPreferencesBlocking().let { preferences ->
            (preferences[configurationsKey])?.takeUnlessBlank()?.let { json ->
                gson.fromJson(json, StreamConfig::class.java)
            }
        }
    }

    private companion object {
        private const val FILE_NAME_FORMAT = "buff-stream-%s-configurations"
    }
}
