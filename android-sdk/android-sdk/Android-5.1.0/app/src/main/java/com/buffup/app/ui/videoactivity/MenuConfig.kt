package com.buffup.app.ui.videoactivity

import java.io.Serializable

data class MenuConfig(
    var enabled: Boolean,
    var showUI: Boolean,
    var snoozed: Boolean,
    var uiCallback: Boolean,
    var loginCallback: Boolean,
    var buffVolume: Int
) : Serializable