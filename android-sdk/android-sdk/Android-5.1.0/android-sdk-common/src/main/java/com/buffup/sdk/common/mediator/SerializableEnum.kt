package com.buffup.sdk.common.mediator

import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import timber.log.Timber

interface SerializableEnum<In, Out> {
    fun extract(json: JsonElement?): In?
    fun parse(input: In?): Out?
}

fun <In, Out> SerializableEnum<In, Out>.createDeserializer(): JsonDeserializer<Out?> {
    return JsonDeserializer { json, _, _ -> return@JsonDeserializer parse(extract(json = json)) }
}

@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
annotation class StringEnumValue(
    val value: String,
)

fun <E : Enum<E>> E.getEnumValue(): StringEnumValue? {
    return declaringClass.getField(name).getAnnotation(StringEnumValue::class.java)
}

inline fun <reified E : Enum<E>> String?.parseAsEnum(ignoreCase: Boolean = true): E? {
    return enumValues<E>().find { item ->
        item.getEnumValue()?.value?.let { mapping ->
            mapping.equals(other = this, ignoreCase = ignoreCase)
        } ?: false
    }
}

interface SerializableStringEnum<Output> : SerializableEnum<String, Output> {
    override fun extract(json: JsonElement?): String? = try {
        json?.asJsonPrimitive?.asString
    } catch (ex: Exception) {
        Timber.e(ex)
        null
    }
}
