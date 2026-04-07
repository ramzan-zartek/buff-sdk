package com.buffup.sdk.data.api.models.auth

import androidx.compose.runtime.Immutable

@Immutable
internal data class AuthUser(
    val credentials: AuthUserCredentials = AuthUserCredentials.empty(),
    val account: AuthUserAccount? = null,
)

internal fun AuthUser.isGuest(): Boolean {
    return credentials.refreshToken.isNullOrBlank()
}

internal fun AuthUser.hasProfile(): Boolean {
    return isGuest() || !account?.email.isNullOrBlank()
}
