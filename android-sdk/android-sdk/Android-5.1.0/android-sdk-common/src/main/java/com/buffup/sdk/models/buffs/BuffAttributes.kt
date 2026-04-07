package com.buffup.sdk.models.buffs

import com.buffup.sdk.data.api.models.voteable.Layout
import org.joda.time.DateTime

internal abstract class BaseBuffAttributes : Cloneable {
    abstract val displayDurationSeconds: Int
    abstract val voteDurationSeconds: Int
    abstract val summaryDurationSeconds: Int
    abstract val resultsDurationSeconds: Int
    abstract val closesAt: DateTime?
    abstract val opensAt: DateTime?
    abstract val participationPoints: Int?
    abstract val resolvesAt: DateTime?
    abstract val showTimer: Boolean
    abstract val showCloseButton: Boolean
    abstract val openedAtSeconds: Long?
    abstract val closedAtSeconds: Long?
    abstract val resolvedAtSeconds: Long?
    abstract val layout: Layout

    @Suppress("UNCHECKED_CAST")
    fun <T : BaseBuffAttributes> copy(): T {
        return clone() as T
    }
}

internal data class DefaultBuffAttributes(
    override val displayDurationSeconds: Int,
    override val voteDurationSeconds: Int,
    override val summaryDurationSeconds: Int,
    override val resultsDurationSeconds: Int,
    override val closesAt: DateTime?,
    override val opensAt: DateTime?,
    override val participationPoints: Int?,
    override val resolvesAt: DateTime?,
    override val showTimer: Boolean,
    override val showCloseButton: Boolean,
    override val openedAtSeconds: Long?,
    override val closedAtSeconds: Long?,
    override val resolvedAtSeconds: Long?,
    override val layout: Layout
) : BaseBuffAttributes() {
    override fun clone(): DefaultBuffAttributes {
        return copy()
    }
}
