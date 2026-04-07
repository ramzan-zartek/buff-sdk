package com.buffup.sdk.ui.compose.reactions

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.buffup.sdk.R
import com.buffup.sdk.common.extensions.getDynamicString
import com.buffup.sdk.common.extensions.gradientBackground
import com.buffup.sdk.domain.model.DirectionConfig
import com.buffup.sdk.domain.model.Reaction
import com.buffup.sdk.domain.model.ReactionsConfig
import com.buffup.sdk.models.config.SignUpConfig
import com.buffup.sdk.ui.auth.AuthViewModel
import com.buffup.sdk.ui.compose.ThemeWrapper
import com.buffup.sdk.ui.compose.conditional
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.stream.StreamViewModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.isPortrait
import java.lang.Thread.yield

@Composable
internal fun Reactions(
    authViewModel: AuthViewModel,
    streamViewModel: StreamViewModel,
    displaySelector: Boolean,
    reactionsEnabled: Boolean,
    reactionsConfig: ReactionsConfig?,
    reactions: Map<ReactionUiModel, Long>,
    onReactionRemove: (reaction: ReactionUiModel) -> Unit,
    onSignInClicked: () -> Unit,
    onReactionClicked: (reaction: Reaction) -> Unit,
    onSelectorToggled: () -> Unit
) {
    if (reactionsEnabled && reactionsConfig?.enabled == true) {
        val density = LocalDensity.current
        val animatableOffset = remember { Animatable(0f) }
        var boxHeight by remember { mutableStateOf(0f) }
        val userIsLoggedIn = authViewModel.isUserLoggedIn.value
        val signUpConfig by streamViewModel.signUpConfig.observeAsState()
        val direction = reactionsConfig.directionConfig
        val isPortrait = LocalConfiguration.current.orientation.isPortrait()

        LaunchedEffect(displaySelector) {
            animatableOffset.animateTo(
                targetValue = if (displaySelector) boxHeight else 0f,
                animationSpec = tween(durationMillis = 1000)
            )
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val containerWidth = maxWidth
            ConstraintLayout(
                modifier = Modifier.fillMaxSize()
            ) {
                val (selector, box) = createRefs()
                val horizontalPadding = 16.dp
                Layout(
                    content = {
                        Box(
                            modifier = Modifier
                                .padding(
                                    bottom = 16.dp,
                                    start = horizontalPadding,
                                    end = horizontalPadding,
                                    top = 6.dp
                                )
                        ) {
                            EmojiSelector(
                                modifier = Modifier
                                    .wrapContentSize(),
                                userIsLoggedIn = userIsLoggedIn,
                                signUpConfig = signUpConfig,
                                containerWidth = containerWidth - horizontalPadding * 2,
                                emojiList = reactionsConfig.reactions,
                                isPortrait = isPortrait,
                                onCloseClick = { onSelectorToggled.invoke() },
                                onSignInClicked = onSignInClicked,
                                onReactionClicked = onReactionClicked
                            )
                        }
                    },
                    modifier = Modifier
                        .wrapContentSize()
                        .zIndex(1F)
                        .constrainAs(selector) {
                            top.linkTo(parent.bottom, margin = 0.dp - with(density) { animatableOffset.value.toDp() })
                            end.linkTo(parent.end)
                            if (isPortrait) {
                                start.linkTo(parent.start)
                            }
                        },
                    measurePolicy = { measurables, constraints ->
                        val placeable = measurables.first().measure(constraints)
                        boxHeight = placeable.height.toFloat()
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                )
                ReactionsFloatingBox(
                    modifier = Modifier
                        .conditional(
                            condition = direction == DirectionConfig.HORIZONTAL,
                            ifBlock = {
                                fillMaxWidth().height(96.dp)
                            },
                            elseBlock = {
                                fillMaxHeight().width(96.dp)
                            }
                        )
                        .zIndex(0F)
                        .constrainAs(box) {
                            if (direction == DirectionConfig.HORIZONTAL) {
                                end.linkTo(parent.end)
                                bottom.linkTo(selector.top)
                            } else {
                                bottom.linkTo(parent.bottom)
                                start.linkTo(parent.start)
                                top.linkTo(parent.top)
                            }
                        },
                    reactions = reactions,
                    direction = direction,
                    onReactionRemove = onReactionRemove
                )
            }
        }
    }
}

@Composable
internal fun EmojiSelector(
    modifier: Modifier = Modifier,
    userIsLoggedIn: Boolean,
    signUpConfig: SignUpConfig?,
    containerWidth: Dp,
    emojiList: List<Reaction>,
    isPortrait: Boolean,
    onCloseClick: () -> Unit,
    onSignInClicked: () -> Unit,
    onReactionClicked: (reaction: Reaction) -> Unit
) {
    val context = LocalContext.current
    val minEmojisPerRow = if (isPortrait) 5 else 6
    val maxEmojisPerRow = if (isPortrait) 10 else 6
    val maxRows = 3
    val emojiSize = 24.dp
    val emojiSizePx = with(LocalDensity.current) { emojiSize.toPx() }
    val marginBetweenEmojis = 12.dp
    val boxPadding = 16.dp
    val marginBetweenGridAndControls = 20.dp
    val maxGridHeight = emojiSize * maxRows + marginBetweenEmojis * (maxRows - 1)
    val emojiCount = emojiList.size
    val animationSpeed = 1000

    val emojiCountThatFitInContainer =
        ((containerWidth - boxPadding * 2 + marginBetweenEmojis) / (emojiSize + marginBetweenEmojis)).toInt()
    val emojisPerRow = emojiCountThatFitInContainer.coerceAtMost(maxEmojisPerRow)

    val copiedEmoji = remember { mutableStateOf<Pair<Reaction, Offset>?>(null) }
    val rootPosition = remember { mutableStateOf(Offset.Zero) }

    val animatableScale = remember { Animatable(0F) }
    val signInMessageFromConfig = signUpConfig?.signUpMessages?.get()?.reactionsTab
    val signInMessage = if (!signInMessageFromConfig.isNullOrEmpty()) {
        signInMessageFromConfig
    } else {
        context.getDynamicString(R.string.reaction_signup)
    }

    LaunchedEffect(copiedEmoji.value) {
        copiedEmoji.value?.let {
            animatableScale.snapTo(0F)

            animatableScale.animateTo(
                targetValue = 1F,
                animationSpec = tween(
                    durationMillis = animationSpeed,
                    easing = FastOutLinearInEasing
                )
            )
            withFrameNanos { while (animatableScale.isRunning) yield() }
            copiedEmoji.value = null
        }
    }

    Box(
        modifier = modifier
            .wrapContentSize()
            .gradientBackground(
                gradient = BuffTheme.colors.reactionPanel.default.background,
                shape = RoundedCornerShape(10.dp)
            )
    ) {
        val emojiWidth = remember { mutableStateOf(0) }
        ConstraintLayout(
            modifier = Modifier
                .padding(boxPadding)
                .onGloballyPositioned {
                    rootPosition.value = it.positionInParent()
                }
                .wrapContentSize()
        ) {
            val (topBar, emojis) = createRefs()
            Emojis(
                modifier = Modifier
                    .heightIn(max = maxGridHeight)
                    .conditional(
                        condition = emojiCount >= minEmojisPerRow,
                        ifBlock = {
                            this.wrapContentWidth()
                        },
                        elseBlock = {
                            this.width(emojiSize * minEmojisPerRow + marginBetweenEmojis * (minEmojisPerRow - 1))
                        }
                    )
                    .constrainAs(emojis) {
                        top.linkTo(topBar.bottom, marginBetweenGridAndControls)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
                    .onGloballyPositioned { layoutCoordinates ->
                        emojiWidth.value = layoutCoordinates.size.width
                    },
                emojis = emojiList,
                emojiCount = emojiCount,
                emojisPerRow = emojisPerRow,
                emojiSize = emojiSize,
                marginBetweenEmojis = marginBetweenEmojis,
                enabled = userIsLoggedIn && copiedEmoji.value == null,
                onReactionClicked = { emoji, position ->
                    onReactionClicked.invoke(emoji)
                    copiedEmoji.value = emoji to position
                }
            )
            Row(
                modifier = Modifier
                    .width(with(LocalDensity.current) { emojiWidth.value.toDp() })
                    .constrainAs(topBar) {
                        top.linkTo(parent.top)
                        start.linkTo(emojis.start)
                        end.linkTo(emojis.end)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier
                        .conditional(userIsLoggedIn.not()) {
                            clickable { onSignInClicked.invoke() }
                        }.weight(1F),
                    text = if (userIsLoggedIn) dynamicStringResource(R.string.reaction_sendReaction) else signInMessage,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = BuffTheme.typography.sdk.body.copy(
                        color = if (userIsLoggedIn) {
                            BuffTheme.colors.reactionPanel.default.text
                        } else {
                            BuffTheme.colors.reactionPanel.action
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start
                    )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Image(
                    modifier = Modifier
                        .size(11.dp)
                        .clickable { onCloseClick.invoke() },
                    painter = painterResource(id = R.drawable.sportbuff_ic_close),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(BuffTheme.colors.reactionPanel.default.text)
                )
            }
            Spacer(
                modifier = Modifier
                    .width(0.dp)
                    .height(marginBetweenGridAndControls)
                    .constrainAs(createRef()) {
                        top.linkTo(topBar.bottom)
                    }
            )
        }
    }
    copiedEmoji.value?.let { (emoji, position) ->
        val y = position.y + rootPosition.value.y
        val yPosition = y - (emojiSizePx * 2 * animatableScale.value)
        Image(
            modifier = Modifier
                .size(emojiSize)
                .offset {
                    IntOffset(
                        (position.x + rootPosition.value.x).toInt(),
                        yPosition.toInt()
                    )
                }
                .zIndex(1F)
                .alpha(1F - animatableScale.value),
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(data = emoji.imageUrl)
                    .apply(block = fun ImageRequest.Builder.() {
                        transformations(CircleCropTransformation())
                    })
                    .build()
            ),
            contentDescription = null
        )
    }
}

@Composable
private fun Emojis(
    modifier: Modifier = Modifier,
    emojis: List<Reaction>,
    emojiCount: Int,
    emojisPerRow: Int,
    emojiSize: Dp,
    marginBetweenEmojis: Dp,
    enabled: Boolean,
    onReactionClicked: (emoji: Reaction, position: Offset) -> Unit,
) {
    val rootPosition = remember { mutableStateOf(Offset.Zero) }
    LazyColumn(
        horizontalAlignment = if (emojiCount < emojisPerRow) {
            Alignment.CenterHorizontally
        } else {
            Alignment.Start
        },
        modifier = modifier
            .onGloballyPositioned {
                rootPosition.value = it.positionInParent()
            }
            .alpha(if (enabled) 1F else 0.5F)
    ) {
        val chunks = chunks(emojis, emojisPerRow)
        itemsIndexed(chunks) { chunkIndex, chunk ->
            val parentPosition = remember { mutableStateOf(Offset.Zero) }
            Row(
                modifier = Modifier
                    .wrapContentSize(align = Alignment.CenterStart)
                    .onGloballyPositioned {
                        parentPosition.value = it.positionInParent()
                    }
            ) {
                chunk.forEachIndexed { idx, emoji ->
                    val position = remember { mutableStateOf(Offset.Zero) }
                    Image(
                        modifier = Modifier
                            .size(emojiSize)
                            .onGloballyPositioned { coordinates ->
                                position.value = coordinates.positionInParent()
                            }
                            .conditional(condition = enabled) {
                                clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = rememberRipple(bounded = false, radius = (emojiSize + 10.dp) / 2),
                                    onClick = {
                                        onReactionClicked.invoke(
                                            emoji,
                                            Offset(
                                                x = position.value.x + parentPosition.value.x + rootPosition.value.x,
                                                y = position.value.y + parentPosition.value.y + rootPosition.value.y
                                            )
                                        )
                                    }
                                )
                            },
                        painter = rememberAsyncImagePainter(
                            ImageRequest
                                .Builder(LocalContext.current)
                                .data(data = emoji.imageUrl)
                                .build()
                        ),
                        contentDescription = null
                    )
                    if (idx != chunk.size - 1) {
                        Spacer(modifier = Modifier.width(marginBetweenEmojis))
                    }
                }
            }
            if (chunkIndex != chunks.size - 1) {
                Spacer(modifier = Modifier.height(marginBetweenEmojis))
            }
        }
    }
}

private fun <T> chunks(list: List<T>, chunkSize: Int): List<List<T>> {
    val chunked = mutableListOf<List<T>>()
    var index = 0
    while (index < list.size) {
        chunked.add(list.subList(index, (index + chunkSize).coerceAtMost(list.size)))
        index += chunkSize
    }
    return chunked
}

@Preview
@Composable
fun EmojiSelectorPreview() {
    ThemeWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                EmojiSelector(
                    modifier = Modifier
                        .wrapContentSize(),
                    userIsLoggedIn = true,
                    signUpConfig = null,
                    containerWidth = maxWidth,
                    emojiList = List(37) {
                        Reaction(
                            "$it",
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/9/90/Twemoji_1f600.svg/440px-Twemoji_1f600.svg.png"
                        )
                    },
                    isPortrait = true,
                    onCloseClick = {},
                    onSignInClicked = {},
                    onReactionClicked = {}
                )
            }
        }
    }
}