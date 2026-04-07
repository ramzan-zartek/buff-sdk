package com.buffup.sdk.data.repositories.account

import com.buffup.sdk.common.extensions.tryAsApiError
import com.buffup.sdk.data.api.models.account.StandingUserAccount
import com.buffup.sdk.data.api.models.account.UpdateDisplayNameRequest
import com.buffup.sdk.data.api.models.auth.AuthUser
import com.buffup.sdk.data.api.models.auth.VerifyEmailOTPRequest
import com.buffup.sdk.data.api.models.auth.hasProfile
import com.buffup.sdk.data.api.services.AccountService
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.models.CompletableDataResult
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import timber.log.Timber
import java.io.File

internal interface AccountRepository {
    fun getUser(): StateFlow<AuthUser>
    fun getUserId(): String?
    suspend fun requestAccount(force: Boolean = false)
    suspend fun updateDisplayName(displayName: String): CompletableDataResult
    suspend fun updateEmail(email: String, oneTimePassword: String): CompletableDataResult
    suspend fun updateAvatar(file: File): CompletableDataResult

    suspend fun getUsersFromIds(userIds: List<String>): List<StandingUserAccount>
}

internal class AccountRepositoryImpl(
    private val accountService: AccountService,
    private val userDataStore: UserDataStore,
    private val gson: Gson,
) : AccountRepository {
    private val userState: MutableStateFlow<AuthUser> = MutableStateFlow(AuthUser())
    private val job: Job = Job()
    private val scopeIO = CoroutineScope(context = job + Dispatchers.IO)

    init {
        observeUserData()
    }

    private fun observeUserData() {
        scopeIO.launch {
            userDataStore.loadUserData().catch { ex ->
                Timber.e(ex)
            }.collect { user ->
                userState.value = user
                if (!user.hasProfile()) {
                    requestAccount(force = false)
                }
            }
        }
    }

    override fun getUser(): StateFlow<AuthUser> = userState
    override fun getUserId(): String? {
        val user = userState.value
        return user.credentials.uuid ?: user.account?.id
    }

    override suspend fun requestAccount(force: Boolean) {
        try {
            val userId = getUserId()
            if (!userId.isNullOrBlank() && (force || !userState.value.hasProfile())) {
                val response = accountService.getUserProfilePrivate()
                userDataStore.saveUserAccount(user = response)
            }
        } catch (error: Throwable) {
            Timber.e(error, "Fetch account error")
        }
    }

    override suspend fun updateDisplayName(displayName: String): CompletableDataResult = try {
        val requestBody = UpdateDisplayNameRequest(
            displayName = displayName,
        )
        val response = accountService.updateDisplayName(
            id = getUserId().orEmpty(),
            requestBody = requestBody,
        )
        userDataStore.saveUserAccount(user = response)
        CompletableDataResult.Success
    } catch (error: Throwable) {
        Timber.e(error, "Update username error")
        CompletableDataResult.Failure(error)
    }

    override suspend fun updateEmail(
        email: String,
        oneTimePassword: String,
    ): CompletableDataResult = try {
        val requestBody = VerifyEmailOTPRequest(
            email = email,
            oneTimePassword = oneTimePassword,
        )
        accountService.updateEmail(
            id = getUserId().orEmpty(),
            requestBody = requestBody,
        )
        userDataStore.mergeUserAccount { copy(email = email) }
        CompletableDataResult.Success
    } catch (error: Throwable) {
        Timber.e(error, "Update email error")
        CompletableDataResult.Failure(error)
    }

    override suspend fun updateAvatar(file: File): CompletableDataResult = try {
        val requestBody = file.asRequestBody(FORM_DATA_MEDIA_TYPE.toMediaTypeOrNull())
        val multipartBody =
            MultipartBody.Part.createFormData(FORM_DATA_NAME, file.name, requestBody)
        accountService.updatePhoto(multipartBody)
        CompletableDataResult.Success
    } catch (error: Throwable) {
        Timber.e(error, "Update avatar error")
        CompletableDataResult.Failure(error.tryAsApiError(gson))
    }

    override suspend fun getUsersFromIds(userIds: List<String>): List<StandingUserAccount> {
        return accountService.getUsers(ids = userIds.joinToString(separator = ","))
    }

    companion object {
        private const val FORM_DATA_MEDIA_TYPE = "multipart/form-data"
        private const val FORM_DATA_NAME = "image"
    }
}
