package com.buffup.sdk.ui.compose.topContainer.leaderboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getPlaceHolder
import com.buffup.sdk.models.leaderboard.StandingType
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.compose.buff.common.ImageIconPlaceholder
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.BuffTheme

@Preview
@Composable
fun LeaderboardPreview() {
    LeaderBoardItem(
        item = StandingUser.empty,
        isLoading = true,
        openProfile = {},
    )
}

@Composable
internal fun LeaderBoardItem(
    item: StandingUser,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isEditActionsEnabled: Boolean = false,
    profileIsEnabled: Boolean = true,
    isVip: Boolean = false,
    openProfile: (user: StandingUser) -> Unit,
    kickUser: ((user: StandingUser) -> Unit)? = null,
    onShareClicked: (() -> Unit)? = null
) {
    val textColor = if (item.currentUser) {
        if (isVip) {
            BuffTheme.colors.floatingPanel.vip.accent.text
        } else {
            BuffTheme.colors.floatingPanel.accent.default.text
        }
    } else {
        if (isVip) {
            BuffTheme.colors.floatingPanel.vip.default.text
        } else {
            BuffTheme.colors.floatingPanel.default.text
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = modifier
            .background(
                if (item.currentUser) {
                    if (isVip) {
                        BuffTheme.colors.floatingPanel.vip.accent.background
                    } else {
                        BuffTheme.colors.floatingPanel.accent.default.background
                    }
                } else {
                    Color.Transparent
                }
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .conditional(
                condition = profileIsEnabled,
                block = {
                    clickable(
                        onClick = {
                            openProfile.invoke(item)
                        }
                    )
                }
            )
    ) {
        LeaderBoardUserRank(
            standing = item.standing,
            position = item.position,
            isLoading = isLoading,
            textColor = textColor
        )
        Column(
            modifier = Modifier
                .weight(weight = 1F)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center,
        ) {
            LeaderBoardUserName(
                name = item.displayName,
                modifier = Modifier.weight(1F),
                isLoading = isLoading,
                textColor = textColor
            )
            LeaderBoardUserPoints(
                points = item.points,
                isLoading = isLoading,
                textColor = textColor.copy(
                    alpha = 0.64F,
                ),
            )
        }
        if (item.currentUser) {
            Box(
                modifier = Modifier
                    .background(
                        color = BuffTheme.colors.button.cta.background,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .width(67.dp)
                    .height(28.dp)
                    .clickable {
                        onShareClicked?.invoke()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier
                            .width(12.dp)
                            .height(10.dp),
                        painter = painterResource(id = R.drawable.sportbuff_ic_share),
                        contentDescription = "Share",
                        tint = BuffTheme.colors.button.cta.text
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Share",
                        style = BuffTheme.typography.buff.body.copy(
                            color = BuffTheme.colors.button.cta.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Start,
                        ),
                    )

                }
            }
        } else {
            LeaderBoardUserImage(
                image = item.avatarURL,
                isLoading = isLoading,
            )
        }
        if (isEditActionsEnabled && item.currentUser.not()) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .conditional(item.currentUser.not()) {
                        clickable {
                            kickUser?.invoke(item)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier
                        .size(14.dp),
                    painter = painterResource(id = R.drawable.sportbuff_ic_kick_user),
                    contentDescription = "remove user",
                    colorFilter = ColorFilter.tint(BuffTheme.colors.floatingPanel.icon)
                )
            }
        }
    }
}

@Composable
internal fun LeaderBoardUserRank(
    standing: StandingType,
    position: Int,
    isLoading: Boolean = false,
    textColor: Color = BuffTheme.colors.floatingPanel.default.text,
) {
    Box(
        modifier = Modifier
            .width(32.dp),
        contentAlignment = Alignment.Center
    ) {
        if (standing is StandingType.Percentile) {
            Text(
                text = dynamicStringResource(
                    R.string.leaderboard_percentageText,
                    standing.position.toString().replace(".0", "")
                ),
                style = BuffTheme.typography.sdk.title.copy(
                    color = textColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 14.sp.letterSpacingDense(times = 0.04F),
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.getPlaceHolder(isLoading)
            )
        } else {
            val rankImageDrawableResId: Int? = when (position) {
                1 -> R.drawable.sportbuff_ic_leaderboard_badge_1
                2 -> R.drawable.sportbuff_ic_leaderboard_badge_2
                3 -> R.drawable.sportbuff_ic_leaderboard_badge_3
                else -> null
            }
            if (rankImageDrawableResId != null) {
                Image(
                    painter = painterResource(id = rankImageDrawableResId),
                    contentDescription = position.toString(),
                    modifier = Modifier.getPlaceHolder(isLoading),
                    alignment = Alignment.Center
                )
            } else {
                Text(
                    text = if (position == 0) "-" else position.toString(),
                    style = BuffTheme.typography.sdk.title.copy(
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 14.sp.letterSpacingDense(times = 0.04F),
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.getPlaceHolder(isLoading),
                )
            }
        }
    }
}

@Composable
internal fun LeaderBoardUserImage(
    image: String?,
    isLoading: Boolean = false,
) {
    ImageIconPlaceholder(
        modifier = Modifier
            .size(24.dp)
            .border(width = 1.dp, color = Color(0xFFA3ACB5), shape = CircleShape)
            .background(color = Color(0xFFD1D6DE), shape = CircleShape)
            .getPlaceHolder(isLoading = isLoading, shape = CircleShape)
            .clip(CircleShape),
        painter = rememberAsyncImagePainter(
            model = ImageRequest.Builder(LocalContext.current).data(data = image ?: "")
                .apply(block = fun ImageRequest.Builder.() {
                    placeholder(R.drawable.sportbuff_ic_user_avatar)
                    error(R.drawable.sportbuff_ic_user_avatar)
                    transformations(CircleCropTransformation())
                }).build()
        ),
        contentDescription = "User Image",
        alignment = Alignment.Center,
    ) {}
}

@Composable
internal fun LeaderBoardUserName(
    name: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    textColor: Color,
) {
    Text(
        text = name,
        style = BuffTheme.typography.sdk.body.copy(
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
            lineHeight = 12.sp,
            textAlign = TextAlign.Start,
        ),
        modifier = modifier.getPlaceHolder(isLoading),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun LeaderBoardUserPoints(
    points: Int,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    textColor: Color,
) {
    Text(
        text = dynamicStringResource(id = R.string.leaderboard_multiplePoints, points),
        style = BuffTheme.typography.sdk.body.copy(
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 10.sp,
            textAlign = TextAlign.Center,
        ),
        maxLines = 1,
        softWrap = false,
        modifier = modifier.getPlaceHolder(isLoading),
    )
}
