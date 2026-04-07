package com.android.tvapp.ui.video

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.android.tvapp.databinding.FragmentPlayerBinding
import com.android.tvapp.utils.ExoPlayerObserver
import com.android.tvapp.utils.PositionListener
import com.android.tvapp.utils.ProgressTracker
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.KoinSDKComponent
import com.buffup.sdk.StreamManager
import com.buffup.sdk.UiManager
import com.buffup.sdk.models.stream.StreamResultListener
import com.buffup.sdk.models.stream.StreamSummary
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import org.koin.core.component.KoinComponent
import java.util.Date

class VideoFragment : Fragment(), KoinComponent, PositionListener, Player.Listener {
    private lateinit var title: String
    private var isVod: Boolean = false
    private var videoUrl: String = ""
    private lateinit var streamId: String
    private var useLocalFile: Boolean = false
    private var startDateTimestamp: Long? = null

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!

    private val streamProvider by KoinSDKComponent.instance().streamProvider()

    private lateinit var expPlayerObserver: ExoPlayerObserver
    private lateinit var uiManager: UiManager
    private lateinit var streamManager: StreamManager

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        binding.buffView.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        expPlayerObserver = ExoPlayerObserver(this, requireContext())
        parseBundle()
        uiManager = BuffSdk.ui
        streamManager = BuffSdk.stream
        binding.qrButton.setOnClickListener {
            uiManager.showQR()
        }
    }

    private fun parseBundle() {
        kotlin.runCatching {
            requireArguments().run {
                title = getString(KEY_STREAM_TITLE)!!
                isVod = getBoolean(KEY_STREAM_IS_VOD)
                streamId = getString(KEY_STREAM_ID)!!
                videoUrl = getString(KEY_STREAM_URL) ?: ""
                useLocalFile = getBoolean(KEY_STREAM_USE_LOCAL_FILE, false)
            }
        }.onFailure {
            activity?.finish()
        }.onSuccess {
            initView()
        }
    }

    private fun initView() {
        kotlin.runCatching {
            streamProvider.getStream(streamId = streamId,
                streamResultListener = object : StreamResultListener {
                    override fun onError(t: Throwable?) {
                        Log.e("BuffApp", "Stream not found", t)
                        throw IllegalStateException("Stream not found")
                    }

                    override fun onSuccess(data: StreamSummary) {
                        streamManager.start(streamId = data.id)
                    }
                })
        }.onFailure {
            Log.w("BuffView init", it)
        }
        setVideoPlayer()
    }

    private fun setVideoPlayer() {
        val fifaDemo =
            "https://buffup-public.s3.eu-west-2.amazonaws.com/video/fwc18_final_footage.mp4"

        val playerVideoUrl = videoUrl.ifEmpty { fifaDemo }
        val localFileExists =
            listOfNotNull(resources.assets.list("")).find { it.contains("fifa_vod_short.mp4") }

        if (useLocalFile && !localFileExists.isNullOrEmpty()) {
            val localVideoUri = Uri.parse("asset:///fifa_vod_short.mp4")
            val localMediaItem = MediaItem.fromUri(localVideoUri)
            expPlayerObserver.player.setMediaItem(localMediaItem)
        } else {
            val mediaItem: MediaItem = MediaItem.fromUri(Uri.parse(playerVideoUrl))
            expPlayerObserver.player.setMediaItem(mediaItem)
        }

        expPlayerObserver.player.prepare()
        expPlayerObserver.player.addListener(this)

        binding.playerView.keepScreenOn = true
        binding.playerView.player = expPlayerObserver.player

        expPlayerObserver.videoProgressTracker = ProgressTracker(expPlayerObserver.player, this)
    }

    override fun onPlaybackStateChanged(state: Int) {
        super.onPlaybackStateChanged(state)
        when (state) {
            Player.STATE_READY -> {
                startDateTimestamp = Date().time
            }
        }
    }

    override fun progress(position: Long) {
        startDateTimestamp?.let { startDateTimestamp ->
            val currentPlaybackTimestamp =
                startDateTimestamp + position
            uiManager.provideSync(currentPlaybackTimestamp)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val KEY_STREAM_URL = "streamUrl"
        private const val KEY_STREAM_TITLE = "streamTitle"
        private const val KEY_STREAM_IS_VOD = "streamIsVod"
        private const val KEY_STREAM_ID = "streamID"
        private const val KEY_STREAM_USE_LOCAL_FILE = "streamUseLocalFile"

        fun newInstance(
            streamUrl: String,
            streamTitle: String,
            isVod: Boolean,
            streamId: String,
            useLocalFile: Boolean
        ) = VideoFragment().apply {
            arguments = Bundle().apply {
                putString(KEY_STREAM_URL, streamUrl)
                putString(KEY_STREAM_TITLE, streamTitle)
                putBoolean(KEY_STREAM_IS_VOD, isVod)
                putString(KEY_STREAM_ID, streamId)
                putBoolean(KEY_STREAM_USE_LOCAL_FILE, useLocalFile)
            }
        }
    }
}
