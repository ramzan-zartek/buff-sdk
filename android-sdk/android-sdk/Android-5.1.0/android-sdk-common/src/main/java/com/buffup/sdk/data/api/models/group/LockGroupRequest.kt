package com.buffup.sdk.data.api.models.group

import com.google.gson.annotations.SerializedName

internal data class LockGroupRequest(@SerializedName("locked") val locked: Boolean)
