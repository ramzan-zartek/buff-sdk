package com.buffup.sdk.data.api.models.config

import com.google.gson.annotations.SerializedName

internal data class Visibility(
    @SerializedName("editProfile")
    val editProfile: Boolean,
    @SerializedName("hideLeaderBoardPictures")
    val hideLeaderBoardPictures: Boolean
)
