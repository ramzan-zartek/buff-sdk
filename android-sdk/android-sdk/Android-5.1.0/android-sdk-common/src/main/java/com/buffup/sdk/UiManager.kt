package com.buffup.sdk

interface UiManager {
    var onBuffUiVisible: (() -> Unit)?
    var onBuffUiHidden: (() -> Unit)?

    /**
     * Enables UI and unsnoozes buffs
     */
    fun enableUI()

    /**
     * Disables UI and snoozes buffs
     */
    fun disableUI()

    /**
     * Makes UI visible
     */
    fun showUI()

    /**
     * Hides UI
     */
    fun hideUI()

    /**
     * Allows synchronization of Buffs with a live video.
     * This feature requires that this settings has also been enabled on the CMS
     * @param timeStamp current playback time in milliseconds
     */
    fun provideSync(timeStamp: Long)

    /**
     * Snoozes buffs
     *
     * @param snooze weather or not snooze buffs
     */
    fun snoozeBuffs(snooze: Boolean)

    /**
     * Displays the QR code for the chosen duration
     *
     * @param duration the time that QR should be visible on the screen in seconds
     */
    fun showQR(duration: Int = 30)

    /**
     * Sets the volume level of the buff sounds
     *
     * @param volume range  [0..5]
     */
    fun setBuffSoundVolume(volume: Int)
}