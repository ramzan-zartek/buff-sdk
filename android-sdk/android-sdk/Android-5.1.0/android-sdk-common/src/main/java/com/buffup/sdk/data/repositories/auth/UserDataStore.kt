package com.buffup.sdk.data.repositories.auth

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.extensions.takeUnlessBlank
import com.buffup.sdk.data.api.models.auth.AuthUser
import com.buffup.sdk.data.api.models.auth.AuthUserAccount
import com.buffup.sdk.data.api.models.auth.AuthUserCredentials
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow

internal interface UserDataStore {
    suspend fun clearUserData()
    suspend fun loadUserData(): Flow<AuthUser>
    suspend fun getUserData(): AuthUser
    suspend fun loadUserCredentials(): Flow<AuthUserCredentials>
    suspend fun saveUserCredentials(user: AuthUserCredentials)
    suspend fun saveUserAccount(user: AuthUserAccount)
    suspend fun mergeUserAccount(block: AuthUserAccount.() -> AuthUserAccount)
    suspend fun getOpaqueID(): String?
    suspend fun storeOpaqueID(opaqueID: String)
}

internal class UserPreferencesDataStore(
    context: Context,
    private val gson: Gson,
    private val analytics: Analytics,
    supervisorJob: Job
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME,
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    ),
), UserDataStore {
    private val credentialsKey = stringPreferencesKey(name = "user-credentials")
    private val accountKey = stringPreferencesKey(name = "user-account")
    private val opaqueIdKey = stringPreferencesKey(name = "opaque-id")

    override suspend fun clearUserData() {
        saveToPreferences { preferences ->
            preferences[credentialsKey] = gson.toJson(AuthUserCredentials.empty()).toString()
            preferences[accountKey] = ""
            preferences.remove(opaqueIdKey)
        }
    }

    override suspend fun loadUserData(): Flow<AuthUser> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences AuthUser(
                credentials = (preferences[credentialsKey])?.takeUnlessBlank()?.let { json ->
                    gson.fromJson(json, AuthUserCredentials::class.java)
                } ?: AuthUserCredentials.empty(),
                account = (preferences[accountKey])?.takeUnlessBlank()?.let { json ->
                    gson.fromJson(json, AuthUserAccount::class.java)
                },
            )
        }
    }

    override suspend fun getUserData(): AuthUser {
        return getPreferencesBlocking().let { preferences ->
            AuthUser(
                credentials = (preferences[credentialsKey])?.takeUnlessBlank()?.let { json ->
                    gson.fromJson(json, AuthUserCredentials::class.java)
                } ?: AuthUserCredentials.empty(),
                account = (preferences[accountKey])?.takeUnlessBlank()?.let { json ->
                    gson.fromJson(json, AuthUserAccount::class.java)
                },
            )
        }
    }

    override suspend fun loadUserCredentials(): Flow<AuthUserCredentials> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences (preferences[credentialsKey])
                ?.takeUnlessBlank()?.let { data ->
                    gson.fromJson(data, AuthUserCredentials::class.java)
                } ?: AuthUserCredentials.empty()
        }
    }

    override suspend fun saveUserCredentials(user: AuthUserCredentials) {
        saveToPreferences { preferences ->
            preferences[credentialsKey] = gson.toJson(user).toString()
        }
    }

    override suspend fun saveUserAccount(user: AuthUserAccount) {
        analytics.setUserId(user.id, (user.passportID != null))
        saveToPreferences { preferences ->
            preferences[accountKey] = gson.toJson(user).toString()
        }
    }

    override suspend fun mergeUserAccount(block: AuthUserAccount.() -> AuthUserAccount) {
        val user = getPreferencesBlocking()[accountKey]?.takeUnlessBlank()?.let { json ->
            gson.fromJson(json, AuthUserAccount::class.java)
        } ?: AuthUserAccount()
        saveUserAccount(block(user))
    }

    override suspend fun getOpaqueID(): String? {
        return getPreferencesBlocking()[opaqueIdKey]
    }

    override suspend fun storeOpaqueID(opaqueID: String) {
        saveToPreferences { preferences ->
            preferences[opaqueIdKey] = opaqueID
        }
    }

    private companion object {
        private const val FILE_NAME = "buff-auth-user"
    }
}
