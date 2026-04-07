package com.buffup.sdk.data.repositories.auth

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.auth.AuthUserCredentials
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

internal interface AuthDataStore {
    suspend fun loadUserData(): Flow<AuthUserCredentials>
    suspend fun saveUserData(user: AuthUserCredentials): AuthUserCredentials
    suspend fun clearUserData()
}

internal class AuthPreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val supervisorJob: Job
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME,
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), AuthDataStore {
    private val credentialsKey = stringPreferencesKey(name = "user-credentials")

    override suspend fun loadUserData(): Flow<AuthUserCredentials> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[credentialsKey])?.let { data ->
                gson.fromJson(data, AuthUserCredentials::class.java)
            } ?: AuthUserCredentials.empty()
        }
    }

    override suspend fun saveUserData(user: AuthUserCredentials): AuthUserCredentials {
        saveToPreferences { preferences ->
            preferences[credentialsKey] = gson.toJson(user).toString()
        }
        return user
    }

    override suspend fun clearUserData() {
        saveUserData(user = AuthUserCredentials.empty())
    }

    private companion object {
        private const val FILE_NAME = "buff-auth-user"
    }
}
