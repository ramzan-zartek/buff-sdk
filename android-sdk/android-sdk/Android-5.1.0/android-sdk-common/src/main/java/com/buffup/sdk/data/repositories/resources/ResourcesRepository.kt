package com.buffup.sdk.data.repositories.resources

import com.buffup.sdk.common.resources.StringResHelperWriter
import com.buffup.sdk.data.api.models.translations.StringResources
import com.buffup.sdk.data.api.services.StringsService
import com.buffup.sdk.ui.log.BuffLogger

internal interface ResourcesRepository {

    suspend fun fetchStringFile(languageCode: String, countryCode: String)
}

internal class ResourcesRepositoryImpl(
    private val stringsService: StringsService,
    private val resourcesDataStore: ResourcesDataStore,
    private val stringResHelperWriter: StringResHelperWriter
): ResourcesRepository {

    private suspend fun fetchStringFile(code: String): StringResources? {
        try {
            stringsService.getStringResource(code).run {
                if (this.isSuccessful) {
                    if (this.raw().networkResponse != null) {
                        body()?.let { body ->
                            resourcesDataStore.saveStrings(code, body)
                        }
                    }
                    if (this.raw().cacheResponse != null) {
                        body()?.let { body ->
                            resourcesDataStore.saveStrings(code, body)
                        }
                    }
                }
            }
            val result = resourcesDataStore.getStrings(code)
            stringResHelperWriter.setStrings(code, result)
            return result
        } catch (e: Exception) {
            BuffLogger.log("Downloading string file failed: ${e.stackTraceToString()}")
            return null
        }
    }

    override suspend fun fetchStringFile(languageCode: String, countryCode: String) {
        val fullCode = "$languageCode-$countryCode"
        if (fetchStringFile(fullCode) == null) {
            // Hardcoded logic, maybe removed in future
            if (languageCode == "pt") {
                fetchStringFile("pt-rPT")
            } else {
                fetchStringFile(languageCode)
            }
        }
    }
}