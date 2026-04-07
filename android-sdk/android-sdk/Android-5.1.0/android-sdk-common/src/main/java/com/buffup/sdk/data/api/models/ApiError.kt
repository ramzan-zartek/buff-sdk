package com.buffup.sdk.data.api.models

import com.google.gson.annotations.SerializedName

internal data class ApiError(

    @SerializedName("id") val id: String,
    @SerializedName("error") val error: String,
    @SerializedName("validations_errors") val validationsError: List<String>?,
    @SerializedName("statusCode") val statusCode: Int,
    @SerializedName("statusMessage") val statusMessage: String

) : Throwable("apiError")
