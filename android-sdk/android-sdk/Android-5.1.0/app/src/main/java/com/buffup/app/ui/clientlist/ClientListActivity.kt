package com.buffup.app.ui.clientlist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buffup.app.R
import com.buffup.app.ui.videolist.SettingsAdapterItem
import com.buffup.app.ui.videolist.SettingsItemListAdapter
import org.koin.androidx.viewmodel.ext.android.viewModel

class ClientListActivity : AppCompatActivity() {

    private val viewModel by viewModel<ClientListViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_item_list)
        val adapter = SettingsItemListAdapter<String> {
            viewModel.setClient(it)
            finish()
        }
        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            this.adapter = adapter
        }
        viewModel.clientListLiveData.observe(this) { list ->
            adapter.updateList(list.map { SettingsAdapterItem(it, it) })
        }
        viewModel.getClientList()
    }
}