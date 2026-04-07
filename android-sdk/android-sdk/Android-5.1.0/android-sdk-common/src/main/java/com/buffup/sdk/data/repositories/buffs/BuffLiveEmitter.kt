package com.buffup.sdk.data.repositories.buffs

import android.annotation.SuppressLint
import com.buffup.sdk.common.extensions.isLive
import com.buffup.sdk.common.extensions.showAt
import com.buffup.sdk.models.buffs.BuffStatus
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.log.BuffLogger
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import timber.log.Timber
import java.util.*

internal class BuffLiveEmitter {
    private var buffsList = mutableListOf<AnyBuffCompiled>()
    private var newBuffNotification: ((buff: AnyBuffCompiled) -> Unit)? = null

    fun setBuffListener(listener: (buff: AnyBuffCompiled) -> Unit) {
        newBuffNotification = listener
    }

    fun addBuff(buff: AnyBuffCompiled) {
        buffsList.add(buff)
        reorganizeBuffsList()
        val ids = StringBuilder()
        buffsList.iterator().forEach {
            if (ids.isNotEmpty()) {
                ids.append(", ")
            }
            ids.append(buff.metadata.buffStatus)
            ids.append(": ")
            ids.append(it.metadata.buffId)
        }
        BuffLogger.log("NEW BUFF, CURRENT QUEUE: $ids")
    }

    private fun reorganizeBuffsList() {
        val now = DateTime.now(DateTimeZone.UTC)
        buffsList.removeAll { buff ->
            buff.attributes.closesAt != null && when (buff.metadata.buffStatus) {
                BuffStatus.QUESTION -> buff.isLive(now)
                else -> false
            }
        }
    }

    @SuppressLint("BinaryOperationInTimber")
    fun setVideoProgress(videoTimeInMillis: Long) {
        reorganizeBuffsList()

        val currentTime = Date()
        Timber.i("sync: deviceTime: $currentTime")
        Timber.i("sync: videoTime: ${Date(videoTimeInMillis)}")
        Timber.i("sync: difference: ${currentTime.time - videoTimeInMillis}")
        Timber.i("sync: buffslist Size: ${buffsList.size}")

        if (buffsList.isNotEmpty()) {
            val index = buffsList.indexOfFirst {
                val timeDifference = (it.showAt()?.millis ?: 0).minus(videoTimeInMillis)
                Timber.i("sync: buff and video time diff: ${(timeDifference)}")
                ((timeDifference < BuffVodEmitter.NEAREST_TIME_BUFF_BUFFER_MILLIS) || timeDifference < 0)
            }

            if (index >= 0) {
                Timber.i("sync: BUFF TIME POST TO DISPLAY: ${buffsList[index].metadata.buffId}")
                newBuffNotification?.invoke(buffsList.removeAt(index))
            }
        }
    }
}
