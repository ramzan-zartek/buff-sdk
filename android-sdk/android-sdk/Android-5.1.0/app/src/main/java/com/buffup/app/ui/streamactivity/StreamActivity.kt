package com.buffup.app.ui.streamactivity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.buffup.app.R
import com.buffup.app.model.StreamListingConfig
import com.buffup.app.model.StreamState
import com.buffup.app.model.ViewResult
import com.buffup.app.model.toStreamState
import com.buffup.app.ui.streamactivity.streamlist.StreamAdapter
import com.buffup.app.ui.streamactivity.streamlist.StreamClickListener
import com.buffup.app.ui.streamactivity.streamlist.StreamListViewModel
import com.buffup.app.ui.videoactivity.VideoActivity
import com.buffup.app.utils.Constants
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.get
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.component.KoinComponent

class StreamActivity : AppCompatActivity(), StreamClickListener, KoinComponent {

    private lateinit var refreshLayout: SwipeRefreshLayout
    private lateinit var streamsRecyclerView: RecyclerView
    private lateinit var emptyLayout: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stream)
        initView()
        fetchConfig()
        observeViewModel()
    }

    private fun fetchConfig() {
        try {
            val streamsListingConfig = Firebase.remoteConfig["streams_listing"].asString()
            val gson: Gson = GsonBuilder().create()
            val streamsConfig: StreamListingConfig =
                gson.fromJson(
                    streamsListingConfig,
                    object : TypeToken<StreamListingConfig?>() {}.type
                )
            if (streamsConfig.showAllStreams) {
                viewModel.getStreamList()
            } else {
                onSuccess(streamsConfig.streams.map { it.toStreamState() })
            }
        } catch (exception: Throwable) {
            viewModel.getStreamList()
        }
    }

    private val viewModel: StreamListViewModel by viewModel()
    private val layoutManager = createLayoutManager()
    private lateinit var adapter: StreamAdapter

    override fun onPlayClick(streamState: StreamState) {
        openVideoActivity(streamState)
    }

    override fun onRemindClick(id: String) {
    }

    override fun onStreamClick(id: String) {
    }

    private fun initView() {
        refreshLayout = findViewById(R.id.refreshLayout)
        streamsRecyclerView = findViewById(R.id.streamsRecyclerView)
        emptyLayout = findViewById(R.id.emptyLayout)
        refreshLayout.isEnabled = false
        refreshLayout.setOnRefreshListener {
            viewModel.getStreamList()
        }
        adapter = StreamAdapter(this, this)
        streamsRecyclerView.layoutManager = layoutManager
        streamsRecyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.streamsResult.observe(this) { viewResult ->
            when (viewResult) {
                is ViewResult.Loading -> onLoading()
                is ViewResult.Content -> onSuccess(viewResult.content)
                is ViewResult.Error -> onError(viewResult.error)
            }
        }
    }

    private fun onLoading() {
        refreshLayout.isRefreshing = true
    }

    private fun onSuccess(data: List<StreamState>) {
        refreshLayout.isRefreshing = false
        emptyLayout.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        adapter.setItems(data)
    }

    private fun onError(error: Throwable?) {
        refreshLayout.isRefreshing = false
        emptyLayout.visibility = View.VISIBLE
        Log.w("StreamList", error)
        Toast.makeText(this, getString(R.string.data_error), Toast.LENGTH_LONG).show()
    }

    private fun createLayoutManager() =
        LinearLayoutManager(
            this,
            LinearLayoutManager.VERTICAL,
            false
        )

    private fun openVideoActivity(streamState: StreamState) {
        val intent = Intent(this, VideoActivity::class.java)
        intent.putExtra(Constants.STREAM_ID, streamState.id)
        intent.putExtra(Constants.STREAM_TITLE, streamState.title)
        intent.putExtra(Constants.STREAM_IS_VOD, streamState.isVOD)
        intent.putExtra(Constants.STREAM_URL, streamState.videoURL)
        intent.putExtra(Constants.STREAM_USE_LOCAL_FILE, streamState.useLocalFile)
        startActivity(intent)
    }
}
