package com.buffup.sdk.ui.compose.topContainer.friends

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.paging.PagingData
import com.buffup.sdk.common.extensions.getStreamScoped
import com.buffup.sdk.ui.component.AlignedTitleTopBar
import com.buffup.sdk.ui.component.SimpleTextField
import com.buffup.sdk.ui.compose.OnLifecycleEvent
import com.buffup.sdk.ui.compose.TopStartRoundedCornerShape
import com.buffup.sdk.ui.compose.buff.common.GradientCard
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.group.GroupViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.PubNubThemeWrapper
import com.buffup.sdk.ui.theme.messageListTheme
import com.pubnub.components.chat.provider.ChatProvider
import com.pubnub.components.chat.ui.R
import com.pubnub.components.chat.ui.component.message.MessageList
import com.pubnub.components.chat.ui.component.message.MessageListTheme
import com.pubnub.components.chat.ui.component.message.MessageUi
import com.pubnub.components.chat.ui.component.presence.Presence
import com.pubnub.components.chat.ui.component.provider.LocalChannel
import kotlinx.coroutines.flow.Flow
import org.koin.core.component.KoinComponent

@Composable
fun GroupChat(
    streamId: String,
    channelId: String,
    component: KoinComponent,
    isSecondScreenMode: Boolean,
    backPressed: () -> Unit,
) {
    val groupViewModel = remember { component.getStreamScoped<GroupViewModel>(streamId) }

    OnLifecycleEvent { _, event ->
        when (event) {
            Lifecycle.Event.ON_START -> {
                groupViewModel.chatIsOpen = true
            }
            Lifecycle.Event.ON_STOP -> {
                groupViewModel.chatIsOpen = false
            }
            else -> {}
        }
    }

    DisposableEffect(key1 = groupViewModel) {
        onDispose { groupViewModel.setReadCount(channelId) }
    }

    PubNubThemeWrapper {
        ChatProvider(
            pubNub = groupViewModel.getPubnub(),
        ) {
            val messages = groupViewModel.messages
            CompositionLocalProvider(
                LocalChannel provides channelId
            ) {
                Content(
                    messages = messages,
                    isSecondScreenMode = isSecondScreenMode,
                    onMessageSend = {
                        groupViewModel.sendMessage(channelId, it)
                    },
                    backPressed = backPressed
                )
            }
        }
    }
}

@Composable
internal fun Content(
    messages: Flow<PagingData<MessageUi>>,
    presence: Presence? = null,
    isSecondScreenMode: Boolean = false,
    onMessageSelected: (MessageUi.Data) -> Unit = {},
    onMessageSend: (String) -> Unit = {},
    backPressed: () -> Unit,
) {
    val localFocusManager = LocalFocusManager.current
    GradientCard(modifier = Modifier.fillMaxSize(), shape = TopStartRoundedCornerShape()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        localFocusManager.clearFocus()
                    })
                }
        ) {
            AlignedTitleTopBar(
                title = dynamicStringResource(id = com.buffup.sdk.R.string.friends_chat),
                titleTextAlign = TextAlign.Center,
                onBackPressed = backPressed,
            )
            MessageListTheme(theme = BuffTheme.messageListTheme()) {
                MessageList(
                    messages = messages,
                    presence = presence,
                    onMessageSelected = onMessageSelected,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f, true),
                )
            }
            CustomMessageInput(
                placeholder = "Message",
                isSecondScreenMode = isSecondScreenMode,
                onSent = onMessageSend,
                onChange = {},
            )
        }
    }
}

@Composable
fun CustomMessageInput(
    placeholder: String = dynamicStringResource(id = R.string.type_message),
    initialText: String = "",
    isSecondScreenMode: Boolean = false,
    onSent: (String) -> Unit,
    onChange: (String) -> Unit,
) {

    var text by rememberSaveable { mutableStateOf(initialText) }

    val sendAction: (String) -> Unit = {
        val message = it
        text = ""
        onSent(message)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(start = 8.dp, end = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SimpleTextField(
            value = text,
            modifier = Modifier
                .weight(1f)
                .height(if (isSecondScreenMode) 40.dp else 24.dp),
            onChange = { text = it; onChange(it) },
            backGroundColor = BuffTheme.colors.chatPanel.chatBox.background,
            borderColor = BuffTheme.colors.chatPanel.chatBox.background,
            decorationBox = { innerTextField ->
                Box(
                    Modifier
                        .padding(top = 0.dp, bottom = 0.dp, start = 16.dp, end = 16.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isBlank()) {
                        Text(
                            text = placeholder,
                            style = BuffTheme.typography.sdk.caption.copy(
                                color = BuffTheme.colors.chatPanel.chatBox.disabled,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp,
                                letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                                lineHeight = 16.sp,
                            ),
                        )
                    }
                    innerTextField()
                    if (text.isNotBlank()) {
                        Icon(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(10.dp)
                                .clickable {
                                    text = ""
                                },
                            painter = painterResource(id = com.buffup.sdk.R.drawable.sportbuff_ic_cross),
                            contentDescription = "Clear",
                            tint = BuffTheme.colors.chatPanel.default.text
                        )
                    }
                }
            },
            colorBrush = SolidColor(BuffTheme.colors.chatPanel.chatBox.text),
            singleLine = true,
            textStyle = BuffTheme.typography.sdk.body.copy(
                color = BuffTheme.colors.chatPanel.chatBox.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                lineHeight = 16.sp,
                textAlign = TextAlign.Start,
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(onSend = { sendAction(text) }),
            borderCornerRadius = 20.dp,
            borderSize = 0.dp,
            cornerRadius = 20.dp
        )
        Spacer(modifier = Modifier.width(18.dp))
        Image(
            modifier = Modifier
                .wrapContentSize()
                .rotate(integerResource(com.buffup.sdk.R.integer.viewRotationYRTL).toFloat())
                .clickable {
                    if (text.isNotEmpty()) {
                        sendAction.invoke(text)
                    }
                },
            painter = painterResource(com.buffup.sdk.R.drawable.sportbuff_ic_send_message),
            contentDescription = "Send",
            colorFilter = ColorFilter.tint(BuffTheme.colors.chatPanel.chatBox.text),
        )
    }
}
