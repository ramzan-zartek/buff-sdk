package com.buffup.sdk.data.repositories.globalchat

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import java.lang.reflect.Type

internal interface GlobalChatDataStore {

    suspend fun setPinnedMessageIsExpanded(isExpanded: Boolean)

    suspend fun isPinnedMessageExpanded(): Flow<Boolean>

    suspend fun saveLastSentMessageTime(streamId: String, time: Long)

    suspend fun getLastSentMessageTime(streamId: String): Long?
}

internal class GlobalChatPreferencesDataStore(
    private val gson: Gson,
    context: Context,
    supervisorJob: Job
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME,
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    )
), GlobalChatDataStore {
    private val isExpandedKey = booleanPreferencesKey(name = "is-expanded")
    private val lastSentMessageTimeKey = stringPreferencesKey(name = "last-sent-message-time")

    override suspend fun setPinnedMessageIsExpanded(isExpanded: Boolean) {
        saveToPreferences { preferences ->
            preferences[isExpandedKey] = isExpanded
        }
    }

    override suspend fun isPinnedMessageExpanded(): Flow<Boolean> {
        return loadFromPreferences { preferences ->
            return@loadFromPreferences preferences[isExpandedKey] ?: true
        }
    }

    override suspend fun saveLastSentMessageTime(streamId: String, time: Long) {
        val map = getLastMessagesMap()
        map[streamId] = time
        saveToPreferences { preferences ->
            preferences[lastSentMessageTimeKey] = gson.toJson(map)
        }
    }

    override suspend fun getLastSentMessageTime(streamId: String): Long? {
        return getLastMessagesMap()[streamId]
    }

    private suspend fun getLastMessagesMap(): MutableMap<String, Long> {
        val json = getPreferencesBlocking()[lastSentMessageTimeKey] ?: return mutableMapOf()
        return try {
            val type: Type = object : TypeToken<MutableMap<String, Long>>() {}.type
            gson.fromJson(json, type)
        } catch (ignored: Exception) {
            mutableMapOf()
        }
    }

    private companion object{
        private const val FILE_NAME = "buff-global-chat"
    }
}