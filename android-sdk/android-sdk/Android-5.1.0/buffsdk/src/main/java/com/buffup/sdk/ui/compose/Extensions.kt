package com.buffup.sdk.ui.compose

import android.graphics.Bitmap
import android.icu.text.MessageFormat
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.R
import com.buffup.sdk.common.resources.StringResHelper
import com.buffup.sdk.models.HorizontalAlignment
import com.buffup.sdk.models.buffs.Badge
import com.buffup.sdk.models.buffs.ColoredText
import com.buffup.sdk.models.common.Language
import com.buffup.sdk.models.leaderboard.StandingUser
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.theme.DisplaySize
import com.buffup.sdk.ui.theme.isPortrait
import java.util.*
import kotlin.math.*

internal fun Badge.hasContent(): Boolean {
    return prefix?.isNotEmpty == true || suffix?.isNotEmpty == true
}

internal val ColoredText.isNotEmpty: Boolean
    get() = text.isNotBlank()

internal fun AnyBuffCompiled.defaultCountdownTimer(): Pair<Int, Int> {
    return timeToDisplay() to timeToDisplay()
}

internal val Dp.sp: TextUnit
    get() = value.sp

@Composable
internal fun HorizontalAlignment.getAnimations(
    density: Density,
    measuredWidth: Dp,
): Pair<EnterTransition, ExitTransition>? = when (this) {
    HorizontalAlignment.LEFT -> slideInHorizontally(
        initialOffsetX = { with(density) { -measuredWidth.roundToPx() } },
        animationSpec = tween(
            durationMillis = integerResource(R.integer.animTime_questionCardTranslationX),
            delayMillis = 0,
            easing = LinearEasing,
        ),
    ) to slideOutHorizontally()
    HorizontalAlignment.RIGHT -> slideInHorizontally(
        initialOffsetX = { with(density) { measuredWidth.roundToPx() } },
        animationSpec = tween(
            durationMillis = integerResource(R.integer.animTime_questionCardTranslationX),
            delayMillis = 0,
            easing = LinearEasing,
        ),
    ) to slideOutHorizontally()
    HorizontalAlignment.UNSPECIFIED -> null
}

internal val StandingUser.isRankGood: Boolean
    get() = rank in 1..50

internal fun StandingUser.rankWithSuffix(language: Language): String {
    return rank.rankWithSuffix(language = language)
}

internal fun Int.rankWithSuffix(language: Language): String {
    return this.getPositionSuffix(language)
}

internal fun Int.getPositionSuffix(language: Language): String {
    val locale = Locale(language)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        val formatter = MessageFormat("{0,ordinal}", locale)
        formatter.format(arrayOf(this))
    } else {
        this.toString()
    }
}

@Composable
internal fun Int.getPointsSuffix(): String {
    val resources = LocalContext.current.resources
    val points = resources.getQuantityString(
        R.plurals.general_pointsFormat, this, this
    )
    return points.replace(this.toString(), "")
}

internal fun TextUnit.letterSpacingDense(times: Float): TextUnit = (value * times).unaryMinus().sp

@Composable
internal fun OnLifecycleEvent(onEvent: (owner: LifecycleOwner, event: Lifecycle.Event) -> Unit) {
    val eventHandler = rememberUpdatedState(onEvent)
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)

    DisposableEffect(lifecycleOwner.value) {
        val lifecycle = lifecycleOwner.value.lifecycle
        val observer = LifecycleEventObserver { owner, event ->
            eventHandler.value(owner, event)
        }

        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
        }
    }
}

internal fun Modifier.gesturesDisabled(disabled: Boolean = true) =
    if (disabled) {
        pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(pass = PointerEventPass.Initial)
                        .changes
                        .iterator()
                        .forEach(PointerInputChange::consume)
                }
            }
        }
    } else {
        this
    }

@Composable
internal fun getDisplaySizeByScreenSize(): DisplaySize {
    val configuration = LocalConfiguration.current
    val width = configuration.screenWidthDp
    val height = configuration.screenHeightDp
    return if (configuration.orientation.isPortrait()) {
        when {
            width < 600 -> {
                DisplaySize.EXTRA_SMALL
            }
            width < 840 -> {
                DisplaySize.SMALL
            }
            else -> {
                DisplaySize.MEDIUM
            }
        }
    } else {
        when {
            height < 480 -> {
                DisplaySize.EXTRA_SMALL
            }
            height < 900 -> {
                DisplaySize.SMALL
            }
            else -> {
                DisplaySize.MEDIUM
            }
        }
    }
}

@Composable
internal fun isRTL(): Boolean {
    return LocalLayoutDirection.current == LayoutDirection.Rtl
}

inline fun Modifier.conditional(condition: Boolean, block: Modifier.() -> Modifier) =
    if (condition) {
        then(block(Modifier))
    } else {
        this
    }

fun Modifier.conditional(
    condition: Boolean,
    ifBlock: Modifier.() -> Modifier,
    elseBlock: Modifier.() -> Modifier
) = if (condition) {
    then(ifBlock(Modifier))
} else {
    then(elseBlock(Modifier))
}

@Composable
fun gifPainter(url: String?, block: (ImageRequest.Builder.() -> Unit)? = null): AsyncImagePainter {
    return rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(data = url)
            .apply { block?.invoke(this) }
            .build(),
        imageLoader = ImageLoader.Builder(LocalContext.current)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }.build(),
    )
}

@Composable
fun dynamicStringResource(@StringRes id: Int): String {
    return try {
        KoinSDKComponent.instance().get<StringResHelper>().getString(id)
    } catch (ignored: Exception) {
        stringResource(id = id)
    }
}

@Composable
fun dynamicStringResourceOrNull(@StringRes id: Int?): String? {
    return id?.let { dynamicStringResource(it) }
}

@Composable
fun dynamicStringResource(@StringRes id: Int, vararg formatArgs: Any): String {
    return KoinSDKComponent.instance().get<StringResHelper>().getString(id, *formatArgs)
}

@Composable
fun valueOrDynamicStringResource(value: String?, @StringRes id: Int): String {
    return if (value.isNullOrEmpty()) {
        dynamicStringResource(id = id)
    } else {
        value
    }
}

fun ImageBitmap.asAndroidBitmapOrNull(): Bitmap? {
    return try {
        this.asAndroidBitmap()
    } catch (ignored: Exception) {
        null
    }
}

fun Modifier.angledGradientBackground(
    colors: List<Color>,
    degrees: Float,
    shape: Shape = RectangleShape,
    alpha: Float = 1F
) = this.then(
    drawBehind {
        val (x, y) = size
        val gamma = atan2(y, x)

        if (gamma == 0f || gamma == (PI / 2).toFloat()) {
            return@drawBehind
        }

        val degreesNormalized = (degrees % 360).let { if (it < 0) it + 360 else it }
        val deg = (degreesNormalized * PI / 180).toFloat()

        val gradientLength = when (deg) {
            in 0f..gamma, in (2 * PI - gamma)..2 * PI -> x / cos(deg)
            in gamma..(PI - gamma).toFloat() -> y / sin(deg)
            in (PI - gamma)..(PI + gamma) -> x / -cos(deg)
            in (PI + gamma)..(2 * PI - gamma) -> y / -sin(deg)
            else -> hypot(x, y)
        }

        val centerOffsetX = cos(deg) * gradientLength / 2
        val centerOffsetY = sin(deg) * gradientLength / 2

        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                this.isAntiAlias = true
                this.shader = LinearGradientShader(
                    Offset(center.x - centerOffsetX, center.y - centerOffsetY),
                    Offset(center.x + centerOffsetX, center.y + centerOffsetY),
                    colors
                )
                this.alpha = alpha
            }

            val outline = shape.createOutline(size, layoutDirection, this)
            canvas.drawOutline(outline, paint)
        }
    }
)