package com.buffup.sdk.data.repositories.common

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import timber.log.Timber
import kotlin.properties.ReadOnlyProperty

internal abstract class PreferencesDataStore(
    protected val context: Context,
    dataStore: ReadOnlyProperty<Context, DataStore<Preferences>>,
) {
    protected val Context.store by dataStore

    protected suspend fun getPreferencesBlocking(): Preferences {
        return runBlocking { context.store.data.first() }
    }

    protected suspend fun <T> loadFromPreferences(
        mapper: suspend (Preferences) -> T,
    ): Flow<T> = context.store.data
        .catch { ex -> Timber.e(ex) }
        .map { preferences -> mapper(preferences) }

    protected suspend fun <T> saveToPreferences(
        editor: suspend (MutablePreferences) -> T,
    ) {
        try {
            context.store.edit { preferences -> editor(preferences) }
        } catch (ex: Exception) {
            Timber.e(ex)
        }
    }
}
