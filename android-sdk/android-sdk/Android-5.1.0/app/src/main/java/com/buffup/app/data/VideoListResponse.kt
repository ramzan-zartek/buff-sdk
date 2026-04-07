package com.buffup.app.data

import com.google.gson.annotations.SerializedName

data class VideoListResponse(
    @SerializedName("files")
    val files: List<VideoContentDto>
)

data class VideoContentDto(
    @SerializedName("title")
    val title: String,
    @SerializedName("url")
    val url: String
)