package com.buffup.sdk.common

import androidx.lifecycle.LifecycleObserver
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButtonToggleGroup

internal class MaterialButtonToggleGroupMediator(
    private val group: MaterialButtonToggleGroup,
    private val viewPager: ViewPager2,
) : ViewPager2.OnPageChangeCallback(), LifecycleObserver {

    private var isAttached: Boolean = false

    fun attach() {
        detachIfNecessary()
        viewPager.registerOnPageChangeCallback(this)
        isAttached = true
    }

    fun detachIfNecessary() {
        if (isAttached) detach()
    }

    fun detach() {
        viewPager.unregisterOnPageChangeCallback(this)
        isAttached = false
    }

    override fun onPageSelected(position: Int) {
        super.onPageSelected(position)
        group.check(group.getChildAt(position).id)
    }
}
