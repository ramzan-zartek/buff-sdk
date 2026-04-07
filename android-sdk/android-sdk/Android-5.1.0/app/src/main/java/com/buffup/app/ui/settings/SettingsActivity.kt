package com.buffup.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.buffup.app.BuildConfig
import com.buffup.app.R
import com.buffup.app.ui.clientlist.ClientListActivity
import com.buffup.app.ui.videolist.VideoListActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        findViewById<Button>(R.id.configureClientButton).run {
            visibility = if (BuildConfig.FLAVOR == "production") VISIBLE else GONE
            setOnClickListener {
                startActivity(Intent(this@SettingsActivity, ClientListActivity::class.java))
            }
        }
        findViewById<Button>(R.id.configureVideoButton).setOnClickListener {
            startActivity(Intent(this@SettingsActivity, VideoListActivity::class.java))
        }
        findViewById<Button>(R.id.doneButton).setOnClickListener {
            finish()
        }
    }
}