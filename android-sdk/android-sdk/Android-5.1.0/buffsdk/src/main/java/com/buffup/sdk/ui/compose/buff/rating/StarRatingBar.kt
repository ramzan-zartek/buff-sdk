package com.buffup.sdk.ui.compose.buff.rating

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.buffup.sdk.R
import com.buffup.sdk.ui.theme.BuffTheme
import com.buffup.sdk.ui.theme.Gradient
import com.buffup.sdk.ui.theme.asGradient
import com.buffup.sdk.ui.theme.colors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun StarRatingBar(
    modifier: Modifier = Modifier,
    value: Float,
    numberOfStars: Int,
    filledGradient: Gradient,
    unfilledGradient: Gradient,
    starSize: Dp,
    marginBetweenStars: Dp,
    enabled: Boolean = true,
    onValueChanged: (value: Float) -> Unit
) {
    val initialDelay = integerResource(R.integer.animTime_questionCardTranslationX)
    val delayPerItem = 200
    Row(modifier = modifier) {
        for (index in 0 until numberOfStars) {
            val delay = index * delayPerItem + initialDelay
            val delayInMillis = delay.toLong()
            var isVisible by remember { mutableStateOf(false) }

            LaunchedEffect(key1 = index) {
                delay(delayInMillis)
                isVisible = true
            }

            val alpha: Float by animateFloatAsState(if (isVisible) 1f else 0f)

            Star(
                modifier = Modifier
                    .padding(
                        start = if (index > 0) marginBetweenStars else 0.dp,
                        end = if (index < numberOfStars - 1) marginBetweenStars else 0.dp
                    )
                    .alpha(alpha),
                value = value - index,
                filledGradient = filledGradient,
                unfilledGradient = unfilledGradient,
                starSize = starSize,
                enabled = enabled
            ) {
                if (enabled) {
                    onValueChanged.invoke(index + 1F)
                }
            }
        }
    }
}

@Composable
private fun Star(
    modifier: Modifier,
    value: Float,
    filledGradient: Gradient,
    unfilledGradient: Gradient,
    starSize: Dp,
    enabled: Boolean,
    onClicked: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    var animating by remember { mutableStateOf(false) }
    var fireworksVisible by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(starSize)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) {
                fireworksVisible = true
                animating = true
                onClicked.invoke()
            }
    ) {
        StarPart(
            modifier = Modifier.fillMaxSize(),
            startProgress = 0F,
            endProgress = value,
            gradient = filledGradient
        )
        if (value != 1.0F) {
            StarPart(
                modifier = Modifier.fillMaxSize(),
                startProgress = value,
                endProgress = 1F,
                gradient = unfilledGradient
            )
        }
        val offset by animateFloatAsState(
            targetValue = if (animating) 10F else 25F,
            animationSpec = repeatable(
                iterations = 4,
                animation = tween(durationMillis = 200)
            ),
            finishedListener = {
                fireworksVisible = false
                animating = false
            }
        )
        val verticalOffset = 25F
        val lineSize = 10F
        if (fireworksVisible) {
            Firework(
                startX = { 0F + offset },
                startY = { 0F + offset },
                endX = { lineSize + offset },
                endY = { lineSize + offset }
            )
            Firework(
                startX = { it - offset },
                startY = { 0F + offset },
                endX = { it - lineSize - offset },
                endY = { lineSize + offset }
            )
            Firework(
                startX = { offset },
                startY = { it - verticalOffset - offset },
                endX = { lineSize + offset },
                endY = { it - verticalOffset - lineSize - offset }
            )
            Firework(
                startX = { it / 2 },
                startY = { it - offset },
                endX = { it / 2 },
                endY = { it - lineSize - offset }
            )
            Firework(
                startX = { it - offset },
                startY = { it - verticalOffset - offset },
                endX = { it - lineSize - offset },
                endY = { it - verticalOffset - lineSize - offset }
            )
        }
    }
}

@Composable
private fun StarPart(
    modifier: Modifier,
    startProgress: Float,
    endProgress: Float,
    gradient: Gradient
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clip(
                CutoutRectangleShape(startProgress, endProgress)
            )
    ) {
        val path = Path().drawStar(size)
        drawPath(path, brush = Brush.horizontalGradient(colors = gradient.colors()), style = Fill)
    }
}

@Composable
@Preview
fun StarRatingBarPreview() {
    StarRatingBar(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        value = 3.7F,
        numberOfStars = 5,
        filledGradient = Gradient(null, Color.Blue, Color.Yellow),
        unfilledGradient = Color.Red.asGradient(),
        starSize = 50.dp,
        marginBetweenStars = 10.dp,
        onValueChanged = {}
    )
}

fun Path.drawStar(
    size: Size,
    spikes: Int = 5,
    outerRadiusFraction: Float = 0.5f,
    innerRadiusFraction: Float = 0.25f
): Path {
    val outerRadius = size.minDimension * outerRadiusFraction
    val innerRadius = size.minDimension * innerRadiusFraction

    val centerX = size.width / 2
    val centerY = size.height / 2

    var totalAngle = PI / 2
    val degreesPerSection = (2 * PI) / spikes

    moveTo(centerX, 0f)

    var x: Double
    var y: Double

    for (i in 1..spikes) {
        totalAngle += degreesPerSection / 2
        x = centerX + cos(totalAngle) * innerRadius
        y = centerY - sin(totalAngle) * innerRadius
        lineTo(x.toFloat(), y.toFloat())

        totalAngle += degreesPerSection / 2
        x = centerX + cos(totalAngle) * outerRadius
        y = centerY - sin(totalAngle) * outerRadius
        lineTo(x.toFloat(), y.toFloat())
    }
    close()

    return this
}

@Composable
fun Firework(
    startX: (width: Float) -> Float,
    startY: (height: Float) -> Float,
    endX: (width: Float) -> Float,
    endY: (height: Float) -> Float
) {
    val color = BuffTheme.colors.buff.starRating.starBackground.solid()
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawLine(
            color = color,
            start = Offset(startX(size.width), startY(size.height)),
            end = Offset(endX(size.width), endY(size.height)),
            strokeWidth = 8F,
            cap = StrokeCap.Round
        )
    }
}

class CutoutRectangleShape(
    private val startPercentage: Float,
    private val endPercentage: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        return Outline.Rectangle(
            Rect(
                left = (startPercentage * size.width).coerceAtMost(size.width - 1f),
                top = 0f,
                right = (endPercentage * size.width).coerceAtLeast(1f),
                bottom = size.height
            )
        )
    }
}
