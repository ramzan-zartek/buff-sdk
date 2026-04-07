package com.buffup.sdk.ui.component

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getDecoded
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.common.extensions.getEncoded
import com.buffup.sdk.common.extensions.toQueryMap
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.defaults.BuffButtonDefaults
import java.io.Serializable

internal interface Confirmation {
    val title: String
    val description: String
    val subTitle: String
    val positiveButtonText: String
    val negativeButtonText: String
    val neutralButtonText: String
    val destination: Destination
    val iconType: IconType?
}

internal enum class Destination {
    NONE, JOIN_GROUP
}

internal enum class IconType {
    NONE, TRIANGLE
}

internal data class ConfirmationMeta private constructor(
    override val title: String = "",
    override val subTitle: String = "",
    override val description: String = "",
    override val positiveButtonText: String = "",
    override val negativeButtonText: String = "",
    override val neutralButtonText: String = "",
    override val destination: Destination = Destination.NONE,
    override val iconType: IconType = IconType.NONE
) : Serializable, Confirmation {

    companion object {

        const val key = "confirmation"

        fun getLeaveGroupConfirmation(context: Context) = ConfirmationMeta(
            title = context.getDynamicString(R.string.friends_leaveGroup),
            description = context.getDynamicString(R.string.friends_leaveGroupConfirmation),
            positiveButtonText = "",
            negativeButtonText = context.getDynamicString(R.string.friends_leaveGroup),
            neutralButtonText = context.getDynamicString(R.string.general_cancel),
        )

        fun getDeleteGroupConfirmation(
            context: Context,
            destination: Destination = Destination.NONE
        ) = ConfirmationMeta(
            title = context.getDynamicString(R.string.friends_deleteGroup),
            description = context.getDynamicString(R.string.friends_leaveMyGroupConfirmation),
            positiveButtonText = "",
            negativeButtonText = context.getDynamicString(R.string.general_delete),
            neutralButtonText = context.getDynamicString(R.string.general_cancel),
            destination = destination
        )

        fun getDeleteGroupConfirmationWithFriends(
            context: Context,
            destination: Destination = Destination.NONE
        ) = ConfirmationMeta(
            title = context.getDynamicString(R.string.friends_deleteGroup),
            description = context.getDynamicString(R.string.friends_deleteGroupConfirmation),
            positiveButtonText = "",
            negativeButtonText = context.getDynamicString(R.string.general_delete),
            neutralButtonText = context.getDynamicString(R.string.general_cancel),
            destination = destination
        )

        fun getRefreshInviteCodeConfirmation(context: Context) = ConfirmationMeta(
            title = context.getDynamicString(R.string.friends_refreshInviteCodeTitle),
            description = context.getDynamicString(R.string.friends_refreshInviteCodeDescription),
            positiveButtonText = context.getDynamicString(R.string.friends_refreshInviteCodeButton),
            negativeButtonText = "",
            neutralButtonText = context.getDynamicString(R.string.general_cancel),
        )

        fun getKickUserFromGroupConfirmation(context: Context) = ConfirmationMeta(
            title = context.getDynamicString(R.string.friends_removeUser),
            description = context.getDynamicString(R.string.friends_removeUserDescription),
            negativeButtonText = context.getDynamicString(R.string.friends_removeUser),
            neutralButtonText = context.getDynamicString(R.string.general_cancel)
        )

        fun createEmptyConfirmation() = ConfirmationMeta(
            title = "",
            description = "",
            positiveButtonText = "",
            negativeButtonText = "",
            neutralButtonText = "",
        )

        fun getConfirmationMeta(query: String): ConfirmationMeta {
            val paramsMap = query.toQueryMap()

            return ConfirmationMeta(
                title = paramsMap.getOrElse("title") { "" }.getDecoded(),
                subTitle = paramsMap.getOrElse("subTitle") { "" }.getDecoded(),
                description = paramsMap.getOrElse("description") { "" }.getDecoded(),
                positiveButtonText = paramsMap.getOrElse("onPositiveText") { "" }.getDecoded(),
                negativeButtonText = paramsMap.getOrElse("onNegativeText") { "" }.getDecoded(),
                neutralButtonText = paramsMap.getOrElse("onNeutralText") { "" }.getDecoded(),
                destination = Destination.valueOf(paramsMap.getOrElse("destination") {
                    Destination.NONE.name
                }),
                iconType = IconType.valueOf(paramsMap.getOrElse("iconType") {
                    IconType.NONE.name
                })
            )
        }
    }

    override fun toString(): String {
        return mapOf(
            "title" to title,
            "subTitle" to subTitle,
            "description" to description,
            "onPositiveText" to positiveButtonText,
            "onNegativeText" to negativeButtonText,
            "onNeutralText" to neutralButtonText,
            "destination" to destination.name,
            "iconType" to iconType.name,
        ).map { "${it.key}=${it.value.getEncoded()}" }.joinToString("&")
    }
}

@Composable
internal fun ConfirmationBottomSheet(
    innerPadding: PaddingValues,
    confirmationMeta: ConfirmationMeta,
    onPositiveClick: () -> Unit = {},
    onNegativeClick: () -> Unit = {},
    onNeutralClick: () -> Unit = {},
) {
    ConfirmationBottomContent(
        innerPadding = innerPadding,
        confirmationActions = ConfirmationMeta.createEmptyConfirmation().copy(
            title = confirmationMeta.title,
            subTitle = confirmationMeta.subTitle,
            description = confirmationMeta.description,
            positiveButtonText = confirmationMeta.positiveButtonText,
            negativeButtonText = confirmationMeta.negativeButtonText,
            neutralButtonText = confirmationMeta.neutralButtonText,
            iconType = confirmationMeta.iconType
        ),
        onPositiveClick = onPositiveClick,
        onNegativeClick = onNegativeClick,
        onNeutralClick = onNeutralClick,
    )
}

@Composable
internal fun ConfirmationBottomContent(
    innerPadding: PaddingValues,
    confirmationActions: ConfirmationMeta,
    onPositiveClick: () -> Unit = {},
    onNegativeClick: () -> Unit = {},
    onNeutralClick: () -> Unit = {},
    onBackPressed: () -> Unit = onNeutralClick,
) {
    val backgroundShape = TopStartRoundedCornerShape()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = BuffTheme.colors.shades.black, shape = backgroundShape)
            .clip(shape = backgroundShape),
    ) {
        GradientCard(modifier = Modifier.fillMaxSize(), shape = backgroundShape) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding() + 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AlignedTitleTopBar(
                    title = confirmationActions.title,
                    titleTextAlign = TextAlign.Center,
                    onBackPressed = onBackPressed,
                )
                Column(
                    modifier = Modifier
                        .weight(1F)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ErrorIcon(confirmationActions.iconType, Modifier.weight(1F))
                    if (confirmationActions.subTitle.isNotBlank()) {
                        Text(
                            text = confirmationActions.subTitle,
                            style = BuffTheme.typography.sdk.heading.copy(
                                color = BuffTheme.colors.floatingPanel.default.text,
                                fontWeight = FontWeight.Bold
                            ),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = confirmationActions.description,
                        style = BuffTheme.typography.sdk.title.copy(
                            color = BuffTheme.colors.floatingPanel.default.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center,
                        ),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    val actionButtonTextStyle = BuffTheme.typography.sdk.button.copy(
                        color = BuffTheme.colors.button.primary.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = TextUnit.Unspecified,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (confirmationActions.positiveButtonText.isNotEmpty()) {
                        ActionButton(
                            text = confirmationActions.positiveButtonText,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            onPositiveClick.invoke()
                        }
                    }
                    if (confirmationActions.negativeButtonText.isNotEmpty()) {
                        ActionButton(
                            text = confirmationActions.negativeButtonText,
                            modifier = Modifier.fillMaxWidth(),
                            colors = BuffButtonDefaults.dangerButtonColors(),
                            textStyle = BuffButtonDefaults.dangerButtonTextStyle(),
                        ) {
                            onNegativeClick.invoke()
                        }
                    }
                    if (confirmationActions.neutralButtonText.isNotEmpty()) {
                        ActionButtonVariant(
                            text = confirmationActions.neutralButtonText,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            onNeutralClick.invoke()
                        }
                    }
                    Spacer(modifier = Modifier.weight(weight = 4F))
                }
            }
        }
    }
}

@Composable
private fun ErrorIcon(iconType: IconType, modifier: Modifier) {
    when (iconType) {
        IconType.TRIANGLE -> {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .width(67.dp)
                    .height(57.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(id = R.drawable.sportbuff_ic_error_triangle),
                    contentDescription = "Triangle",
                    colorFilter = ColorFilter.tint(BuffTheme.colors.button.danger.background)
                )
                Box(modifier = Modifier.padding(top = 8.dp)) {
                    Image(
                        modifier = Modifier
                            .width(8.dp)
                            .height(32.dp),
                        painter = painterResource(id = R.drawable.sportbuff_ic_error_exclamation),
                        contentDescription = "Exclamation",
                        colorFilter = ColorFilter.tint(BuffTheme.colors.button.danger.text)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        IconType.NONE -> {
            Spacer(modifier = modifier)
        }
    }
}

@Preview
@Composable
private fun BottomSheetPreview() {
    ConfirmationBottomContent(
        innerPadding = PaddingValues(all = 0.dp),
        confirmationActions = ConfirmationMeta.createEmptyConfirmation().copy(
            title = "Leaving Group",
            description = "You’re currently in a group, leave now?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            neutralButtonText = "Cancel"
        ),
        onPositiveClick = {},
        onNegativeClick = {},
        onNeutralClick = {},
    )
}
