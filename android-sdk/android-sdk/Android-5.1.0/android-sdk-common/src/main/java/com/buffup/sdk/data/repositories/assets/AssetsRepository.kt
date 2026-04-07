package com.buffup.sdk.data.repositories.assets

import com.buffup.sdk.data.api.models.account.UpdateProfileAvatarRequest
import com.buffup.sdk.data.api.services.AccountService
import com.buffup.sdk.data.api.services.AssetsService
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.models.CompletableDataResult
import com.buffup.sdk.models.assets.Asset
import timber.log.Timber

internal interface AssetsRepository {

    suspend fun getAvailableAvatars(): Result<List<Asset>>

    suspend fun setAvatar(url: String): CompletableDataResult
}

internal class AssetsRepositoryImpl(
    private val assetsService: AssetsService,
    private val accountService: AccountService,
    private val accountRepository: AccountRepository,
    private val userDataStore: UserDataStore
) : AssetsRepository {

    override suspend fun getAvailableAvatars(): Result<List<Asset>> {
        return kotlin.runCatching {
            assetsService.getAvailableAvatars().assets.map {
                Asset(
                    it.id,
                    "${it.publicUrl}${it.fileName}"
                )
            }
        }
    }

    override suspend fun setAvatar(url: String): CompletableDataResult {
        return try {
            val requestBody = UpdateProfileAvatarRequest(
                profilePicture = url,
            )
            val result = accountService.updateProfileAvatar(
                id = accountRepository.getUserId().orEmpty(),
                requestBody = requestBody
            )
            userDataStore.saveUserAccount(user = result)
            CompletableDataResult.Success
        } catch (e: Exception) {
            Timber.e(e, "Update avatar error")
            CompletableDataResult.Failure(e)
        }
    }
}
