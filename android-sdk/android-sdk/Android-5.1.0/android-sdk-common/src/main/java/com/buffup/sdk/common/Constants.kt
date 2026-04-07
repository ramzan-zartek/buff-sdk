package com.buffup.sdk.common

import com.buffup.sdk.common.extensions.naturalSum

internal object Constants {

    const val UN_PAGINATED = 10000
    const val PAGINATION_DEFAULT_SIZE = 30
    const val EMPTY_STRING = ""
    const val UNKNOWN_ID = 0L
    const val UNDEFINED = -1
    const val UNKNOWN_PRIORITY = 0
    const val DEFAULT_VISIBILITY_TIME = 10
    const val DEFAULT_ANNOUNCEMENT_TIME = 15
    const val DEFAULT_BUFF_RESOLVE_TIME_IN_SECONDS = 5
    const val MIN_LENGTH_DISPLAY_NAME = 3
    const val MAX_LENGTH_DISPLAY_NAME = 26

    const val LANGUAGE_TAG = "en"

    const val GROUP_FULL = "Group is full"

    const val ARG_STREAM_ID = "arg_stream_id"
    const val ARG_STREAM_IS_VOD = "arg_stream_is_vod"
    const val ARG_SUPPORT_TV_MODE = "arg_support_tv_mode"

    internal object Network {
        const val HEADER_APP_VERSION = "AppVersion"
        const val HEADER_CONTENT_TYPE = "Content-Type"
        const val HEADER_DEVICE_MODEL = "DeviceModel"
        const val HEADER_DEVICE_OS_VERSION = "DeviceOSVersion"
        const val HEADER_DEVICE_PLATFORM = "DevicePlatform"
        const val HEADER_DEVICE_ID = "DeviceID"
        const val HEADER_TIMEZONE = "Timezone"
        const val HEADER_AUTHORIZATION = "Authorization"
        const val HEADER_SKIP_REFRESH_SKD_TOKEN = "SkipRefreshSdkToken"
        const val HEADER_BROADCASTER_ID = "X-Buffup-Broadcaster-ID"
        const val APPLICATION_JSON = "application/json"
        const val BEARER = "Bearer"
        const val ANDROID = "android"
        const val TRUE = "true"
    }

    internal object Animation {
        const val QUESTION_SCALE_ANIM_DURATION = 500L
        const val QUESTION_TRANSLATE_ANIM_DURATION = 500L
        const val ANSWER_ITEM_ANIM_DELAY = 100L
        const val ANSWER_ITEM_SCALE_ANIM_DURATION = 500L
        const val ANSWER_ITEM_REVEAL_ANIM_DURATION = 800L
        const val ANSWER_ITEM_START_ROTATION_Y_AXIS = -180F
        const val ANSWER_ITEM_START_SCALE = 0F
        const val ANSWER_ITEM_VIEW_ANIM_DURATION = 200L
        const val ANSWER_ITEM_FRAME_TRANSITION_DURATION = 1000L
        const val ANSWER_ITEM_SCENE_TRANSITION_DURATION = 2000L
        const val EXPAND_ANIMATION_DURATION = 500
        const val BUFF_FADE_OUT_ANIMATION_SPEED = 700

        fun answerItemsVisibilityDelay(answersCount: Int = 3): Long {
            return ANSWER_ITEM_SCALE_ANIM_DURATION +
                    ANSWER_ITEM_REVEAL_ANIM_DURATION +
                    (ANSWER_ITEM_ANIM_DELAY * answersCount.toLong().naturalSum())
        }

        fun progressBarVisibilityDelay(answersCount: Int): Long {
            return QUESTION_SCALE_ANIM_DURATION +
                    QUESTION_TRANSLATE_ANIM_DURATION +
                    answerItemsVisibilityDelay(answersCount)
        }
    }

    internal object Koin {
        const val API_BASE_URL = "API_BASE_URL"
        const val API_BASE_AUTH_URL = "API_BASE_AUTH_URL"
        const val API_BASE_CONFIG_URL = "API_BASE_CONFIG_URL"
        const val API_RESOURCES_URL = "API_RESOURCES_URL"
        const val API_LIVE_URL = "API_LIVE_URL"

        const val API_PROD_LIVE_URL = "API_PROD_LIVE_URL"
        const val API_AUTH_URL = "API_AUTH_URL"
        const val WEB_SOCKET_URL = "WEB_SOCKET_URL"
        const val LANGUAGE_TAG = "LANGUAGE_TAG"
        const val STREAM_SCOPE = "STREAM_SCOPE"
        const val AUTH_RETROFIT = "AUTH_RETROFIT"
        const val WEB_API_RETROFIT = "WEB_API_RETROFIT"
        const val CONFIG_API_RETROFIT = "CONFIG_API_RETROFIT"
        const val LIVE_API_RETROFIT = "LIVE_API_RETROFIT"

        const val LIVE_PROD_API_RETROFIT = "LIVE_PROD_API_RETROFIT"
        const val AUTH_API_RETROFIT = "AUTH_API_RETROFIT"
        const val RESOURCES_API_RETROFIT = "RESOURCES_API_RETROFIT"
        const val TOKEN_SERVICE = "TOKEN_SERVICE"
    }

    internal object RequestCodes {

        const val AVATAR_SELECTION = 3003
    }

    internal object Url {
        const val CLIENT_NAME = "{clientName}"
        var TERMS_OF_SERVICE: String? = null
        var PRIVACY_POLICY: String? = null
        private const val DEFAULT_TERMS_OF_SERVICE = "https://buffup-public.prod.buffup.net/assets/$CLIENT_NAME/tos.html"
        private const val DEFAULT_PRIVACY_POLICY = "https://buffup-public.prod.buffup.net/assets/$CLIENT_NAME/pp.html"

        fun getTermsOfServiceUrl() = TERMS_OF_SERVICE ?: DEFAULT_TERMS_OF_SERVICE
        fun getPrivacyPolicyUrl() = PRIVACY_POLICY ?: DEFAULT_PRIVACY_POLICY

        fun termsOfServiceUrlIsDefault() = getTermsOfServiceUrl() == DEFAULT_TERMS_OF_SERVICE
        fun privacyPolicyUrlIsDefault() = getPrivacyPolicyUrl() == DEFAULT_PRIVACY_POLICY
    }

    internal object Leaderboard {

        const val DRAG_FRACTION_PERCENTAGE = 50F
    }

    internal object Socket {
        const val PROVIDER_REMOVED = "providers:provider.remove"
        const val PROVIDER_UPDATE = "providers:provider.update"
    }

    internal object Language {
        const val Fallback = "en"
    }
}
