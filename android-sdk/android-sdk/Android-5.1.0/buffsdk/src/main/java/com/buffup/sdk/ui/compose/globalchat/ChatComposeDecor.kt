package com.buffup.sdk.ui.compose.globalchat

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.domain.model.globalchat.ChatMessage
import com.buffup.sdk.ui.component.SimpleTextField
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.compose.letterSpacingDense
import com.buffup.sdk.ui.theme.BuffTheme
import com.google.accompanist.insets.ProvideWindowInsets
import com.google.accompanist.insets.systemBarsPadding
import dev.chrisbanes.snapper.ExperimentalSnapperApi
import dev.chrisbanes.snapper.rememberSnapperFlingBehavior
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
internal fun ChatComposeDecor(
    text: String,
    messages: List<ChatMessage>,
    pinnedMessage: ChatMessage?,
    chatTitle: String,
    userIsBanned: Boolean = false,
    timerValue: Int = 0,
    showSlowMode: Boolean = false,
    pinnedMessageIsExpanded: Boolean = true,
    error: Unit? = null,
    onMessageSent: () -> Unit,
    getNextItems: () -> Unit,
    onDeleteMessage: (id: Long?) -> Unit,
    onTextChange: (text: String?) -> Unit,
    onPinnedMessageExpand: (expanded: Boolean) -> Unit
) {
    val layoutDirection = LocalContext.current.resources.configuration.layoutDirection
    val direction = if (layoutDirection == android.util.LayoutDirection.RTL) {
        LocalLayoutDirection provides LayoutDirection.Rtl
    } else {
        LocalLayoutDirection provides LayoutDirection.Ltr
    }
    if (error != null) {
        Toast.makeText(LocalContext.current, "Something went wrong. Please try again later", Toast.LENGTH_SHORT).show()
    }
    var previousListSize by remember { mutableStateOf(messages.size) }
    Decorate(
        direction = direction,
    ) {
        val roundedCornerShape = RoundedCornerShape(5.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color.Transparent,
                    shape = roundedCornerShape
                )
                .gradientBackground(
                    gradient = BuffTheme.colors.chatPanel.default.background,
                    shape = roundedCornerShape
                )
                .clip(roundedCornerShape)
        ) {
            TitleBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                title = chatTitle,
                pinnedMessage = pinnedMessage,
                pinnedMessageIsExpanded = pinnedMessageIsExpanded,
                onPinnedMessageExpand = onPinnedMessageExpand
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
                    .weight(1F),
                contentAlignment = Alignment.BottomStart
            ) {
                val containerWidth = maxWidth
                val lazyListState = rememberLazyListState()
                val moreMessages = remember { mutableStateOf(false) }
                MessageList(
                    modifier = Modifier
                        .fillMaxSize(),
                    lazyListState = lazyListState,
                    messages = messages,
                    containerWidth = containerWidth,
                    onDeleteMessage = onDeleteMessage
                )
                val coroutineScope = rememberCoroutineScope()
                MoreMessagesButton(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .align(Alignment.BottomCenter),
                    moreMessages = moreMessages.value
                ) {
                    coroutineScope.launch {
                        lazyListState.animateScrollToItem(index = 0)
                    }
                    moreMessages.value = false
                }
                LaunchedEffect(messages.size) {
                    coroutineScope.launch {
                        if (lazyListState.firstVisibleItemIndex == 1) {
                            lazyListState.animateScrollToItem(index = 0)
                        } else if (messages.isNotEmpty() && lazyListState.firstVisibleItemIndex != 0 && previousListSize < messages.size) {
                            moreMessages.value = true
                        }
                    }
                    previousListSize = messages.size
                }
            }
            if (userIsBanned) {
                BannedUserBanner()
            } else if (showSlowMode) {
                SlowModeBanner(timerValue = timerValue)
            } else {
                MessageInput(
                    text = text,
                    placeholder = "Message",
                    largeInput = false,
                    onSent = onMessageSent,
                    onChange = onTextChange,
                )
            }
        }
    }
}

@OptIn(ExperimentalSnapperApi::class)
@Composable
private fun MessageList(
    modifier: Modifier = Modifier,
    lazyListState: LazyListState,
    messages: List<ChatMessage>,
    containerWidth: Dp,
    onDeleteMessage: (id: Long?) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        reverseLayout = true,
        state = lazyListState
    ) {
        items(items = messages, key = { it.id }) { message ->
            val items = if (message.canBeDeleted) {
                listOf(0, 1)
            } else {
                listOf(0)
            }
            val listState = rememberSaveable(saver = LazyListState.Saver, key = message.timeToken.toString()) {
                LazyListState(
                    0,
                    0
                )
            }
            val snapBehaviour = rememberSnapperFlingBehavior(listState)
            var maxHeight by remember { mutableStateOf(0F) }
            val maxHeightDp = with(LocalDensity.current) { maxHeight.toDp() }
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                state = listState,
                flingBehavior = snapBehaviour
            ) {
                itemsIndexed(items, key = { index, _ -> message.timeToken.toString() + index }) { index, item ->
                    if (item == 0) {
                        Column(
                            modifier = Modifier
                                .background(Color.Transparent)
                                .width(containerWidth)
                                .wrapContentHeight()
                                .onGloballyPositioned { coordinates ->
                                    maxHeight = maxOf(maxHeight, coordinates.size.height.toFloat())
                                }
                        ) {
                            if (index == 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            Message(
                                title = message.author?.name,
                                date = message.dateTime,
                                text = message.text,
                                imageUrl = message.author?.profileImageUrl
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .wrapContentWidth()
                                .height(maxHeightDp)
                                .background(Color.Red)
                                .clickable {
                                    onDeleteMessage.invoke(message.timeToken)
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(id = R.drawable.sportbuff_ic_kick_user),
                                tint = Color.White,
                                contentDescription = ""
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMessagesButton(
    modifier: Modifier = Modifier,
    moreMessages: Boolean,
    onClick: () -> Unit
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = moreMessages,
        enter = fadeIn(animationSpec = tween(500)),
        exit = fadeOut(animationSpec = tween(500)),
        content = @Composable {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .height(36.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF7F8F9), RoundedCornerShape(24.dp))
                    .clickable {
                        onClick.invoke()
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dynamicStringResource(id = R.string.globalChat_moreMessagesBelow),
                    style = BuffTheme.typography.buff.body.copy(
                        color = BuffTheme.colors.buff.default.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                )
            }
        })
}

@Composable
private fun TitleBar(
    modifier: Modifier = Modifier,
    title: String,
    pinnedMessage: ChatMessage?,
    pinnedMessageIsExpanded: Boolean,
    onPinnedMessageExpand: (expanded: Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .background(color = BuffTheme.colors.chatPanel.default.overlay),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.height(24.dp)) {
            Text(
                text = title,
                color = BuffTheme.colors.chatPanel.default.text,
                style = BuffTheme.typography.sdk.title.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        pinnedMessage?.let {
            PinnedMessage(
                modifier = Modifier.padding(horizontal = 15.dp),
                title = "Pinned by Moderator",
                date = it.dateTime,
                text = it.text,
                showDate = false,
                isExpanded = pinnedMessageIsExpanded,
                onExpand = onPinnedMessageExpand
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PinnedMessage(
    modifier: Modifier = Modifier,
    title: String?,
    date: Long?,
    text: String,
    showDate: Boolean,
    isExpanded: Boolean,
    onExpand: (expanded: Boolean) -> Unit
) {
    val isExpandable = remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .wrapContentHeight()
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(12.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_pinned),
                contentDescription = "",
                tint = BuffTheme.colors.chatPanel.default.text
            )
            Spacer(modifier = Modifier.width(6.dp))
            title?.let {
                Text(
                    text = it,
                    color = BuffTheme.colors.chatPanel.default.text,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.Bold,
                    fontFamily = BuffTheme.typography.sdk.fontFamily,
                    letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                    textDecoration = null,
                    lineHeight = 12.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            if (showDate && date != null) {
                Text(
                    text = date.formatTimestampForChat(Locale.getDefault()),
                    color = BuffTheme.colors.chatPanel.default.time,
                    fontSize = 10.sp,
                    fontStyle = FontStyle.Normal,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = BuffTheme.typography.sdk.fontFamily,
                    lineHeight = 10.sp,
                    textDecoration = null,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
            if (isExpandable.value) {
                Spacer(
                    modifier = Modifier
                        .weight(1F)
                        .height(0.dp)
                        .width(0.dp)
                )
                Icon(
                    modifier = Modifier
                        .width(10.dp)
                        .height(5.5.dp)
                        .rotate(if (isExpanded) 0F else 180F)
                        .clickable {
                            onExpand.invoke(!isExpanded)
                        },
                    painter = painterResource(
                        id = R.drawable.sportbuff_ic_chevron_up
                    ),
                    contentDescription = "",
                    tint = BuffTheme.colors.chatPanel.default.text
                )
            }
        }
        Text(
            text = text,
            color = BuffTheme.colors.chatPanel.default.text,
            fontSize = 14.sp,
            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
            overflow = TextOverflow.Ellipsis,
            fontStyle = FontStyle.Normal,
            fontWeight = FontWeight.Normal,
            fontFamily = BuffTheme.typography.sdk.fontFamily,
            letterSpacing = TextUnit.Unspecified,
            textDecoration = null,
            lineHeight = 14.sp,
            onTextLayout = { result ->
                isExpandable.value = result.hasVisualOverflow || result.lineCount > 1
            }
        )
    }
}

@Composable
private fun Message(
    imageUrl: String?,
    title: String?,
    date: Long?,
    text: String
) {
    Row(
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        imageUrl?.let {
            Avatar(
                modifier = Modifier,
                imageUrl = imageUrl
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                title?.let {
                    Text(
                        text = it,
                        color = BuffTheme.colors.chatPanel.default.text,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Normal,
                        fontWeight = FontWeight.Bold,
                        fontFamily = BuffTheme.typography.sdk.fontFamily,
                        letterSpacing = 12.sp.letterSpacingDense(times = 0.02F),
                        textDecoration = null,
                        lineHeight = 12.sp,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                date?.let {
                    Text(
                        text = date.formatTimestampForChat(Locale.getDefault()),
                        color = BuffTheme.colors.chatPanel.default.time,
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Normal,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = BuffTheme.typography.sdk.fontFamily,
                        lineHeight = 10.sp,
                        textDecoration = null,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = text,
                color = BuffTheme.colors.chatPanel.default.text,
                fontSize = 14.sp,
                fontStyle = FontStyle.Normal,
                fontWeight = FontWeight.Normal,
                fontFamily = BuffTheme.typography.sdk.fontFamily,
                letterSpacing = TextUnit.Unspecified,
                textDecoration = null,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun Avatar(
    modifier: Modifier = Modifier,
    imageUrl: String?
) {
    Image(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape),
        painter = rememberAsyncImagePainter(
            ImageRequest.Builder(LocalContext.current)
                .data(data = imageUrl)
                .apply(block = fun ImageRequest.Builder.() {
                    crossfade(true)
                    placeholder(R.drawable.sportbuff_ic_user_avatar)
                    error(R.drawable.sportbuff_ic_user_avatar)
                    transformations(CircleCropTransformation())
                })
                .build()
        ),
        contentDescription = "Avatar",
        contentScale = ContentScale.Crop,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MessageInput(
    modifier: Modifier = Modifier,
    text: String,
    placeholder: String = dynamicStringResource(id = com.buffup.sdk.R.string.type_message),
    largeInput: Boolean = false,
    onSent: () -> Unit,
    onChange: (String) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val sendAction: (String) -> Unit = {
        keyboardController?.hide()
        onSent()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(start = 8.dp, end = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SimpleTextField(
            value = text,
            modifier = Modifier
                .weight(1f)
                .height(if (largeInput) 40.dp else 24.dp),
            onChange = { onChange(it) },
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
                                    onChange.invoke("")
                                },
                            painter = painterResource(id = R.drawable.sportbuff_ic_cross),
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
                .rotate(integerResource(R.integer.viewRotationYRTL).toFloat())
                .clickable {
                    if (text.isNotEmpty()) {
                        sendAction.invoke(text)
                    }
                },
            painter = painterResource(R.drawable.sportbuff_ic_send_message),
            contentDescription = "Send",
            colorFilter = ColorFilter.tint(BuffTheme.colors.chatPanel.chatBox.text),
        )
    }
}

@Composable
private fun ChatBanner(
    modifier: Modifier = Modifier,
    title: String,
    description: String
) {
    Column(
        modifier = modifier
            .padding(8.dp)
            .background(color = BuffTheme.colors.chatPanel.default.overlay, shape = RoundedCornerShape(5.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(id = R.drawable.sportbuff_ic_banned),
                contentDescription = "",
                tint = BuffTheme.colors.chatPanel.default.text
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = BuffTheme.typography.sdk.title.copy(
                    color = BuffTheme.colors.chatPanel.default.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            text = description,
            style = BuffTheme.typography.sdk.body.copy(
                color = BuffTheme.colors.chatPanel.default.text,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
private fun BannedUserBanner(modifier: Modifier = Modifier) {
    ChatBanner(
        modifier = modifier,
        title = "You are banned from Chat",
        description = "You are unable to participate in this channel's chat until a moderator unbans you."
    )
}

@Composable
private fun SlowModeBanner(
    modifier: Modifier = Modifier,
    timerValue: Int
) {
    ChatBanner(
        modifier = modifier,
        title = "",
        description = dynamicStringResource(R.string.globalChat_slowModeIsOn, timerValue.toString())
    )
}

@Composable
private fun Decorate(
    direction: ProvidedValue<LayoutDirection>,
    content: @Composable (BoxScope.() -> Unit),
) {
    CompositionLocalProvider(direction) {
        ProvideWindowInsets(windowInsetsAnimationsEnabled = true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(top = false, start = false, end = false, bottom = true),
                content = content,
            )
        }
    }
}

fun Long.formatTimestampForChat(locale: Locale): String {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = this
    val today = Calendar.getInstance()
    return when {
        calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> {
            SimpleDateFormat("h:mm a", locale).format(calendar.time)
        }

        calendar.before(today) -> {
            val pattern = if (locale == Locale.US) "MM-dd-yy HH:mm a" else "dd-MM-yy HH:mm a"
            SimpleDateFormat(pattern, locale).format(calendar.time)
        }

        else -> {
            SimpleDateFormat("dd-MM-yy HH:mm a", locale).format(calendar.time)
        }
    }
}

@Preview
@Composable
fun ChatPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Red.copy(alpha = 0.2F)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(300.dp)
                .height(300.dp)
        ) {
            ChatComposeDecor(
                text = "",
                messages = emptyList(),
                pinnedMessage = null,
                chatTitle = "",
                userIsBanned = false,
                timerValue = 0,
                showSlowMode = false,
                pinnedMessageIsExpanded = true,
                error = null,
                onMessageSent = {},
                getNextItems = {},
                onDeleteMessage = {},
                onTextChange = {},
                onPinnedMessageExpand = {}
            )
        }
    }
}