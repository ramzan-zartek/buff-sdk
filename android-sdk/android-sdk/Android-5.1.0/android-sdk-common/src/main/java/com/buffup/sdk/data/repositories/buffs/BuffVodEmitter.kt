package com.buffup.sdk.data.repositories.buffs

import com.buffup.sdk.data.api.models.buff.BuffResponse
import com.buffup.sdk.models.buffs.BuffVod
import timber.log.Timber
import kotlin.math.abs
import kotlin.math.absoluteValue

internal class BuffVodEmitter {
    private val buffsVodList = mutableListOf<BuffVod>()
    private val vodVoteblesMap: HashMap<String, BuffResponse> = hashMapOf()
    private var newVodBuffNotification: ((buffVod: BuffVod, voteable: BuffResponse) -> Unit)? = null
    private var lastIndexUsed = 0
    private var lastTime: Long? = null

    internal companion object {
        const val NEAREST_TIME_BUFF_BUFFER = 1
        const val NEAREST_TIME_BUFF_BUFFER_MILLIS = 1000
    }

    fun setVodBuffListener(listener: (buffVod: BuffVod, voteable: BuffResponse) -> Unit) {
        newVodBuffNotification = listener
    }

    fun addData(vodBuffs: List<BuffVod>, votablesMap: Map<String, BuffResponse>) {
        lastIndexUsed = 0
        lastTime = null
        this.vodVoteblesMap.putAll(votablesMap)
        this.buffsVodList.addAll(vodBuffs)
        this.buffsVodList.sortBy { it.time }
    }

    fun setVideoProgress(seconds: Long) {
        if (buffsVodList.isNullOrEmpty()) return
        val timeinMilliSeconds = seconds / 1000

        Timber.i("currentTime: $timeinMilliSeconds")
        Timber.i("bufftime: ${buffsVodList.first().time}")

        lastTime = lastTime ?: timeinMilliSeconds

        if (abs(timeinMilliSeconds - lastTime!!) > 1) lastIndexUsed = 0

        // binarySearchBy returns the index of the element with the specified [key],
        // if it is contained in the list within the specified range;
        // otherwise, the inverted insertion point `(-insertion point - 1)`.

        var index = buffsVodList.binarySearchBy(
            key = timeinMilliSeconds,
            fromIndex = lastIndexUsed
        ) {
            it.time
        }

        // check for inverted insertion point

        if (index < 0) {
            val rangeIndex = if (index == -1) 0 else abs(index) - 2

            if (timeinMilliSeconds.minus(buffsVodList[rangeIndex].time).absoluteValue < NEAREST_TIME_BUFF_BUFFER
            ) {
                index = rangeIndex
            } else {
                return
            }
        }
        lastIndexUsed = index
        lastTime = timeinMilliSeconds
        val votableTobeRemoved = buffsVodList.removeAt(index)
        vodVoteblesMap[votableTobeRemoved.votableId]?.let {
            newVodBuffNotification?.invoke(votableTobeRemoved, it)
        }
    }
}
