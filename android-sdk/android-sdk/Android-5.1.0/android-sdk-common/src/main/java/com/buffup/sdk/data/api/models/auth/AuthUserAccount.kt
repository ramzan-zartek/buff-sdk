package com.buffup.sdk.data.api.models.auth

import androidx.compose.runtime.Immutable
import com.buffup.sdk.data.api.models.account.Account
import com.buffup.sdk.data.api.models.account.StandingUserAccount
import com.google.gson.annotations.SerializedName

@Immutable
internal data class AuthUserAccount(
    @SerializedName("id") override val id: String = "",
    @SerializedName("opaqueID") override val opaqueID: String? = "",
    @SerializedName("passportID") override val passportID: String? = "",
    @SerializedName("email") override val email: String? = null,
    @SerializedName("displayName") override val displayName: String = "",
    @SerializedName("firstName") override val firstName: String = "",
    @SerializedName("lastName") override val lastName: String = "",
    @SerializedName("country") override val country: String? = "",
    @SerializedName("profilePicture") override val avatarURL: String? = null,
    @SerializedName("moderated") override val moderated: Boolean = false,
) : Account()

internal fun AuthUserAccount.toStandingUserAccount(): StandingUserAccount {
    return StandingUserAccount(
        id,
        displayName,
        opaqueID,
        email,
        passportID,
        firstName,
        lastName,
        country,
        avatarURL
    )
}
