package com.buffup.sdk.common.extensions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import com.buffup.sdk.R
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.BadgeType
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.buffs.data.BuffCompiled.Companion.ANIMATION_DELAY
import com.buffup.sdk.ui.buffs.data.BuffCompiled.Companion.ANSWER_DELAY
import com.buffup.sdk.ui.buffs.data.BuffCompiled.Companion.API_CALL_DELAY
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.hasContent
import com.buffup.sdk.ui.theme.BuffTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.joda.time.DateTime

internal fun AnyBuffCompiled.isLive(
    now: DateTime,
): Boolean {
    return attributes.closesAt?.minusSeconds(
        attributes.displayDurationSeconds + API_CALL_DELAY + ANSWER_DELAY + ANIMATION_DELAY
    )?.isBefore(now) ?: false
}

internal fun AnyBuffCompiled.isQuestion(): Boolean {
    return metadata.buffStatus == BuffStatus.QUESTION
}

internal fun AnyBuffCompiled.isAnnouncement(): Boolean {
    return metadata.buffStatus == BuffStatus.ANNOUNCEMENT
}

internal fun AnyBuffCompiled.showAt(): DateTime? {
    return when (metadata.buffStatus) {
        BuffStatus.QUESTION -> attributes.opensAt
        BuffStatus.EXPIRED_REPORT -> attributes.closesAt
        BuffStatus.ANSWER_REPORT -> attributes.resolvesAt
        BuffStatus.ANNOUNCEMENT -> attributes.opensAt
        BuffStatus.STREAM_WINNER_ANNOUNCEMENT -> attributes.opensAt
    }
}

internal fun AnyBuffCompiled.showVodAt(): Long? {
    return when (metadata.buffStatus) {
        BuffStatus.QUESTION -> attributes.openedAtSeconds
        BuffStatus.EXPIRED_REPORT -> attributes.closedAtSeconds
        BuffStatus.ANSWER_REPORT -> attributes.resolvedAtSeconds
        BuffStatus.ANNOUNCEMENT -> attributes.openedAtSeconds
        BuffStatus.STREAM_WINNER_ANNOUNCEMENT -> attributes.openedAtSeconds
    }
}

@Composable
internal fun getBonusPointsBadge(bonusPoints: Int?): Badge? {
    return bonusPoints?.let {
        Badge(
            prefix = ColoredText(
                text = dynamicStringResource(id = R.string.buff_plusPoints, it),
                color = BuffTheme.colors.infoPill.semantic.success
            ),
            suffix = ColoredText(
                text = dynamicStringResource(id = R.string.buff_bonusTimePoints),
                color = BuffTheme.colors.infoPill.default.text
            )
        )
    }
}

@Composable
internal fun getHurryUpBadge(): Badge {
    return Badge(
        prefix = ColoredText(
            text = dynamicStringResource(id = R.string.buff_hurryUp),
            color = BuffTheme.colors.infoPill.default.text
        )
    )
}

@Composable
internal fun getSignUpBadge(signUpMessage: String?): Badge {
    return Badge(
        prefix = ColoredText(
            text = if (!signUpMessage.isNullOrEmpty()) {
                signUpMessage
            } else {
                dynamicStringResource(id = R.string.settings_signUp)
            },
            color = BuffTheme.colors.infoPill.action,
        ),
        suffix = if (signUpMessage != null) {
            null
        } else {
            ColoredText(
                text = dynamicStringResource(id = R.string.auth_signUpToEarn),
                color = BuffTheme.colors.infoPill.action,
            )
        },
        badgeType = BadgeType.SIGN_IN
    )
}

internal fun generateBuffBadges(
    bonusPointsBadge: Badge?,
    hurryUpBadge: Badge?,
    signUpBadge: Badge?,
    coroutineScope: CoroutineScope,
    badgesState: MutableState<List<Badge>>,
    headerBadges: List<Badge>
) {
    val badgesList = mutableListOf<Badge>()
    val badges = badgesState.value
    signUpBadge?.let {
        badgesList.add(it)
    } ?: run {
        bonusPointsBadge?.let(badgesList::add)
        hurryUpBadge?.let(badgesList::add)
    }
    if (badges.isEmpty() || badgesList.isEmpty()) {
        headerBadges.firstOrNull()?.takeIf { it.hasContent() }?.let { buffTypeBadge ->
            if (signUpBadge == null && bonusPointsBadge == null) {
                badgesList.add(buffTypeBadge)
                headerBadges.getOrNull(1)?.let { specialBadge ->
                    coroutineScope.launch {
                        delay(3000L)
                        val newList = ArrayList(badgesList)
                        newList.removeLast()
                        newList.add(specialBadge)
                        badgesState.value = newList
                    }
                }
            }
            badgesState.value = badgesList
        } ?: run {
            badgesState.value = badgesList
        }
    } else {
        badgesState.value = badgesList
    }
}
