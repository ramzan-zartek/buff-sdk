package com.android.tvapp.ui.streamlist

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentActivity
import com.android.tvapp.R
import com.android.tvapp.databinding.ActivityStreamListBinding
import kotlin.system.exitProcess

class StreamListActivity : FragmentActivity() {

    private lateinit var binding: ActivityStreamListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStreamListBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        setFragment()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finishAffinity()
                exitProcess(0)
            }
        })
    }

    private fun setFragment() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_host, StreamListFragment.newInstance())
            .commit()
    }
}
