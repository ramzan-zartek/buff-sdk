package com.buffup.sdk.data.api.models.auth

internal data class AuthUserCredentials(
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long?,
    val uuid: String?,
    val refreshToken: String?,
) {
    companion object {
        fun empty() = AuthUserCredentials(
            createdAt = System.currentTimeMillis(),
            expiresAt = null,
            uuid = null,
            refreshToken = null,
        )
    }
}
