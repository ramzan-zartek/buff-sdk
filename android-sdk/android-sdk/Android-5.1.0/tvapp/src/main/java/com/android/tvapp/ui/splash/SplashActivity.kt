package com.android.tvapp.ui.splash

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.android.tvapp.App
import com.android.tvapp.BuildConfig
import com.android.tvapp.databinding.ActivitySplashBinding
import com.android.tvapp.ui.streamlist.StreamListActivity
import com.buffup.sdk.BuffSdk
import org.koin.core.component.KoinComponent

class SplashActivity : AppCompatActivity(), KoinComponent {

    private lateinit var binding: ActivitySplashBinding
    private var clientAccount: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        binding.enterButton.setClickListener(getClientNameByFlavor())
    }

    private fun Button.setClickListener(clientAccount: String) {
        isClickable = true
        isEnabled = true
        setOnClickListener {
            this@SplashActivity.clientAccount = clientAccount
            enter()
        }
    }

    private fun enter() {
        clientAccount?.let {
            val app = (application as App)
            if (!app.isBuffSdkInitialized) {
                BuffSdk.initialize(
                    context = applicationContext,
                    clientAccount = it,
                    anonymousLogin = false,
                    tvMode = true,
                    qrCodeVisibleDuration = 25,
                    qrCodeVisibleFrequency = 5
                )
                app.isBuffSdkInitialized = true
            }
            startActivity(Intent(this, StreamListActivity::class.java))
            finish()
        }
    }

    private fun getClientNameByFlavor(): String {
        return when (BuildConfig.FLAVOR) {
            "dev" -> "develop"
            "staging" -> "qa"
            else -> "sportbuff"
        }
    }
}
