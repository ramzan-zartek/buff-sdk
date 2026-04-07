package com.android.tvapp.model

sealed class StreamState {
    abstract val id: String
    abstract val title: String
    abstract val description: String
    abstract val imageURL: String?
    abstract val isVOD: Boolean
    abstract val logoImageURL: String?
    abstract val videoURL: String
    abstract val useLocalFile: Boolean
}

data class StreamLive(
    override val id: String,
    override val title: String,
    override val description: String,
    override val imageURL: String?,
    override val isVOD: Boolean = false,
    override val logoImageURL: String?,
    override val videoURL: String,
    override val useLocalFile: Boolean
) : StreamState()

data class StreamFinished(
    override val id: String,
    override val title: String,
    override val description: String,
    override val imageURL: String?,
    override val isVOD: Boolean = true,
    override val logoImageURL: String?,
    override val videoURL: String,
    override val useLocalFile: Boolean
) : StreamState()

data class StreamFuture(
    override val id: String,
    override val title: String,
    override val description: String,
    override val imageURL: String?,
    override val isVOD: Boolean = false,
    override val logoImageURL: String?,
    override val videoURL: String,
    override val useLocalFile: Boolean
) : StreamState()
