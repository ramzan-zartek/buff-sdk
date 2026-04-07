package com.android.tvapp.ui.streamlist.views

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.android.tvapp.databinding.ItemStreamLiveBinding

class DefaultCardView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {
    private val binding = ItemStreamLiveBinding.inflate(LayoutInflater.from(context), this, true)

    fun setTitle(title: String?) {
        binding.streamTitleText.text = title ?: "N/A"
    }
}
