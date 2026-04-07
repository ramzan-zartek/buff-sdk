package com.buffup.sdk.data.api.models

import com.google.gson.annotations.SerializedName

internal data class DataResponse<T>(

    @SerializedName("data") val data: T

)
