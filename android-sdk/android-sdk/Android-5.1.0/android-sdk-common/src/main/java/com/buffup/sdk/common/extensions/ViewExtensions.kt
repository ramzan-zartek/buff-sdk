package com.buffup.sdk.common.extensions

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.res.Resources
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.DimenRes
import androidx.fragment.app.FragmentManager
import com.airbnb.lottie.LottieAnimationView
import com.buffup.sdk.R

internal fun View.updateWidth(dimen: Int) {
    val params = layoutParams
    params.apply {
        width = resources.getDimensionPixelSize(dimen)
    }
    layoutParams = params
}

internal fun View.updateSize(dimenWidth: Int, dimenHeight: Int) {
    val params = layoutParams
    params.apply {
        width = resources.getDimensionPixelSize(dimenWidth)
        height = resources.getDimensionPixelSize(dimenHeight)
    }
    layoutParams = params
}

internal fun View.show() {
    visibility = View.VISIBLE
}

internal fun View.showWithAnimation(viewToReplace: View?) {
    show()
    measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
    val animDuration = resources.getInteger(android.R.integer.config_mediumAnimTime).toLong()
    val targetView = (viewToReplace as? ViewGroup)?.getChildAt(0)
    val targetWidth = if (measuredWidth > 0) measuredWidth
    else resources.getDimensionPixelSize(R.dimen.leader_board_container_width)
    val targetHeight = if (measuredHeight > 0) measuredHeight else 400
    val translationX = targetWidth.toFloat() - (targetView?.width?.toFloat() ?: 0F)
    val translationXAnim = ObjectAnimator.ofFloat(this, "translationX", translationX, 0F)
    val alphaAnim = ObjectAnimator.ofFloat(this, "alpha", 0F, 1F)
    val minimumHeightAnim = ValueAnimator.ofInt(
        targetView?.height ?: 0,
        targetHeight
    ).apply {
        addUpdateListener {
            val params = layoutParams
            params.height = if (it.animatedValue != targetHeight) it.animatedValue as Int
            else ViewGroup.LayoutParams.WRAP_CONTENT
            layoutParams = params
        }
    }
    AnimatorSet().apply {
        duration = animDuration
        if (translationX < 0) {
            play(alphaAnim).with(translationXAnim).with(minimumHeightAnim)
        } else {
            play(alphaAnim).with(translationXAnim).with(minimumHeightAnim)
        }
        start()
    }
}

internal fun View.invisible() {
    visibility = View.INVISIBLE
}

internal fun View.gone() {
    visibility = View.GONE
}

internal fun View.isVisible() = visibility == View.VISIBLE

internal fun TextView.setOrGone(text: String?) {
    visibility = text?.let {
        this.text = text
        View.VISIBLE
    } ?: View.GONE
}

fun Resources.getFloatValue(@DimenRes floatRes: Int): Float {
    val out = TypedValue()
    getValue(floatRes, out, true)
    return out.float
}

/**
 * Executes [block] with the View's layoutParams and reassigns the layoutParams with the
 * updated version.
 *
 * @see View.getLayoutParams
 * @see View.setLayoutParams
 **/
internal inline fun View.updateLayoutParams(block: ViewGroup.LayoutParams.() -> Unit) {
    updateLayoutParams<ViewGroup.LayoutParams>(block)
}

/**
 * Executes [block] with a typed version of the View's layoutParams and reassigns the
 * layoutParams with the updated version.
 *
 * @see View.getLayoutParams
 * @see View.setLayoutParams
 **/
@JvmName("updateLayoutParamsTyped")
internal inline fun <reified T : ViewGroup.LayoutParams> View.updateLayoutParams(block: T.() -> Unit) {
    val params = layoutParams as T
    block(params)
    layoutParams = params
}

/**
 * Returns actual width if view is laid out, fallbacks to measuredWidth if not laid out but measured;
 * else returns the provided default value
 */
internal fun View.getPreferredWidth(defaultWidth: Int): Int = when {
    width > 0 -> width
    measuredWidth > 0 -> measuredWidth
    else -> defaultWidth
}

/**
 * Returns actual height if view is laid out, fallbacks to measuredHeight if not laid out but measured;
 * else returns the provided default value
 */
internal fun View.getPreferredHeight(defaultHeight: Int): Int = when {
    height > 0 -> height
    measuredHeight > 0 -> measuredHeight
    else -> defaultHeight
}

/**
 *
 */
internal fun View.findFragmentManager(): FragmentManager? = context?.findFragmentManager()

/*
 * Returns true when this view's visibility is [View.VISIBLE], false otherwise.
 *
 * ```
 * if (view.visible) {
 *     // Behavior...
 * }
 * ```
 *
 * Setting this property to true sets the visibility to [View.VISIBLE], false to [View.GONE].
 *
 * ```
 * view.isVisible = true
 * ```
 */
inline var View.visible: Boolean
    get() = visibility == View.VISIBLE
    set(value) {
        visibility = if (value) View.VISIBLE else View.GONE
    }

internal fun LottieAnimationView.forwardAnimationSpeed() {
    speed = 1F
}

internal fun LottieAnimationView.reverseProgress() {
    progress = 0F
    reverseAnimationSpeed()
}

internal fun View.setBackgroundColorFilter(@ColorInt color: Int) {
    background.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_OVER)
}
