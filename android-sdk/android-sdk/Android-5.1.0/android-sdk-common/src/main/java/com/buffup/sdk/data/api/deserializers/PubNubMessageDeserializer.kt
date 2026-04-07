package com.buffup.sdk.data.api.deserializers

import com.buffup.sdk.data.api.models.socket.*
import com.buffup.sdk.di.BuffKoinComponent
import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import org.koin.core.component.inject
import timber.log.Timber
import java.lang.reflect.Type

internal class PubNubMessageDeserializer(
    private val pubNubEventDeserializer: SocketEventAdapter,
) : JsonDeserializer<SocketMessage>, BuffKoinComponent {

    private val gson: Gson by inject()

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): SocketMessage = parseJsonElement(json)

    private fun parseJsonElement(element: JsonElement?): SocketMessage {
        if (element?.isJsonObject == true) {
            try {
                // Object
                val jsonObject = element.asJsonObject
                // Event name
                val eventName = jsonObject.get("name")?.asString
                // Buff
                when (pubNubEventDeserializer.parse(eventName)) {
                    SocketEvent.ANNOUNCEMENT_OPEN -> return SocketMessage.Announcement(
                        gson.fromJson(
                            jsonObject,
                            object : TypeToken<BuffSocket<SocketPayloadAnnouncement>>() {}.type,
                        ),
                    )
                    SocketEvent.ANNOUNCE_STREAM_WINNER,
                    SocketEvent.WINNERS_ANNOUNCED -> return SocketMessage.StreamWinner(
                        gson.fromJson(
                            jsonObject,
                            object : TypeToken<BuffSocket<SocketPayloadStreamWinner>>() {}.type,
                        )
                    )
                    SocketEvent.VOTEABLE_OPEN,
                    SocketEvent.VOTEABLE_CLOSE,
                    SocketEvent.VOTEABLE_RESOLVE,
                    -> return SocketMessage.Voteable(
                        gson.fromJson(
                            jsonObject,
                            object : TypeToken<BuffSocket<SocketPayloadVoteable>>() {}.type,
                        ),
                    )
                    SocketEvent.STREAM_CONFIG_UPDATE -> return SocketMessage.StreamConfig(
                        gson.fromJson(
                            jsonObject,
                            object : TypeToken<BaseBuffSocket>() {}.type,
                        ),
                    )
                    SocketEvent.GROUP_CREATE,
                    SocketEvent.GROUP_JOIN,
                    SocketEvent.GROUP_LEAVE,
                    SocketEvent.GROUP_UNLOCK,
                    SocketEvent.GROUP_REMOVED,
                    SocketEvent.GROUP_LOCK,
                    SocketEvent.GROUP_DELETE,
                    SocketEvent.GROUP_MEMBER_KICK,
                    SocketEvent.GROUP_CODE_ROTATE -> {
                        return SocketMessage.GroupUpdate
                    }
                    SocketEvent.UNSPECIFIED -> {}
                }
            } catch (error: Throwable) {
                Timber.e(error, "Error while parsing pub nub message")
            }
        }

        Timber.w("Not supported message:\n\n$element")
        return SocketMessage.Unknown
    }
}
