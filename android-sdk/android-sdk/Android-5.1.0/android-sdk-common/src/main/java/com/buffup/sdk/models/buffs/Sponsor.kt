package com.buffup.sdk.models.buffs

import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.models.common.Language
import com.google.gson.annotations.SerializedName

internal data class Sponsor(
    @SerializedName("localisation")
    override val language: Language,
    @SerializedName("text")
    override val text: String,
    @SerializedName("imageUrl")
    override val imageUrl: String?,
    @SerializedName("imageAltText")
    override val imageAltText: String?,
    @SerializedName("linkTarget")
    override val linkTarget: String?,
    var didClickLink: Boolean = false,
) : Localisation

internal data class SponsorWrapper(
    @SerializedName("localisations")
    val localisations: List<Sponsor>,
)
