package com.buffup.sdk.data.api.interceptors

import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.Constants.Koin.TOKEN_SERVICE
import com.buffup.sdk.common.Constants.Network.HEADER_AUTHORIZATION
import com.buffup.sdk.common.TokenManager
import com.buffup.sdk.common.extensions.hasAnnotation
import com.buffup.sdk.common.extensions.takeUnlessBlank
import com.buffup.sdk.data.api.SkipRefreshToken
import com.buffup.sdk.data.api.UserAuthHeader
import com.buffup.sdk.data.api.models.auth.AuthUserCredentials
import com.buffup.sdk.data.api.models.auth.ExchangeTokenRequest
import com.buffup.sdk.data.api.services.TokenService
import com.buffup.sdk.data.repositories.auth.AuthRepository
import com.buffup.sdk.data.repositories.auth.UserDataStore
import com.buffup.sdk.di.BuffKoinComponent
import com.buffup.sdk.ui.log.BuffLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.koin.core.component.inject
import org.koin.core.qualifier.qualifier
import timber.log.Timber
import java.net.HttpURLConnection
import java.util.concurrent.TimeUnit

internal class RefreshTokenInterceptor : Interceptor, BuffKoinComponent {
    private val userDataStore by inject<UserDataStore>()
    private val tokenService by inject<TokenService>(qualifier = qualifier(TOKEN_SERVICE))
    private val tokenManager by inject<TokenManager>()
    private val authRepository by inject<AuthRepository>()

    private val lock = Any()
    private val job: Job = Job()
    private val scopeIO = CoroutineScope(context = job + Dispatchers.IO)

    private var credentials: AuthUserCredentials? = null

    init {
        observeAuthenticationCredentials()
    }

    private fun observeAuthenticationCredentials() {
        scopeIO.launch {
            userDataStore.loadUserCredentials().catch { ex ->
                Timber.e(ex)
            }.collect { data ->
                credentials = data
            }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request: Request = chain.request()
        val requestBuilder = request.newBuilder()

        val response = if (credentials != null &&
            request.hasAnnotation(UserAuthHeader::class.java)
        ) {
            validateRefreshToken(requestBuilder)
            val response = chain.proceed(requestBuilder.build())
            if (request.hasAnnotation(SkipRefreshToken::class.java)) {
                response
            } else {
                when (response.code) {
                    HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        BuffLogger.log("RefreshTokenInterceptor: Initial response 401")
                        if (refreshJWTToken()) {
                            response.close()
                            addAuthorizationToken(requestBuilder, tokenManager.getTokenHeader())
                            chain.proceed(requestBuilder.build())
                        } else {
                            null
                        }
                    }
                    else -> null
                } ?: response
            }
        } else {
            chain.proceed(requestBuilder.build())
        }

        if (response.code == HttpURLConnection.HTTP_UNAUTHORIZED) {
            if (!BuffSdk.isAnonymousLoginEnabled) {
                signOutUser()
            } else {
                scopeIO.launch {
                    authRepository.signInAnonymously(true)
                }
            }
        }
        return response
    }

    private fun validateRefreshToken(requestBuilder: Request.Builder) {
        if (!tokenManager.isTokenExpired() || refreshJWTToken()) {
            val tokenHeader = tokenManager.getTokenHeader()
            Timber.d("TOKEN_HEADER = $tokenHeader")
            addAuthorizationToken(requestBuilder, tokenManager.getTokenHeader())
        }
    }

    private fun addAuthorizationToken(requestBuilder: Request.Builder, token: String?) {
        if (!token.isNullOrBlank()) {
            requestBuilder.removeHeader(HEADER_AUTHORIZATION)
            requestBuilder.addHeader(HEADER_AUTHORIZATION, token)
        }
    }

    private fun canRequestJWTToken(): Boolean {
        BuffLogger.log("RefreshTokenInterceptor: Checking if token can be requested")
        if (tokenManager.isTokenExpired()) {
            BuffLogger.log("RefreshTokenInterceptor: Token is expired")
            return true
        }

        val currentTimeMillis = System.currentTimeMillis()
        val jwtTokenThreshold = currentTimeMillis - tokenManager.lastRefreshedAt
        val credentialsExpiresAt = credentials?.expiresAt
        return (!credentials?.refreshToken.isNullOrBlank() &&
                (credentialsExpiresAt == null || currentTimeMillis < credentialsExpiresAt) &&
                jwtTokenThreshold >= JWT_TOKEN_REFRESH_THRESHOLD).apply {
            BuffLogger.log("RefreshTokenInterceptor: canRequestJWTToken = $this")
            if (!this) {
                BuffLogger.log("${credentials?.refreshToken.isNullOrBlank()} $credentialsExpiresAt $currentTimeMillis $jwtTokenThreshold")
            }
        }
    }

    private fun signOutUser() {
        BuffLogger.log("RefreshTokenInterceptor: Signing-out")
        tokenManager.clearToken()
        scopeIO.launch {
            userDataStore.clearUserData()
        }
    }

    private fun refreshJWTToken(): Boolean {
        val refreshToken = credentials?.refreshToken ?: run {
            BuffLogger.log("Token can't be refreshed: $credentials ${credentials?.refreshToken}")
            return false
        }
        BuffLogger.log("RefreshTokenInterceptor: Refreshing token...")

        synchronized(lock) {
            if (canRequestJWTToken()) {
                val requestTime = System.currentTimeMillis()
                try {
                    val response = tokenService.exchangeRefreshToken(
                        request = ExchangeTokenRequest(
                            refreshToken = refreshToken,
                        )
                    ).execute()
                    if (response.isSuccessful) {
                        val body = response.body()
                        tokenManager.setToken(
                            token = body?.token,
                            updatedAt = requestTime,
                        )
                        scopeIO.launch {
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
                        BuffLogger.log("RefreshTokenInterceptor: refresh token successful")
                        return tokenManager.isTokenValid()
                    } else when (response.code()) {
                        HttpURLConnection.HTTP_UNAUTHORIZED,
                        HttpURLConnection.HTTP_BAD_REQUEST -> {
                            BuffLogger.log("RefreshTokenInterceptor: Refershing failed ${response.code()}")
                            signOutUser()
                        }
                    }
                } catch (ex: Exception) {
                    BuffLogger.log("RefreshTokenInterceptor: refresh token exception")
                    Timber.e(ex)
                }
            }
            return false
        }
    }

    private companion object {
        val JWT_TOKEN_REFRESH_THRESHOLD = TimeUnit.SECONDS.toMillis(30)
    }
}
