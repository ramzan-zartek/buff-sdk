package com.buffup.sdk.ui.compose.reactions

import android.content.Context
import android.graphics.Rect
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.buffup.sdk.R
import com.buffup.sdk.domain.model.DirectionConfig
import com.buffup.sdk.domain.model.ReactionEntity
import com.buffup.sdk.domain.model.ReactionSize
import com.buffup.sdk.domain.model.ReactionSpeed
import com.buffup.sdk.models.themes.ThemeData
import com.buffup.sdk.ui.compose.dynamicStringResource
import com.buffup.sdk.ui.stream.mapToUiModel
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.DisplaySize
import com.buffup.sdk.ui.theme.Gradient
import com.buffup.sdk.ui.theme.colors
import java.util.*
import kotlin.random.Random

internal data class ReactionUiModel(
    val id: String,
    val imageUrl: String,
    val bitmap: ImageBitmap?,
    val size: Dp,
    val speed: Float,
    val startPositionPercentage: Float,
    val delay: Int,
    val isLocal: Boolean
)

@Composable
internal fun ReactionsFloatingBox(
    modifier: Modifier = Modifier,
    reactions: Map<ReactionUiModel, Long>,
    direction: DirectionConfig,
    onReactionRemove: (reaction: ReactionUiModel) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight
        FlyingReactions(
            reactions = reactions,
            containerWidth = containerWidth,
            containerHeight = containerHeight,
            direction = direction,
            onReactionRemoved = onReactionRemove
        )
    }
}

@Composable
internal fun FlyingReactions(
    reactions: Map<ReactionUiModel, Long>,
    containerWidth: Dp,
    containerHeight: Dp,
    direction: DirectionConfig,
    onReactionRemoved: (reaction: ReactionUiModel) -> Unit
) {
    val durationPerPixel = 5
    val durationForContainerSize = if (direction == DirectionConfig.VERTICAL) {
        durationPerPixel * containerHeight.value
    } else {
        durationPerPixel * containerWidth.value
    }.toInt()
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition()
    val currentTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes { durationMillis = Int.MAX_VALUE },
            repeatMode = RepeatMode.Restart
        )
    )
    val infoPillBackgroundColor = BuffTheme.colors.reactionPanel.default.background
    val infoPillTextColor = BuffTheme.colors.reactionPanel.default.text
    val text = dynamicStringResource(id = R.string.general_you)
    Canvas(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val containerWidthPx = with(density) { containerWidth.toPx() }
        val containerHeightPx = with(density) { containerHeight.toPx() }
        drawReactionsOnCanvas(
            reactions = reactions.filterNot { it.key.isLocal },
            durationForContainerSize = durationForContainerSize,
            currentTime = currentTime,
            direction = direction,
            containerWidthPx = containerWidthPx,
            containerHeightPx = containerHeightPx,
            infoPillBackgroundColor = infoPillBackgroundColor,
            infoPillTextColor = infoPillTextColor,
            youText = text,
            onReactionRemoved = onReactionRemoved
        )
        drawReactionsOnCanvas(
            reactions = reactions.filter { it.key.isLocal },
            durationForContainerSize = durationForContainerSize,
            currentTime = currentTime,
            direction = direction,
            containerWidthPx = containerWidthPx,
            containerHeightPx = containerHeightPx,
            infoPillBackgroundColor = infoPillBackgroundColor,
            infoPillTextColor = infoPillTextColor,
            youText = text,
            onReactionRemoved = onReactionRemoved
        )
    }
}

private fun DrawScope.drawReactionsOnCanvas(
    reactions: Map<ReactionUiModel, Long>,
    durationForContainerSize: Int,
    currentTime: Float,
    direction: DirectionConfig,
    containerWidthPx: Float,
    containerHeightPx: Float,
    infoPillBackgroundColor: Gradient,
    infoPillTextColor: Color,
    youText: String,
    onReactionRemoved: (reaction: ReactionUiModel) -> Unit
) {
    reactions.forEach { (reaction, time) ->
        val movingSpeed = reaction.speed * durationForContainerSize + currentTime
        val reactionSizePx = reaction.size.toPx()
        val infoPillHeightPx = 20.dp.toPx()
        val marginBetweenReactionAndInfoPill = 5.dp.toPx()
        val totalHeight = if (reaction.isLocal) {
            reactionSizePx + infoPillHeightPx + marginBetweenReactionAndInfoPill
        } else {
            reactionSizePx
        }
        val elapsedTime = System.currentTimeMillis() - time - reaction.delay
        val percentage = if (elapsedTime < 0) 1F else (movingSpeed - elapsedTime) / movingSpeed
        val positionX = if (direction == DirectionConfig.VERTICAL) {
            containerWidthPx * reaction.startPositionPercentage
        } else {
            containerWidthPx * percentage
        }.coerceIn(
            minimumValue = 0F,
            maximumValue = if (direction == DirectionConfig.HORIZONTAL) {
                containerWidthPx
            } else {
                containerWidthPx - reactionSizePx
            }
        )
        val positionY = if (direction == DirectionConfig.VERTICAL) {
            containerHeightPx * percentage
        } else {
            containerHeightPx * reaction.startPositionPercentage
        }.coerceIn(
            minimumValue = 0F,
            maximumValue = if (direction == DirectionConfig.VERTICAL) {
                containerHeightPx
            } else {
                containerHeightPx - totalHeight
            }
        )
        val alphaValue = calculateAlpha(percentage)
        val valueToCheck = if (direction == DirectionConfig.VERTICAL) positionY else positionX

        if (valueToCheck <= 0f) {
            onReactionRemoved.invoke(reaction)
        } else {
            reaction.bitmap?.let { image ->
                drawIntoCanvas { canvas ->
                    val desiredWidth = reactionSizePx.toInt()
                    val desiredHeight = reactionSizePx.toInt()

                    val scale = if (image.width.toFloat() / desiredWidth > image.height.toFloat() / desiredHeight) {
                        desiredHeight.toFloat() / image.height
                    } else {
                        desiredWidth.toFloat() / image.width
                    }

                    val srcWidth = (desiredWidth / scale).toInt()
                    val srcHeight = (desiredHeight / scale).toInt()

                    val srcX = (image.width - srcWidth) / 2
                    val srcY = (image.height - srcHeight) / 2

                    val srcRect = Rect(srcX, srcY, srcX + srcWidth, srcY + srcHeight)
                    val destRect = Rect(positionX.toInt(), positionY.toInt(), (positionX + desiredWidth).toInt(), (positionY + desiredHeight).toInt())

                    canvas.nativeCanvas.drawBitmap(image.asAndroidBitmap(), srcRect, destRect, android.graphics.Paint().apply { alpha = (alphaValue * 255).toInt() })
                    if (reaction.isLocal) {
                        canvas.save()
                        canvas.translate(positionX, positionY + reactionSizePx + marginBetweenReactionAndInfoPill)

                        val cornerRadius = 15.dp.toPx()
                        val textStyle = TextStyle(
                            color = infoPillTextColor,
                            fontSize = 14.sp
                        )

                        val textPaint = android.graphics.Paint().apply {
                            color = textStyle.color.toArgb()
                            textSize = textStyle.fontSize.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            alpha = (alphaValue * 255).toInt()
                        }
                        val textBounds = Rect()
                        textPaint.getTextBounds(youText, 0, youText.length, textBounds)
                        val paint = Paint().apply {
                            val shader = LinearGradientShader(
                                from = Offset.Zero,
                                to = Offset(reactionSizePx, 0f),
                                colors = infoPillBackgroundColor.colors()
                            )
                            this.shader = shader
                            alpha = alphaValue
                        }
                        canvas.drawRoundRect(
                            left = 0f,
                            top = 0f,
                            right = reactionSizePx,
                            bottom = infoPillHeightPx,
                            radiusX = cornerRadius,
                            radiusY = cornerRadius,
                            paint = paint
                        )
                        canvas.restore()
                        val textX = positionX + reactionSizePx / 2
                        val textY = positionY + reactionSizePx + marginBetweenReactionAndInfoPill + (infoPillHeightPx / 2) +
                                (textBounds.height() / 2f) - textBounds.bottom
                        val nativeCanvas = drawContext.canvas.nativeCanvas
                        nativeCanvas.drawText(youText, textX, textY, textPaint)
                    }
                }
            }
        }
    }
}

private fun calculateAlpha(animValue: Float): Float {
    val percentage = 1F - animValue
    return when {
        percentage < 0.75F -> 1f
        percentage > 0.9F -> 0F
        else -> 1f - (percentage - 0.75F) / (0.9F - 0.75F)
    }
}

private fun generateRandomReactions(context: Context): List<ReactionUiModel> {
    val emojis = listOf(
        "https://image.emojipng.com/661/13581661-small.png",
        "https://image.emojipng.com/553/68553-small.png"
    )
    val sizes = ReactionSize.values()
    val speeds = ReactionSpeed.values()
    val random = Random.Default
    val reactions = mutableListOf<ReactionEntity>()
    val bitmap = ContextCompat.getDrawable(context, com.pubnub.components.R.drawable.emoji_1)?.toBitmap()?.asImageBitmap()

    for (i in 0 until 30) {
        val emoji = emojis[random.nextInt(emojis.size)]
        val size = sizes[random.nextInt(sizes.size)]
        val speed = speeds[random.nextInt(speeds.size)]
        val delay = random.nextInt(1_000)
        reactions.add(ReactionEntity(UUID.randomUUID().toString(), delay, emoji, bitmap, size, speed, random.nextFloat(), true))
    }

    return reactions.mapToUiModel()
}

@Preview
@Composable
fun ReactionsFloatingBoxPreview() {
    BuffTheme(themeData = ThemeData.Default, displaySize = DisplaySize.Default, orientation = 0) {
        val reactions = remember { mutableStateListOf<ReactionUiModel>() }
        val reactionsState = remember { mutableStateMapOf<ReactionUiModel, Long>() }
        val context = LocalContext.current
        reactions.forEach { reaction ->
            LaunchedEffect(reaction.id) {
                reactionsState[reaction] = System.currentTimeMillis()
            }
        }
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(Color.Green)
        ) {
            FlyingReactions(
                reactions = reactionsState,
                containerWidth = maxWidth,
                containerHeight = maxHeight,
                direction = DirectionConfig.HORIZONTAL
            ) {
                reactionsState.remove(it)
            }
            Button(
                modifier = Modifier
                    .align(Alignment.Center),
                onClick = {
                    reactions.clear()
                    reactions.addAll(generateRandomReactions(context))
                }) {
                Text("ADD")
            }
        }
    }
}