package com.buffup.sdk.data.api.models.announcement

import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName

internal data class AnnouncementLocalisationContent(
    @SerializedName("localisation")
    override val language: Language,
    @SerializedName("text")
    override val text: String,
    @SerializedName("imageUrl")
    override val imageUrl: String?,
    @SerializedName("altText")
    override val imageAltText: String?,
    @SerializedName("linkUrl")
    override val linkTarget: String?,
    @SerializedName("buttonText")
    val buttonText: String?,
    @SerializedName("titleText")
    val titleText: String?,
) : Localisation

internal data class AnnouncementLocalisationContentWrapper(
    @SerializedName("localisations")
    val localisations: List<AnnouncementLocalisationContent>,
)
