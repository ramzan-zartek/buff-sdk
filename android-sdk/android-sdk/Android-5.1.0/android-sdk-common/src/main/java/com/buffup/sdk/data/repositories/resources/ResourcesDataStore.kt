package com.buffup.sdk.data.repositories.resources

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.translations.StringResources
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.simpleframework.xml.Serializer
import java.io.StringWriter

internal interface ResourcesDataStore {

    suspend fun saveStrings(languageCode: String, stringResources: StringResources)

    suspend fun getStrings(languageCode: String): StringResources?
}

internal class ResourcesDataStoreImpl(
    private val serializer: Serializer,
    context: Context,
    supervisorJob: Job,
    clientName: String
) : PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME_FORMAT.format(clientName),
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    )
), ResourcesDataStore {

    private companion object {
        private const val FILE_NAME_FORMAT = "buff-client-%s-resources"
    }

    override suspend fun saveStrings(languageCode: String, stringResources: StringResources) {
        try {
            saveToPreferences { preferences ->
                val writer = StringWriter()
                serializer.write(stringResources, writer)
                preferences[stringPreferencesKey(languageCode)] = writer.toString()
            }
        } catch (ignored: Exception) {
        }
    }

    override suspend fun getStrings(languageCode: String): StringResources? {
        return try {
            getPreferencesBlocking()[stringPreferencesKey(languageCode)]?.let { xml ->
                return serializer.read(StringResources::class.java, xml)
            }
        } catch (ignored: java.lang.Exception) {
            null
        }
    }
}