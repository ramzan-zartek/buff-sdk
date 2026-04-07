package com.buffup.sdk.data.api.models.voteable

import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName

internal data class LocalisationTextColored(
    @SerializedName("localisation")
    override val language: Language,
    @SerializedName("text")
    override val text: String,
    @SerializedName("imageUrl")
    override val imageUrl: String?,
    @SerializedName("imageAltText")
    override val imageAltText: String,
    @SerializedName("linkTarget")
    override val linkTarget: String?,
    @SerializedName("backgroundColor")
    val backgroundColor: String?,
    @SerializedName("textColor")
    val textColor: String?,
) : Localisation
