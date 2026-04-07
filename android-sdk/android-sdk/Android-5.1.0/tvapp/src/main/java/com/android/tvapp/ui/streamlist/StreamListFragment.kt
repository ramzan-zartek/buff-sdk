package com.android.tvapp.ui.streamlist

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.leanback.app.BrowseSupportFragment
import androidx.leanback.widget.*
import com.android.tvapp.R
import com.android.tvapp.model.StreamState
import com.android.tvapp.model.ViewResult
import com.android.tvapp.ui.video.VideoActivity
import org.koin.androidx.viewmodel.ext.android.viewModel

class StreamListFragment : BrowseSupportFragment() {

    private val viewModel: StreamListViewModel by viewModel()

    private lateinit var rowsAdapter: ArrayObjectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onItemViewClickedListener = ItemViewClickedListener()
        setupTitleAndHeaders()
        initRowsAdapter()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initObservers()
        viewModel.getStreamList()
    }

    private fun setupTitleAndHeaders() {
        title = getString(R.string.choose_stream)

        headersState = HEADERS_ENABLED
        isHeadersTransitionOnBackEnabled = true

        brandColor = Color.BLACK
    }

    private fun initRowsAdapter() {
        val listRowPresenter = ListRowPresenter()
        rowsAdapter = ArrayObjectAdapter(listRowPresenter)
        adapter = rowsAdapter
    }

    private fun initObservers() {
        viewModel.streamsResult.observe(viewLifecycleOwner) {
            when (it) {
                is ViewResult.Content -> {
                    setStreams(it.content)
                }
                is ViewResult.Error -> {
                    Toast.makeText(context, "ERROR", Toast.LENGTH_SHORT).show()
                }
                ViewResult.Loading -> {
                    Toast.makeText(context, "LOADING", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setStreams(data: List<StreamState>) {
        val listRowAdapter = ArrayObjectAdapter(StreamListPresenter()).apply {
            addAll(0, data)
        }

        val topRatedAdapter = ListRow(HeaderItem(0, getString(R.string.streams)), listRowAdapter)
        rowsAdapter.add(topRatedAdapter)
    }

    private inner class ItemViewClickedListener : OnItemViewClickedListener {
        override fun onItemClicked(
            itemViewHolder: Presenter.ViewHolder,
            item: Any,
            rowViewHolder: RowPresenter.ViewHolder,
            row: Row
        ) {
            when (item) {
                is StreamState -> {
                    requireActivity().startActivity(
                        VideoActivity.newIntent(
                            requireContext(),
                            item.videoURL,
                            item.title,
                            item.isVOD,
                            item.id,
                            item.useLocalFile
                        )
                    )
                }
            }
        }
    }

    companion object {
        fun newInstance() = StreamListFragment()
    }
}
