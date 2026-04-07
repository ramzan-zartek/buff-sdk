package com.android.tvapp.ui.video

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import com.android.tvapp.R
import com.android.tvapp.databinding.ActivityStreamListBinding

class VideoActivity : FragmentActivity() {

    private lateinit var binding: ActivityStreamListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStreamListBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        setFragment()
    }

    private fun setFragment() {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_host,
                VideoFragment.newInstance(
                    streamUrl = intent.getStringExtra(KEY_STREAM_URL)!!,
                    streamTitle = intent.getStringExtra(KEY_STREAM_TITLE)!!,
                    isVod = intent.getBooleanExtra(KEY_STREAM_IS_VOD, false),
                    streamId = intent.getStringExtra(KEY_STREAM_ID) ?: "",
                    useLocalFile = intent.getBooleanExtra(KEY_STREAM_USE_LOCAL_FILE, false)
                )
            )
            .commit()
    }

    companion object {
        private const val KEY_STREAM_URL = "streamUrl"
        private const val KEY_STREAM_TITLE = "streamTitle"
        private const val KEY_STREAM_IS_VOD = "streamIsVod"
        private const val KEY_STREAM_ID = "streamID"
        private const val KEY_STREAM_USE_LOCAL_FILE = "streamUseLocalFile"

        fun newIntent(
            context: Context,
            streamUrl: String,
            streamTitle: String,
            isVod: Boolean,
            streamId: String,
            useLocalFile: Boolean
        ) = Intent(context, VideoActivity::class.java).apply {
            putExtra(KEY_STREAM_URL, streamUrl)
            putExtra(KEY_STREAM_TITLE, streamTitle)
            putExtra(KEY_STREAM_IS_VOD, isVod)
            putExtra(KEY_STREAM_ID, streamId)
            putExtra(KEY_STREAM_USE_LOCAL_FILE, useLocalFile)
        }
    }
}
