package com.buffup.app.ui.videolist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buffup.app.R
import com.buffup.app.model.VideoContent
import org.koin.androidx.viewmodel.ext.android.viewModel

class VideoListActivity : AppCompatActivity() {

    private val videoListViewModel by viewModel<VideoListViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_item_list)
        val adapter = SettingsItemListAdapter<VideoContent> {
            videoListViewModel.setVideo(it)
            finish()
        }
        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            this.adapter = adapter
        }
        videoListViewModel.videoListLiveData.observe(this) { list ->
            adapter.updateList(list.map { SettingsAdapterItem(it.title, it) })
        }
        videoListViewModel.getVideoList()
    }
}