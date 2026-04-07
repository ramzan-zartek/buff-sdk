package com.buffup.sdk.ui.secondscreen

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.buffup.sdk.BuffSdk
import com.buffup.sdk.databinding.ActivitySecondScreenBinding
import com.buffup.sdk.facade.BuffFacade
import com.buffup.sdk.models.stream.StreamResultListener
import com.buffup.sdk.models.stream.StreamSummary

class SecondScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondScreenBinding

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        binding = ActivitySecondScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val qrContent: String = intent.getStringExtra(KEY_QR_CONTENT) ?: return
        BuffSdk.stream.startWithQrContent(qrContent, object : StreamResultListener {
            override fun onError(t: Throwable?) {
                Toast.makeText(this@SecondScreenActivity, "Stream not found", Toast.LENGTH_SHORT)
                    .show()
                finish()
            }

            override fun onSuccess(data: StreamSummary) {
            }
        })
    }

    companion object {
        private const val KEY_QR_CONTENT = "qrContent"

        fun createIntent(context: Context, qrContent: String) =
            Intent(context, SecondScreenActivity::class.java).apply {
                putExtra(KEY_QR_CONTENT, qrContent)
            }
    }
}
