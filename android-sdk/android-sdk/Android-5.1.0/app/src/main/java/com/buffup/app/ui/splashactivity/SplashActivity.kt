package com.buffup.app.ui.splashactivity

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View.INVISIBLE
import android.view.View.VISIBLE
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.buffup.app.App
import com.buffup.app.BuildConfig
import com.buffup.app.R
import com.buffup.app.model.SettingsRepository
import com.buffup.app.model.SignInResult
import com.buffup.app.ui.settings.SettingsActivity
import com.buffup.app.ui.streamactivity.StreamActivity
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.common.QrUtils.getQueryParameterIgnoreCase
import com.buffup.sdk.ui.qr.ScanQRCodeActivity
import com.buffup.sdk.ui.secondscreen.SecondScreenActivity
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SplashActivity : AppCompatActivity(), KoinComponent {

    private val viewModel: SplashViewModel by viewModel()
    private var logInAnonymously = false
    private var clientAccount: String? = null
    private var handlingDeeplink = false
    private val settingsRepository: SettingsRepository by inject()

    private lateinit var guestButton: Button
    private lateinit var remoteButton: Button
    private lateinit var anonButton: Button
    private lateinit var secondScreenButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var settingsIcon: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        initViews()
        handleDeepLink()
        observeViewModel()
        setClickListener()
        if (!handlingDeeplink) {
            clientAccount = settingsRepository.getClientAccount()
        }
    }

    private fun initViews() {
        guestButton = findViewById(R.id.guestButton)
        remoteButton = findViewById(R.id.remoteButton)
        anonButton = findViewById(R.id.anonButton)
        secondScreenButton = findViewById(R.id.secondScreenButton)
        progressBar = findViewById(R.id.progressBar)
        settingsIcon = findViewById(R.id.settingsIcon)
    }

    @SuppressLint("UnsafeOptInUsageError")
    private fun setClickListener() {
        guestButton.setOnClickListener {
            logInAnonymously = false
            onSuccess()
        }
        remoteButton.setOnClickListener {
            viewModel.signInAsGuest(true)
        }
        anonButton.setOnClickListener {
            logInAnonymously = true
            onSuccess()
        }
        secondScreenButton.setOnClickListener {
            startActivity(Intent(this, ScanQRCodeActivity::class.java))
        }
        settingsIcon.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewModel.signInResult.observe(this) { signInResult ->
            when (signInResult) {
                is SignInResult.Loading -> onLoading()
                is SignInResult.Success -> onSuccess()
                is SignInResult.Remote -> onRemote()
                is SignInResult.Error -> onError(signInResult.error)
            }
        }
    }

    private fun onRemote() {}

    private fun onError(error: Throwable?) {
        progressBar.visibility = INVISIBLE
        guestButton.visibility = VISIBLE
        Log.w("Sign in", error)
        Toast.makeText(applicationContext, getString(R.string.data_error), Toast.LENGTH_LONG).show()
    }

    private fun onSuccess(intent: Intent = Intent(this, StreamActivity::class.java)) {
        clientAccount?.let {
            val app = (application as App)
            if (!app.isBuffSdkInitialized) {
                BuffSdk.initialize(
                    context = applicationContext,
                    clientAccount = it,
                    anonymousLogin = logInAnonymously,
                    enableDebugMode = BuildConfig.DEBUG
                )
                app.isBuffSdkInitialized = true
            }
            progressBar.visibility = INVISIBLE
            guestButton.visibility = VISIBLE
            startActivity(intent)
        }
    }

    private fun onLoading() {
        progressBar.visibility = VISIBLE
        guestButton.visibility = INVISIBLE
    }

    override fun onResume() {
        super.onResume()
        if (!handlingDeeplink) {
            BuffSdk.deinitializeSDK()
            val app = (application as App)
            app.isBuffSdkInitialized = false
            clientAccount = settingsRepository.getClientAccount()
        }
        handlingDeeplink = false
    }

    @SuppressWarnings("MultiLineIfElse")
    private fun handleDeepLink() {
        val action: String? = intent?.action
        val data: Uri? = intent?.data
        if (action == Intent.ACTION_VIEW && data != null) {
            val clientId = data.getQueryParameterIgnoreCase("clientName")
            if (clientId != null) {
                handlingDeeplink = true
                clientAccount = clientId
                onSuccess(SecondScreenActivity.createIntent(this, data.toString()).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                })
            } else {
                Toast.makeText(this, "Invalid stream", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
