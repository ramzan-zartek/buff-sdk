package com.buffup.sdk.common

import android.animation.*
import android.view.Gravity
import android.view.View
import android.view.ViewAnimationUtils
import com.buffup.sdk.common.extensions.*
import kotlin.math.hypot
import kotlin.math.max

object AnimationUtils {

    private fun createCircularRevealAnimation(
        view: View,
        isRevealing: Boolean,
        minimumViewWidth: Int = 0,
        minimumViewHeight: Int = 0,
        gravity: Int = Gravity.CENTER
    ): Animator? {
        // Check if the runtime version is at least Lollipop
        val width: Int
        val height: Int
        // get measured width if view was not visible before
        if (view.width <= 0) {
            view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
            width = view.measuredWidth
            height = view.measuredHeight
        } else {
            width = view.width
            height = view.height
        }
        // get the center for the clipping circle
        val rx = max(width, minimumViewWidth) / 2.0
        val ry = max(height, minimumViewHeight) / 2.0
        // get the final radius for the clipping circle ans center point to start animation
        val finalRadius: Float
        val cx: Int
        val cy: Int
        when (gravity) {
            Gravity.TOP or Gravity.END -> {
                finalRadius = hypot(rx * 2, ry * 2).toFloat()
                cx = (rx * 2.0).toInt()
                cy = 0
            }
            else -> {
                finalRadius = hypot(rx, ry).toFloat()
                cx = rx.toInt()
                cy = ry.toInt()
            }
        }
        val startRadius: Float
        val endRadius: Float
        // the start radius is zero for revealing animation while the final radius is zero for hiding
        if (isRevealing) {
            startRadius = 0F
            endRadius = finalRadius
        } else {
            startRadius = finalRadius
            endRadius = 0F
        }
        // create and return the animator for this view
        return ViewAnimationUtils.createCircularReveal(view, cx, cy, startRadius, endRadius)
        // return null to toggle view visibility without a circular reveal animation below Lollipop
        return null
    }

    internal fun showViewWithCircularReveal(
        view: View,
        minimumViewWidth: Int = 0,
        minimumViewHeight: Int = 0,
        gravity: Int = Gravity.CENTER
    ) {
        // create relevant animation for this view
        val anim = createCircularRevealAnimation(
            view,
            true,
            minimumViewWidth,
            minimumViewHeight,
            gravity
        )
        // make the view visible and start the animation
        view.show()
        // start the animation if not null
        anim?.start()
    }

    internal fun hideViewWithCircularReveal(
        view: View,
        minimumViewWidth: Int = 0,
        minimumViewHeight: Int = 0,
        gravity: Int = Gravity.CENTER
    ) {
        // create relevant animation for this view
        val anim = createCircularRevealAnimation(
            view,
            false,
            minimumViewWidth,
            minimumViewHeight,
            gravity
        )
        // make the view gone when the animation is done
        anim?.addListener(
            object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    view.gone()
                }
            }
        )
        // start the animation if not null else hide the view instantly
        anim?.start() ?: view.gone()
    }
}
