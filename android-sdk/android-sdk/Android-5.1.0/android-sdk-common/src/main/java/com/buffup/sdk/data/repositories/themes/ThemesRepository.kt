package com.buffup.sdk.data.repositories.themes

import com.buffup.sdk.data.api.models.theme.toDomainModel
import com.buffup.sdk.data.api.services.ThemeService
import com.buffup.sdk.models.themes.FontData
import com.buffup.sdk.models.themes.FontProperties
import com.buffup.sdk.models.themes.Fonts
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.log.BuffLogger

internal interface ThemesRepository {

    suspend fun fetchThemes()

    suspend fun getTheme(themeName: String): ThemeData

}

internal class ThemesRepositoryImpl(
    private val themeService: ThemeService,
    private val themesDataStore: ThemesDataStore,
    private val clientName: String
) : ThemesRepository {

    override suspend fun fetchThemes() {
        BuffLogger.log("Themes: Fetching themes")
        try {
            val themesResponse = themeService.getThemes(clientName)
            if (themesResponse.isSuccessful) {
                if (themesResponse.raw().networkResponse != null) {
                    BuffLogger.log("Themes: Fetched from network")
                    themesResponse.body()?.let { themes ->
                        themesDataStore.storeThemes(themes.map { it.toDomainModel() })
                    }
                } else if (themesResponse.raw().cacheResponse != null) {
                    BuffLogger.log("Themes: Same as cached")
                }
            } else {
                BuffLogger.log("Themes: Fetch failed ${themesResponse.code()}")
            }
        } catch (e: Exception) {
            BuffLogger.log("Themes: Fetch failed")
            BuffLogger.log(e.stackTraceToString())
        }
    }

    private suspend fun downloadFont(
        fileName: String,
        fontProperties: FontProperties
    ): FontProperties? {
        BuffLogger.log("Themes: Downloading font: $fileName ...")
        val response = themeService.downloadFont(fontProperties.uri)
        if (response.isSuccessful) {
            if (response.raw().networkResponse != null) {
                BuffLogger.log("Themes: Downloaded font from network")
                response.body()?.byteStream()?.let {
                    val path = themesDataStore.saveFont(fileName, it)
                    return fontProperties.copy(uri = path)
                }
            }
        } else {
            BuffLogger.log("Themes: Downloading font: $fileName Fail")
        }
        return null
    }

    override suspend fun getTheme(themeName: String): ThemeData {
        BuffLogger.log("Themes: Getting theme: $themeName ...")
        return (themesDataStore.getTheme(themeName)?.let {
            val font1 = it.fonts.font1.run {
                createFontData(this)
            }
            val font2 = it.fonts.font2.run {
                createFontData(this)
            }
            it.copy(fonts = Fonts(font1, font2))
        } ?: ThemeData.Default).apply {
            BuffLogger.log("Themes: Getting theme: ${this.name}")
        }
    }

    private suspend fun createFontData(
        fontData: FontData
    ): FontData {
        val regular = getFont(fontData.regular, REGULAR)
        val semiBold = getFont(fontData.semiBold, SEMI_BOLD)
        val bold = getFont(fontData.bold, BOLD)
        return fontData.copy(
            regular = regular,
            semiBold = semiBold,
            bold = bold
        )
    }

    private suspend fun getFont(
        fontProperties: FontProperties,
        fontWeight: String
    ): FontProperties {
        val fontName =
            fontProperties.uri.substringAfterLast(delimiter = "/", missingDelimiterValue = "")
        return themesDataStore.getFontPath(fontName)?.let {
            FontProperties(name = fontName, uri = it, isDefault = false)
        } ?: kotlin.run {
            val downloadedFont = downloadFont(fontName, fontProperties)
            downloadedFont ?: FontProperties.createDefault(fontWeight)
        }
    }

    companion object {

        private const val REGULAR = "Regular"
        private const val SEMI_BOLD = "SemiBold"
        private const val BOLD = "Bold"
    }
}
