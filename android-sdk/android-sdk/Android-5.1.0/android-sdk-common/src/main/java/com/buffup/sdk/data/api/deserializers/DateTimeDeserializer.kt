package com.buffup.sdk.data.api.deserializers

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import java.lang.reflect.Type

internal class DateTimeDeserializer : JsonDeserializer<DateTime?> {

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ) = json?.let {
        DateTime.parse(it.asJsonPrimitive.asString).withZone(DateTimeZone.getDefault())
    }
}
