package com.buffup.sdk.common.analytics

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.view.Gravity.apply
import com.amplitude.api.Amplitude
import com.amplitude.api.Identify
import com.buffup.sdk.BuildConfig
import com.buffup.sdk.common.analytics.Analytics.Companion.ANNOUNCEMENT_SHOWN
import com.buffup.sdk.common.analytics.Analytics.Companion.ANSWERS
import com.buffup.sdk.common.analytics.Analytics.Companion.BUFFIGNORE
import com.buffup.sdk.common.analytics.Analytics.Companion.BUFF_SHOWN
import com.buffup.sdk.common.analytics.Analytics.Companion.DISMISS
import com.buffup.sdk.common.analytics.Analytics.Companion.ERROR
import com.buffup.sdk.common.analytics.Analytics.Companion.ID
import com.buffup.sdk.common.analytics.Analytics.Companion.IMAGE_ATTACHED
import com.buffup.sdk.common.analytics.Analytics.Companion.IS_LOGGED_IN
import com.buffup.sdk.common.analytics.Analytics.Companion.LINK_CLICKED
import com.buffup.sdk.common.analytics.Analytics.Companion.LINK_URL
import com.buffup.sdk.common.analytics.Analytics.Companion.SPONSORED
import com.buffup.sdk.common.analytics.Analytics.Companion.SPONSORED_LINK_CLICKED
import com.buffup.sdk.common.analytics.Analytics.Companion.SPONSORED_LINK_URL
import com.buffup.sdk.common.analytics.Analytics.Companion.TYPE
import com.buffup.sdk.common.analytics.Analytics.Companion.VISIBLE_TIME
import com.buffup.sdk.common.analytics.Analytics.Companion.VOTED_IN_SECONDS
import com.buffup.sdk.common.extensions.takeIfNotEmpty
import com.buffup.sdk.data.api.models.util.resolve
import com.buffup.sdk.ui.buffs.data.AnnouncementBuffCompiled
import com.buffup.sdk.ui.buffs.data.AnyBuffCompiled
import com.buffup.sdk.ui.log.BuffLogger
import org.json.JSONObject

internal class AmplitudeAnalytics(
    application: Application
) : Analytics {

    private val sharedPreferences: SharedPreferences =
        application.getSharedPreferences("co.buffup.analytics_servive", Context.MODE_PRIVATE)

    private var clientAccount: String? = null
    private var streamId: String? = null

    companion object {
        private const val SESSION_ID = "amplitude_sessionId"
    }

    init {
        val identify = Identify()
        identify
            .set("sdkVersion", BuildConfig.VERSION_NAME)
        Amplitude.getInstance()
            .initialize(application, BuildConfig.AMPLITUDE_KEY)
            .trackSessionEvents(true)
            .enableForegroundTracking(application)
            .identify(identify)
    }

    override fun track(eventName: String, eventParam: EventParam?) {
        checkIfUserPropertiesNeedsReset()
        BuffLogger.log("Amplitude: track $eventName ${eventParam.toString()}")
        Amplitude.getInstance()
            .logEvent(eventName, eventParam?.toJSONObject())
    }

    override fun add(property: String) {
        BuffLogger.log("Amplitude: Add property $property")
        checkIfUserPropertiesNeedsReset()
        val identify = Identify().add(property, 1)
        Amplitude.getInstance().identify(identify)
    }

    override fun setUserId(id: String, isPassportUser: Boolean) {
        BuffLogger.log("Amplitude: setUserId $id $isPassportUser")
        Amplitude.getInstance().userId = id
        val identify = Identify().set("passportUser", isPassportUser)
        Amplitude.getInstance().identify(identify)
    }

    override fun setClient(clientAccount: String) {
        BuffLogger.log("Amplitude: setClientAccount $clientAccount")
        this.clientAccount = clientAccount
        Amplitude.getInstance().setGroup("client", clientAccount)
    }

    override fun setStreamID(id: String) {
        BuffLogger.log("Amplitude: setStreamID $id")
        this.streamId = id
        Amplitude.getInstance().setGroup("streamID", id)
    }

    override fun trackBuff(
        buff: AnyBuffCompiled,
        ignored: Boolean,
        didUserClose: Boolean,
        visibleTime: Long,
        errorCode: Int?,
        isLoggedIn: Boolean,
        votedInSeconds: Int
    ) {
        checkIfUserPropertiesNeedsReset()
        val sponsor = buff.compiledOrNull?.language?.let {  buff.data.sponsor.takeIfNotEmpty()?.resolve(it) }
        val payload =
            JSONObject().apply {
                put(ID, buff.metadata.buffId)
                put(TYPE, buff.metadata.buffType.toString().lowercase())
                put(ANSWERS, buff.optionsCount())
                put(BUFFIGNORE, ignored)
                put(DISMISS, didUserClose)
                put(VISIBLE_TIME, visibleTime)
                errorCode?.let {
                    put(ERROR, it)
                }
                put(SPONSORED, (sponsor != null))
                put(LINK_URL, sponsor?.linkTarget ?: "")
                put(LINK_CLICKED, sponsor?.didClickLink ?: false)
                put(IS_LOGGED_IN, isLoggedIn)
                put(VOTED_IN_SECONDS, votedInSeconds)
            }
        trackEventWithParams(BUFF_SHOWN, payload)
    }

    override fun trackAnnouncement(
        buff: AnyBuffCompiled,
        didUserClose: Boolean,
        didUserClickLink: Boolean,
        visibleTime: Long
    ) {
        checkIfUserPropertiesNeedsReset()
        val buff = buff as AnnouncementBuffCompiled
        val sponsor = buff.compiledOrNull?.language?.let {  buff.data.sponsor.takeIfNotEmpty()?.resolve(it) }
        val payload = JSONObject().apply {
            put(ID, buff.metadata.buffId)
            put(LINK_URL, buff.compiledOrNull?.question?.linkTarget)
            put(LINK_CLICKED, didUserClickLink)
            put(DISMISS, didUserClose)
            put(SPONSORED, sponsor != null)
            put(SPONSORED_LINK_URL, sponsor?.linkTarget)
            put(SPONSORED_LINK_CLICKED, sponsor?.didClickLink == true)
            put(IMAGE_ATTACHED, (buff.compiledOrNull?.question?.imageUrl != null))
            put(VISIBLE_TIME, visibleTime)
        }
        trackEventWithParams(ANNOUNCEMENT_SHOWN, payload)
    }

    private fun trackEventWithParams(eventName: String, payload: JSONObject) {
        BuffLogger.log("Amplitude: trackEventWithParams $eventName payload:$payload")
        Amplitude.getInstance().logEvent(
            eventName,
            payload
        )
    }

    private fun checkIfUserPropertiesNeedsReset() {
        val sessionID = Amplitude.getInstance().sessionId
        val storedSessionID: Long = sharedPreferences.getLong(SESSION_ID, 0)

        if (sessionID != storedSessionID) {
            BuffLogger.log("Amplitude: clearUserProperties")
            Amplitude.getInstance().clearUserProperties()
            this.clientAccount?.let(this::setClient)
            this.streamId?.let(this::setStreamID)
            val editor = sharedPreferences.edit()
            editor.apply {
                putLong(SESSION_ID, sessionID)
                apply()
            }
        }
    }
}
