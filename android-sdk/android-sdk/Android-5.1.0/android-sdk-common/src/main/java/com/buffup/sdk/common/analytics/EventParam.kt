package com.buffup.sdk.common.analytics

import org.json.JSONObject

internal data class EventParam(
    val name: String,
    val value: Any?
)

internal fun EventParam.toJSONObject() = JSONObject().put(name, value)
