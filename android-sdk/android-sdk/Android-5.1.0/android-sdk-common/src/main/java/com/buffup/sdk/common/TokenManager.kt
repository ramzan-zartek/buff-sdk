package com.buffup.sdk.common

import com.auth0.android.jwt.DecodeException
import com.auth0.android.jwt.JWT
import com.buffup.sdk.ui.log.BuffLogger
import timber.log.Timber
import java.util.concurrent.TimeUnit

internal interface TokenManager {
    val lastRefreshedAt: Long
    val expirationTime: Long?
    val uuid: String?
    val displayName: String?
    val profilePicture: String?
    val passportID: String?

    fun clearToken()
    fun getTokenHeader(): String?
    fun setToken(token: String?, updatedAt: Long)
    fun isTokenValid(): Boolean
    fun isTokenExpired(): Boolean
}

internal class JWTTokenManager : TokenManager {
    private var decoder: JWT? = null
    private var source: String? = null
    override var lastRefreshedAt: Long = 0
        private set

    override val expirationTime: Long?
        get() = decoder?.expiresAt?.time
    override val uuid: String?
        get() = decoder?.getClaim("uuid")?.asString()
    override val displayName: String?
        get() = decoder?.getClaim("display_name")?.asString()
    override val profilePicture: String?
        get() = decoder?.getClaim("profile_picture")?.asString()
    override val passportID: String?
        get() = decoder?.getClaim("passportID")?.asString()

    override fun clearToken() {
        decoder = null
        source = null
        lastRefreshedAt = 0
    }

    override fun getTokenHeader(): String? {
        return source?.let { token -> "$BEARER_TOKEN_PREFIX$token" }
    }

    override fun setToken(token: String?, updatedAt: Long) {
        try {
            if (!token.isNullOrBlank() && validateToken(token = token)) {
                decoder = JWT(token)
                source = token
                lastRefreshedAt = updatedAt
            } else clearToken()
        } catch (ex: DecodeException) {
            Timber.e(ex)
            clearToken()
        }
    }

    override fun isTokenValid(): Boolean = !isTokenExpired()

    override fun isTokenExpired(): Boolean {
        BuffLogger.log("TokenManager: Checking if token is expired")
        if (decoder == null) {
            BuffLogger.log("TokenManager: Token is expired")
            return true
        }

        val currentTimeMillis = System.currentTimeMillis()
        val expiresAt = expirationTime
        return (if (expiresAt == null) {
            val timeSinceLastRefresh = currentTimeMillis - lastRefreshedAt
            timeSinceLastRefresh >= JWT_TOKEN_EXPIRY_FALLBACK_THRESHOLD
        } else {
            currentTimeMillis >= expiresAt
        }).apply {
            if (this) {
                BuffLogger.log("TokenManager: Token is expired")
            }
        }
    }

    companion object {
        private val JWT_TOKEN_EXPIRY_FALLBACK_THRESHOLD = TimeUnit.MINUTES.toMillis(10)
        private const val BEARER_TOKEN_PREFIX = "Bearer "

        private fun validateToken(token: String): Boolean {
            // Check expire if needed
            // (parseExpirationTime(token = data) ?: 0) > System.currentTimeMillis()
            // And log expiration
            // Timber.e(BuffError.UserTokenExpired)
            return true
        }

        private fun parseExpirationTime(token: String): Long? = try {
            JWT(token).expiresAt?.time
        } catch (ex: DecodeException) {
            Timber.e(ex)
            null
        }
    }
}
