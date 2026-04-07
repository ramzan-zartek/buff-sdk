package com.buffup.sdk.data.api.models.account

import androidx.compose.runtime.Immutable
import com.google.gson.annotations.SerializedName

@Immutable
internal data class StandingUserAccount(
    @SerializedName("id") val id: String = "",
    @SerializedName("displayName") val displayName: String = "",
    @SerializedName("opaqueID") val opaqueID: String? = "",
    @SerializedName("email") val email: String? = null,
    @SerializedName("passportID") val passportID: String? = null,
    @SerializedName("firstName") val firstName: String? = null,
    @SerializedName("lastName") val lastName: String? = null,
    @SerializedName("country") val country: String? = null,
    @SerializedName("profilePicture") val profilePicture: String? = null,
)
