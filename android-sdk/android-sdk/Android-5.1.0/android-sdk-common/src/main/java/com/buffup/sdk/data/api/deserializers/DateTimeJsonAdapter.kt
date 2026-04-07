package com.buffup.sdk.data.api.deserializers

import com.google.gson.*
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.ISODateTimeFormat
import java.lang.reflect.Type

internal class DateTimeJsonAdapter : JsonSerializer<DateTime?>, JsonDeserializer<DateTime?> {

    override fun serialize(
        src: DateTime?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return JsonObject().apply {
            addProperty(DATE_TIME, src?.toString(ISODateTimeFormat.dateTime()))
        }
    }

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): DateTime? {
        // To support api format deserialization for date time object
        val dateTimeString = when {
            json?.isJsonPrimitive == true -> json.asJsonPrimitive.asString
            json?.isJsonObject == true -> json.asJsonObject.get(DATE_TIME).asString
            else -> null
        }
        return DateTime.parse(dateTimeString).withZone(DateTimeZone.getDefault())
    }

    companion object {
        private const val DATE_TIME = "DATE_TIME"
    }
}
