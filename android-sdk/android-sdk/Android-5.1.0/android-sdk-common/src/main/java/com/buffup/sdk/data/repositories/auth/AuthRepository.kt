package com.buffup.sdk.data.repositories.auth

import com.buffup.sdk.common.TokenManager
import com.buffup.sdk.common.analytics.Analytics
import com.buffup.sdk.common.extensions.takeUnlessBlank
import com.buffup.sdk.data.api.models.auth.AuthUser
import com.buffup.sdk.data.api.models.auth.AuthUserCredentials
import com.buffup.sdk.data.api.models.auth.ExchangeTokenRequest
import com.buffup.sdk.data.api.models.auth.SignInAnonymouslyRequest
import com.buffup.sdk.data.api.models.auth.SignInEmailRequest
import com.buffup.sdk.data.api.models.auth.VerifyEmailOTPRequest
import com.buffup.sdk.data.api.models.auth.VerifyEmailOTPResponse
import com.buffup.sdk.data.api.services.AuthService
import com.buffup.sdk.data.api.services.TokenService
import com.buffup.sdk.data.repositories.account.AccountRepository
import com.buffup.sdk.models.BuffError
import com.buffup.sdk.models.CompletableDataResult
import java.util.UUID

internal interface AuthRepository {
    suspend fun signInUsingEmail(email: String): CompletableDataResult
    suspend fun verifyEmailOTP(
        email: String,
        oneTimePassword: String,
    ): CompletableDataResult

    suspend fun signInAnonymously(force: Boolean = false): CompletableDataResult

    suspend fun signInWithRefreshToken(refreshToken: String)

    suspend fun clearUserData()
}

internal class AuthRepositoryImpl(
    private val authService: AuthService,
    private val tokenService: TokenService,
    private val tokenManager: TokenManager,
    private val userDataStore: UserDataStore,
    private val accountRepository: AccountRepository,
    private val analytics: Analytics,
) : AuthRepository {
    override suspend fun signInUsingEmail(email: String): CompletableDataResult = try {
        val body = SignInEmailRequest(email = email)
        val response = authService.signInUsingEmail(body)
        if (response.isSuccessful) {
            CompletableDataResult.Success
        } else {
            CompletableDataResult.Failure(
                BuffError.SignInUserError(IllegalArgumentException("Invalid Email"))
            )
        }
    } catch (error: Throwable) {
        CompletableDataResult.Failure(BuffError.SignInSdkError(error))
    }

    override suspend fun verifyEmailOTP(
        email: String,
        oneTimePassword: String,
    ): CompletableDataResult = try {
        val response = authService.verifyEmailOTP(
            request = VerifyEmailOTPRequest(email = email, oneTimePassword = oneTimePassword),
        )
        storeRefreshTokenInStore(response)
        exchangeTokens(response.token)
        CompletableDataResult.Success
    } catch (error: Throwable) {
        CompletableDataResult.Failure(BuffError.SignInSdkError(error))
    }

    override suspend fun signInAnonymously(force: Boolean): CompletableDataResult {
        return if (force) {
            createOpaqueIdAndLogin()
        } else {
            val userData: AuthUser = userDataStore.getUserData()
            userData.account?.let {
                CompletableDataResult.Success
            } ?: createOpaqueIdAndLogin()
        }
    }

    private suspend fun createOpaqueIdAndLogin(): CompletableDataResult {
        val opaqueId = userDataStore.getOpaqueID() ?: let {
            val generatedId = UUID.randomUUID().toString()
            userDataStore.storeOpaqueID(generatedId)
            generatedId
        }
        return try {
            val response = authService.signInAnonymously(
                request = SignInAnonymouslyRequest(opaqueID = opaqueId),
            )
            storeRefreshTokenInStore(
                with(response) {
                    VerifyEmailOTPResponse(token, userID, expiresAt, createdAt)
                }
            )
            exchangeTokens(response.token)
            accountRepository.requestAccount(true)
            CompletableDataResult.Success
        } catch (error: Throwable) {
            CompletableDataResult.Failure(BuffError.SignInSdkError(error))
        }
    }

    private suspend fun exchangeTokens(token: String) {
        val response = tokenService.exchangeRefreshToken(ExchangeTokenRequest(token)).execute()
        val body = response.body()
        tokenManager.setToken(
            token = body?.token,
            updatedAt = System.currentTimeMillis()
        )
        userDataStore.mergeUserAccount {
            copy(
                id = tokenManager.uuid?.takeUnlessBlank() ?: id,
                displayName = tokenManager.displayName?.takeUnlessBlank()
                    ?: displayName,
                avatarURL = tokenManager.profilePicture?.takeUnlessBlank()
                    ?: avatarURL,
                passportID = tokenManager.passportID?.takeUnlessBlank()
                    ?: passportID,
            )
        }
    }

    private suspend fun storeRefreshTokenInStore(response: VerifyEmailOTPResponse) {
        userDataStore.saveUserCredentials(
            user = AuthUserCredentials(
                refreshToken = response.token,
                uuid = response.userID,
                createdAt = response.createdAt.millis,
                expiresAt = response.expiresAt.millis,
            ),
        )
    }

    override suspend fun signInWithRefreshToken(refreshToken: String) {
        userDataStore.saveUserCredentials(
            user = AuthUserCredentials(
                refreshToken = refreshToken,
                uuid = null,
                expiresAt = null
            )
        )
        accountRepository.requestAccount(true)
    }

    override suspend fun clearUserData() {
        userDataStore.clearUserData()
    }
}
