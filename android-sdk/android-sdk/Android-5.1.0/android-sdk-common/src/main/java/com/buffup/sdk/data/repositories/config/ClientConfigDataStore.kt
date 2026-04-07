package com.buffup.sdk.data.repositories.config

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.clientconfig.SdkConfigDto
import com.buffup.sdk.data.api.models.clientconfig.SignUpConfigDto
import com.buffup.sdk.data.api.models.clientconfig.TvConfigDto
import com.buffup.sdk.data.api.models.clientconfig.transform
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.buffup.sdk.models.config.SdkConfig
import com.buffup.sdk.models.config.SignUpConfig
import com.buffup.sdk.models.config.TvConfig
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

internal interface ClientConfigDataStore {
    suspend fun loadTvConfig(): Flow<TvConfig?>
    suspend fun saveTvConfig(config: TvConfigDto?): TvConfig?
    suspend fun getTvConfig(): TvConfig?
    suspend fun loadSdkConfig(): Flow<SdkConfig?>
    suspend fun saveSdkConfig(config: SdkConfigDto?): SdkConfig?
    suspend fun getSdkConfig(): SdkConfig?
    suspend fun loadSignUpConfig(): Flow<SignUpConfig?>
    suspend fun saveSignUpConfig(config: SignUpConfigDto?): SignUpConfig?
    suspend fun getSignUpConfig(): SignUpConfig?
}

internal class ClientConfigPreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val supervisorJob: Job,
    clientName: String
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME_FORMAT.format(clientName),
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), ClientConfigDataStore {
    private val tvConfigKey = stringPreferencesKey(name = "tv-config")
    private val sdkConfigKey = stringPreferencesKey(name = "sdk-config")
    private val signUpConfigKey = stringPreferencesKey(name = "signUp-config")

    override suspend fun loadTvConfig(): Flow<TvConfig?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[tvConfigKey])?.let {
                gson.fromJson(it, TvConfigDto::class.java).transform()
            }
        }
    }

    override suspend fun getTvConfig(): TvConfig? {
        return getPreferencesBlocking()[tvConfigKey]?.let {
            gson.fromJson(it, TvConfigDto::class.java).transform()
        }
    }

    override suspend fun saveTvConfig(config: TvConfigDto?): TvConfig? {
        val tvConfig = config ?: return null
        saveToPreferences { preferences ->
            preferences[tvConfigKey] = gson.toJson(tvConfig).toString()
        }
        return tvConfig.transform()
    }

    override suspend fun loadSdkConfig(): Flow<SdkConfig?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[sdkConfigKey])?.let {
                gson.fromJson(it, SdkConfigDto::class.java).transform()
            }
        }
    }

    override suspend fun saveSdkConfig(config: SdkConfigDto?): SdkConfig? {
        val sdkConfig = config ?: return null
        saveToPreferences { preferences ->
            preferences[sdkConfigKey] = gson.toJson(sdkConfig).toString()
        }
        return sdkConfig.transform()
    }

    override suspend fun getSdkConfig(): SdkConfig? {
        return getPreferencesBlocking()[sdkConfigKey]?.let {
            gson.fromJson(it, SdkConfigDto::class.java).transform()
        }
    }

    override suspend fun loadSignUpConfig(): Flow<SignUpConfig?> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[signUpConfigKey])?.let {
                gson.fromJson(it, SignUpConfigDto::class.java).transform()
            }
        }
    }

    override suspend fun saveSignUpConfig(config: SignUpConfigDto?): SignUpConfig? {
        val signUpConfig = config ?: return null
        saveToPreferences { preferences ->
            preferences[signUpConfigKey] = gson.toJson(signUpConfig).toString()
        }
        return signUpConfig.transform()
    }

    override suspend fun getSignUpConfig(): SignUpConfig? {
        return getPreferencesBlocking()[signUpConfigKey]?.let {
            gson.fromJson(it, SignUpConfigDto::class.java).transform()
        }
    }

    private companion object {
        private const val FILE_NAME_FORMAT = "buff-client-%s-configurations"
    }
}
