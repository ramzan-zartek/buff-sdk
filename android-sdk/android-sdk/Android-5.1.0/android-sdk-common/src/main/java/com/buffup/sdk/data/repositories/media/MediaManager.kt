package com.buffup.sdk.data.repositories.media

import android.content.Context
import android.content.Context.VIBRATOR_SERVICE
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RawRes
import com.buffup.sdk.ui.log.BuffLogger

class MediaManager(context: Context) {
    private val context: Context = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    var volume: Float = 1F
        set(value) {
            field = value
            BuffLogger.log("Setting buff sound volume to: $value")
            mediaPlayer?.setVolume(value, value)
        }

    private fun buildPlayer(): MediaPlayer {
        return MediaPlayer().apply {
            setOnPreparedListener { start() }
            setOnCompletionListener { reset() }
            setVolume(volume, volume)
            setOnErrorListener { mp, what, extra ->
                BuffLogger.log("MediaPlayer: Error occurred: $what, Extra: $extra")
                true
            }
        }
    }

    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying ?: false
    }

    fun playSound(path: String) {
        playSoundInternal(path)
    }

    private fun playSoundInternal(path: String, retry: Boolean = true) {
        try {
            if (mediaPlayer == null) {
                mediaPlayer = buildPlayer()
            }
            mediaPlayer?.run {
                reset()
                setDataSource(path)
                prepareAsync()
            }
            vibrate()
        } catch (e: Exception) {
            BuffLogger.log("Playing sound failed: $e")
            if (retry) {
                mediaPlayer = buildPlayer()
                playSoundInternal(path, false)
            }
        }
    }

    fun playSound(@RawRes rawResId: Int) {
        playRawSound(rawResId)
    }

    private fun playRawSound(@RawRes rawResId: Int, retry: Boolean = true) {
        try {
            val assetFileDescriptor = context.resources.openRawResourceFd(rawResId) ?: return
            if (mediaPlayer == null) {
                mediaPlayer = buildPlayer()
            }

            mediaPlayer?.run {
                reset()
                setDataSource(
                    assetFileDescriptor.fileDescriptor,
                    assetFileDescriptor.startOffset,
                    assetFileDescriptor.declaredLength
                )
                prepareAsync()
            }
            vibrate()
        } catch (e: Exception) {
            BuffLogger.log("Playing sound failed: $e")
            if (retry) {
                mediaPlayer = buildPlayer()
                playRawSound(rawResId, false)
            }
        }
    }

    fun stop() {
        mediaPlayer?.stop()
    }

    fun release() {
        mediaPlayer?.release()
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= 26) {
            // For newer versions use VibrationEffect
            val effect = VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(effect)
        } else {
            // For older versions use vibrate method with the number of milliseconds to vibrate.
            vibrator.vibrate(500)
        }
    }
}
