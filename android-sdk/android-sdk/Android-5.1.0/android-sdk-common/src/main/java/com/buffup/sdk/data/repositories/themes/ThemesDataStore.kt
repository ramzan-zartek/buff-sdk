package com.buffup.sdk.data.repositories.themes

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.buffup.sdk.data.api.models.theme.ThemeDataDto
import com.buffup.sdk.data.api.models.theme.toDomainModel
import com.buffup.sdk.data.api.models.theme.toDto
import com.buffup.sdk.data.repositories.common.PreferencesDataStore
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.log.BuffLogger
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import java.io.File
import java.io.InputStream
import java.lang.reflect.Type

internal interface ThemesDataStore {

    suspend fun storeThemes(themes: List<ThemeData>): List<ThemeData>

    suspend fun getThemes(): List<ThemeData>

    suspend fun getTheme(themeName: String): ThemeData?

    suspend fun saveFont(fileName: String, byteStream: InputStream): String

    suspend fun getFontPath(fontName: String): String?

}

internal class ThemesDataStoreImpl(
    private val gson: Gson,
    context: Context,
    supervisorJob: Job,
    clientName: String
) : ThemesDataStore, PreferencesDataStore(
    context = context,
    dataStore = preferencesDataStore(
        name = FILE_NAME_FORMAT.format(clientName),
        scope = CoroutineScope(Dispatchers.IO + supervisorJob)
    )
) {

    private val themeKey = stringPreferencesKey(name = "client-themes")

    override suspend fun storeThemes(themes: List<ThemeData>): List<ThemeData> {
        BuffLogger.log("Themes: Storing themes ...")
        try {
            saveToPreferences { preferences ->
                preferences[themeKey] = gson.toJson(themes.map { it.toDto() }).toString()
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return themes
    }

    override suspend fun getThemes(): List<ThemeData> {
        return try {
            BuffLogger.log("Themes: Getting themes ...")
            (getPreferencesBlocking()[themeKey]?.let { json ->
                val listType: Type = object : TypeToken<ArrayList<ThemeDataDto?>?>() {}.type
                val list: List<ThemeDataDto> = gson.fromJson(json, listType)
                list.map { it.toDomainModel() }
            } ?: emptyList()).apply {
                BuffLogger.log("Themes: Got ${this.size} themes")
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getTheme(themeName: String): ThemeData? {
        BuffLogger.log("Themes: Getting theme: $themeName ...")
        return getThemes().firstOrNull { it.name == themeName }.apply {
            BuffLogger.log("Themes: Result: ${this?.name}")
        }
    }

    override suspend fun saveFont(fileName: String, byteStream: InputStream): String {
        BuffLogger.log("Themes: Saving font: $fileName ...")
        val fontFile = File(context.cacheDir, fileName)
        val fontFileExists = fontFile.exists()
        if (fontFileExists) {
            BuffLogger.log("Themes: Font already exists ...")
            fontFile.delete()
        }
        BuffLogger.log("Themes: Storing font bytes $fileName")
        fontFile.outputStream().use { output ->
            byteStream.copyTo(output)
        }
        saveToPreferences {
            it[longPreferencesKey(fileName)] = System.currentTimeMillis()
        }
        return fontFile.path
    }

    override suspend fun getFontPath(fontName: String): String? {
        BuffLogger.log("Themes: Getting font path: $fontName ...")
        val file = File(context.cacheDir, fontName)
        return if (file.exists()) {
            file.absolutePath
        } else {
            null
        }.apply {
            BuffLogger.log("Themes: Getting font path: $this")
        }
    }

    private companion object {
        private const val FILE_NAME_FORMAT = "buff-client-%s-themes"
    }
}
