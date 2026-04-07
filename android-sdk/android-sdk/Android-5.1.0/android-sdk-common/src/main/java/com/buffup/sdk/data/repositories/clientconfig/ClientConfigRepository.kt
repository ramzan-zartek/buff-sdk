package com.buffup.sdk.data.repositories.clientconfig

import com.buffup.sdk.data.api.models.clientconfig.ClientConfigDto
import com.buffup.sdk.data.api.models.clientconfig.transform
import com.buffup.sdk.data.api.services.ClientConfigService
import com.buffup.sdk.data.repositories.config.ClientConfigDataStore
import com.buffup.sdk.models.DataResult
import com.buffup.sdk.models.config.ClientConfig
import com.buffup.sdk.models.config.TvConfig
import timber.log.Timber

internal interface ClientConfigRepository {

    suspend fun fetchClientConfig(): DataResult<ClientConfig>
    suspend fun getTvConfig(): TvConfig?
    fun getStore(): ClientConfigDataStore
}

internal class ClientConfigRepositoryImpl(
    private val clientService: ClientConfigService,
    private val clientConfigDataStore: ClientConfigDataStore
) : ClientConfigRepository {

    override suspend fun fetchClientConfig(): DataResult<ClientConfig> {
        var data: ClientConfigDto? = null
        var error: Throwable? = null
        try {
            data = clientService.getClientConfig()
        } catch (ex: Throwable) {
            error = ex
            Timber.e(ex)
        }
        with(clientConfigDataStore) {
            saveTvConfig(data?.tvConfig)
            saveSdkConfig(data?.sdkConfig)
            saveSignUpConfig(data?.signUpConfig)
        }
        return if (data != null) DataResult.Success(data.transform())
        else DataResult.Failure(error ?: Exception("Unable to load client config"))
    }

    override suspend fun getTvConfig(): TvConfig? {
        return clientConfigDataStore.getTvConfig() ?: fetchClientConfig().getOrNull()?.tvConfig
    }

    override fun getStore(): ClientConfigDataStore = clientConfigDataStore
}
