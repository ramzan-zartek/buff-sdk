package com.buffup.sdk.ui.buffs.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.announcement.AnnouncementLocalisationContent
import com.buffup.sdk.data.api.models.common.Localisation
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.models.buffs.*
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.ui.compose.buff.common.card.ExpandableValue
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Dimens

internal class AnnouncementBuffCompiled(
    attributes: DefaultBuffAttributes,
    metadata: BuffMetadata,
    data: AnnouncementContent,
) : BuffCompiled<DefaultBuffAttributes, AnnouncementContent, DefaultCompilerParams, AnnouncementCompiled>(
    attributes = attributes,
    metadata = metadata,
    data = data,
) {
    override fun clone() = AnnouncementBuffCompiled(
        attributes = attributes.copy(),
        metadata = metadata.copy(),
        data = data.copy(),
    )

    @Composable
    override fun assemble(params: DefaultCompilerParams): AnnouncementCompiled {
        return AnnouncementBuffCompiler.assemble(builder = this, params = params)
    }

    override fun question(): String = _compiled?.question?.text ?: super.question()
}

internal data class AnnouncementCompiled(
    override val language: Language,
    val containerCardWidth: ExpandableValue<Dp>,
    val shouldShowSmallCard: Boolean,
    val headerBadge: Badge?,
    val sponsor: Sponsor?,
    val author: Localisation?,
    val question: AnnouncementLocalisationContent,
    val bannerImageURL: String?,
    val isBannerVisible: Boolean,
    val actionButtonTextLocalised: String?
) : CompilerResult()

private object AnnouncementBuffCompiler {
    @Composable
    fun assemble(
        builder: AnnouncementBuffCompiled,
        params: DefaultCompilerParams,
    ): AnnouncementCompiled {
        val content = builder.data.question.resolve(params.language)
        val shouldShowSmallCard = content.text.length <= 38
        val isBannerVisible = content.imageUrl.isNullOrBlank()
        val containerWidthCollapsed = calculateContainerWidth(
            shouldShowSmallCard,
            isBannerVisible,
            BuffTheme.dimens
        )
        val containerWidthExpanded = calculateContainerWidth(
            shouldShowSmallCard,
            isBannerVisible,
            BuffTheme.dimensForExpandedBuff
        )
        return AnnouncementCompiled(
            language = params.language,
            containerCardWidth = ExpandableValue(
                collapsed = containerWidthCollapsed,
                expanded = containerWidthExpanded
            ),
            shouldShowSmallCard = shouldShowSmallCard,
            headerBadge = builder.data.headerBadge,
            sponsor = builder.data.sponsor.takeIfNotEmpty()?.resolve(params.language),
            author = builder.data.author?.resolve(params.language),
            question = content,
            bannerImageURL = content.imageUrl,
            isBannerVisible = isBannerVisible,
            actionButtonTextLocalised = content.buttonText,
        )
    }
}

private fun calculateContainerWidth(
    shouldShowSmallCard: Boolean,
    isBannerVisible: Boolean,
    dimens: Dimens,
): Dp {
    val additionalWidth = if (isBannerVisible) {
        dimens.generalDimens.cardAdditionalTileWidth
    } else {
        0.dp
    }
    return if (shouldShowSmallCard) {
        dimens.generalDimens.cardWidthNormal
    } else {
        dimens.generalDimens.cardWidthLarge + additionalWidth
    }
}
