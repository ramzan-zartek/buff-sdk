package com.buffup.sdk.ui.compose.buff.common

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.annotation.FloatRange
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BadgeType
import com.buffup.sdk.models.buffs.Sponsor
import com.buffup.sdk.ui.compose.PreviewUtils
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.asAndroidBitmapOrNull
import com.buffup.sdk.ui.compose.common.IntPosition
import com.buffup.sdk.ui.compose.common.SizeDp
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.theme.isInPortraitMode
import dev.shreyaspatil.capturable.Capturable
import dev.shreyaspatil.capturable.controller.rememberCaptureController

private const val SPONSOR_OVERLAP_DEFAULT = 0.35F

@Composable
internal fun sponsorBuffBackground(
    default: Modifier = Modifier,
    background: @Composable (modifier: Modifier, content: @Composable (() -> Unit)) -> Unit,
): @Composable (size: SizeDp?, content: @Composable (() -> Unit)) -> Unit {
    return { size, content ->
        val modifier = if (size == null) default
        else Modifier
            .width(size.width)
            .height(size.height)
        background(modifier, content)
    }
}

@Composable
internal fun SponsorBuff(
    sponsor: Sponsor?,
    sponsorBottomMargin: Dp = 0.dp,
    badges: List<Badge> = emptyList(),
    background: @Composable (size: SizeDp?, content: @Composable (() -> Unit)) -> Unit,
    content: @Composable () -> Unit,
    bannerContent: (@Composable (modifier: Modifier) -> Unit)? = null,
    bannerWidth: Dp? = null,
    shareButtonIsVisible: Boolean = true,
    onShareClicked: (() -> Unit)? = null,
    onScreenshotCaptured: ((bitmap: Bitmap?) -> Unit)? = null,
    onSignUpClick: (() -> Unit)? = null
) {
    var isInitial by remember { mutableStateOf(true) }

    val captureController = rememberCaptureController()

    LaunchedEffect(shareButtonIsVisible) {
        if (!isInitial) {
            if (!shareButtonIsVisible) {
                captureController.capture()
            }
        } else {
            isInitial = false
        }
    }
    Capturable(
        controller = captureController,
        onCaptured = { bitmap, _ ->
            onScreenshotCaptured?.invoke(bitmap?.asAndroidBitmapOrNull())
        }
    ) {
        val badgesComposable = @Composable {
            Badges(badges, shareButtonIsVisible, onShareClicked, onSignUpClick)
        }
        when {
            sponsor == null -> {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                ) {
                    badgesComposable()
                    bannerContent?.let {
                        SameHeightComposables {
                            background(size = null, content = content)
                            it.invoke(Modifier)
                        }
                    } ?: background(size = null, content = content)
                }
            }
            isInPortraitMode() -> {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.wrapContentSize(),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        SponsorComponent(sponsor = sponsor, size = SizeDp(104.dp))
                        badgesComposable()
                    }
                    bannerContent?.let {
                        SameHeightComposables {
                            background(size = null, content = content)
                            it.invoke(Modifier)
                        }
                    } ?: background(size = null, content = content)
                }
            }
            else -> {
                SponsorOverlap(
                    content = { content() },
                    background = { size ->
                        background(size = size, content = {})
                    },
                    sponsor = { size ->
                        SponsorComponent(sponsor = sponsor, size = size)
                    },
                    badges = {
                        badgesComposable()
                    },
                    bannerContent = {
                        bannerContent?.invoke(
                            Modifier.height(it.height)
                        )
                    },
                    bannerWidth = bannerWidth,
                    overlapPercentage = SPONSOR_OVERLAP_DEFAULT,
                    sponsorBottomMargin = sponsorBottomMargin,
                    contentMarginVertical = dimensionResource(id = R.dimen.sponsor_content_vertical_alignment)
                )
            }
        }
    }
}

@Composable
internal fun SponsorOverlap(
    content: @Composable () -> Unit,
    background: @Composable (size: SizeDp) -> Unit,
    sponsor: @Composable (size: SizeDp) -> Unit,
    badges: @Composable () -> Unit,
    bannerContent: (@Composable (size: SizeDp) -> Unit)?,
    bannerWidth: Dp?,
    @FloatRange(from = 0.0, to = 1.0) overlapPercentage: Float,
    sponsorHorizontalAlignment: HorizontalAlignment = HorizontalAlignment.LEFT,
    sponsorBottomMargin: Dp,
    contentMarginVertical: Dp
) {
    SubcomposeLayout { constraints ->
        val mainContent = subcompose(BuffSlot.CONTENT, content).map {
            it.measure(constraints)
        }
        val mainContentSize = mainContent.fold(IntSize.Zero) { currentMax, placeable ->
            IntSize(
                width = maxOf(currentMax.width, placeable.width),
                height = maxOf(currentMax.height, placeable.height),
            )
        }

        val badgesMeasurable = subcompose(BuffSlot.BADGES, badges).map {
            it.measure(constraints)
        }
        val badgesSize = badgesMeasurable.fold(IntSize.Zero) { currentMax, placeable ->
            IntSize(
                width = maxOf(currentMax.width, placeable.width),
                height = maxOf(currentMax.height, placeable.height),
            )
        }

        val sponsorSize = SizeDp(
            width = mainContentSize.height.toDp() + (contentMarginVertical * 2) - sponsorBottomMargin,
        )
        val sponsorWidthPx = sponsorSize.width.roundToPx()

        val backgroundStartPx = (sponsorSize.width * (1F - overlapPercentage)).roundToPx()

        val bannerSize = SizeDp(
            width = bannerWidth ?: 0.dp,
            height = mainContentSize.height.toDp(),
        )

        val totalSize = IntSize(
            width = sponsorWidthPx + mainContentSize.width + bannerSize.width.roundToPx(),
            height = maxOf(
                (mainContentSize.height + badgesSize.height),
                sponsorSize.height.roundToPx()
            ),
        )
        val contentMarginVerticalPx = contentMarginVertical.roundToPx()

        val backgroundSize = SizeDp(
            width = (totalSize.width - backgroundStartPx - bannerSize.width.roundToPx()).toDp(),
            height = mainContentSize.height.toDp(),
        )

        val backgroundPlacement: IntPosition
        val contentPlacement: IntPosition
        val sponsorPlacement: IntPosition
        val badgePlacement: IntPosition
        var bannerPlacement: IntPosition? = null
        when (sponsorHorizontalAlignment) {
            HorizontalAlignment.LEFT,
            HorizontalAlignment.UNSPECIFIED -> {
                backgroundPlacement = IntPosition(
                    x = backgroundStartPx, y = contentMarginVerticalPx + badgesSize.height
                )
                contentPlacement = backgroundPlacement.copy(x = sponsorWidthPx)
                sponsorPlacement = IntPosition(x = 0, y = badgesSize.height)
                badgePlacement = IntPosition(x = sponsorWidthPx, y = contentMarginVerticalPx)
                bannerPlacement = IntPosition(
                    x = backgroundStartPx + backgroundSize.width.roundToPx(),
                    y = backgroundPlacement.y
                )
            }
            HorizontalAlignment.RIGHT -> {
                backgroundPlacement = IntPosition(x = 0, y = contentMarginVerticalPx)
                contentPlacement = backgroundPlacement.copy()
                sponsorPlacement =
                    IntPosition(x = totalSize.width - sponsorWidthPx, y = badgesSize.height)
                badgePlacement = IntPosition(x = 0, y = 0)
            }
        }

        layout(totalSize.width, totalSize.height) {
            subcompose(BuffSlot.BACKGROUND) {
                background(backgroundSize)
            }.iterator().forEach { measurable ->
                measurable
                    .measure(constraints)
                    .placeRelative(backgroundPlacement.x, backgroundPlacement.y)
            }
            mainContent.iterator().forEach { placebale ->
                placebale.placeRelative(contentPlacement.x, contentPlacement.y)
            }
            bannerContent?.let { banner ->
                bannerPlacement?.let { placement ->
                    subcompose(BuffSlot.BANNER) {
                        banner(bannerSize)
                    }.iterator().forEach { measurable ->
                        measurable
                            .measure(constraints)
                            .placeRelative(placement.x, placement.y)
                    }
                }
            }
            subcompose(BuffSlot.SPONSOR) {
                sponsor(sponsorSize)
            }.iterator().forEach { measurable ->
                measurable
                    .measure(constraints)
                    .placeRelative(sponsorPlacement.x, sponsorPlacement.y)
            }
            badgesMeasurable.iterator().forEach {
                it.placeRelative(badgePlacement.x, badgePlacement.y)
            }
        }
    }
}

@Composable
private fun BadgeWithSpacer(
    badge: Badge,
    shareBadge: @Composable (() -> Unit)? = null,
    onSignUpClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        shareBadge?.let { share ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfoPill(
                    modifier = Modifier
                        .conditional(badge.badgeType == BadgeType.SIGN_IN) {
                            clickable {
                                onSignUpClick?.invoke()
                            }
                        },
                    badge = badge
                )
                Spacer(modifier = Modifier.width(4.dp))
                share()
            }
        } ?: run {
            InfoPill(
                modifier = Modifier
                    .conditional(badge.badgeType == BadgeType.SIGN_IN) {
                        clickable {
                            onSignUpClick?.invoke()
                        }
                    },
                badge = badge
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
    }
}

@Composable
private fun Badges(
    badges: List<Badge>,
    isShareButtonVisible: Boolean,
    onShareClicked: (() -> Unit)?,
    onSignUpClick: (() -> Unit)?
) {
    val shareChip = @Composable {
        if (isShareButtonVisible) {
            ShareChip(
                modifier = Modifier
                    .clickable {
                        onShareClicked?.invoke()
                    }
            )
        }
    }
    if (badges.isEmpty()) {
        if (isShareButtonVisible) {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                shareChip.invoke()
                Spacer(modifier = Modifier.height(3.dp))
            }
        }
    } else {
        badges.forEachIndexed { index, badge ->
            val isLast = badges.size - 1 == index
            BadgeWithSpacer(
                badge = badge,
                shareBadge = if (isLast) {
                    shareChip
                } else {
                    null
                },
                onSignUpClick = onSignUpClick
            )
        }
    }
}

@Composable
fun SameHeightComposables(content: @Composable () -> Unit) {
    Layout(
        content = content
    ) { measurables, constraints ->
        val placeable1 = measurables[0].measure(constraints)
        val placeable2 = measurables[1].measure(
            constraints.copy(
                minHeight = placeable1.height,
                maxHeight = placeable1.height
            )
        )

        layout(placeable1.width + placeable2.width, placeable1.height) {
            placeable1.placeRelative(0, 0)
            placeable2.placeRelative(placeable1.width, 0)
        }
    }
}

@Preview(group = PreviewUtils.GROUP_LIGHT_THEME, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(group = PreviewUtils.GROUP_DARK_THEME, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SponsorOverlapPreview() {
    ThemeWrapper {
        Box {
            SponsorOverlap(
                content = {
                    Box(
                        Modifier
                            .width(300.dp)
                            .height(120.dp)
                            .background(Color.Red),
                    )
                },
                background = { size ->
                    Box(
                        Modifier
                            .width(size.width)
                            .height(size.height)
                            .background(Color.Blue),
                    )
                },
                sponsor = { size ->
                    Box(
                        Modifier
                            .width(size.width)
                            .height(size.height)
                            .background(Color.Blue),
                    )
                },
                badges = {
                    Box(
                        Modifier
                            .width(50.dp)
                            .height(58.dp)
                            .background(Color.Green),
                    )
                },
                bannerContent = { size ->
                    Box(
                        Modifier
                            .height(size.height)
                            .width(100.dp)
                            .background(Color.Cyan),
                    )
                },
                bannerWidth = 100.dp,
                overlapPercentage = 0.35F,
                sponsorHorizontalAlignment = HorizontalAlignment.LEFT,
                sponsorBottomMargin = 0.dp,
                contentMarginVertical = 8.dp,
            )
        }
    }
}
