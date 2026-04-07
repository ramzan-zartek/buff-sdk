package com.android.tvapp.model

data class StreamListingConfig(
    val showAllStreams: Boolean,
    val streams: List<StreamConfigItem>
)

data class StreamConfigItem(
    val description: String,
    val imageURL: String,
    val isVOD: Boolean,
    val logoImageURL: String,
    val streamID: String,
    val title: String,
    val videoURL: String,
    val useLocalFile: Boolean
)

fun StreamConfigItem.toStreamState(): StreamState {
    return if (this.isVOD) {
        StreamFinished(
            id = streamID,
            title = title,
            description = description,
            imageURL = imageURL,
            logoImageURL = logoImageURL,
            videoURL = videoURL,
            useLocalFile = useLocalFile
        )
    } else {
        StreamLive(
            id = streamID,
            title = title,
            description = description,
            imageURL = imageURL,
            logoImageURL = logoImageURL,
            videoURL = videoURL,
            useLocalFile = useLocalFile
        )
    }
}
