package com.buffup.app.ui.videoactivity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.SeekBar
import com.buffup.app.R
import com.buffup.sdk.BuffSdk
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class MenuBottomSheetFragment : BottomSheetDialogFragment() {

    var onEnable: ((enable: Boolean) -> Unit)? = null
    var onShowUi: ((shown: Boolean) -> Unit)? = null
    var onSnooze: ((snoozed: Boolean) -> Unit)? = null
    var onUiCallback: ((enabled: Boolean) -> Unit)? = null
    var onLoginCallback: ((enabled: Boolean) -> Unit)? = null
    var onVolumeChanged: ((volume: Int) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val menuConfig = (arguments?.getSerializable(KEY_MENU_CONFIG) as? MenuConfig) ?: return

        val checkBoxEnable = view.findViewById<CheckBox>(R.id.checkBoxEnable)
        val checkBoxShowUI = view.findViewById<CheckBox>(R.id.checkBoxShowUI)
        val checkBoxSnoozeBuffs = view.findViewById<CheckBox>(R.id.checkBoxSnoozeBuffs)
        val checkBoxUiCallback = view.findViewById<CheckBox>(R.id.checkBoxUiCallback)
        val checkBoxLoginCallback = view.findViewById<CheckBox>(R.id.checkBoxLoginCallback)
        val volumeSeekBar = view.findViewById<SeekBar>(R.id.volumeSeekBar)
        val anonymousLoginButton = view.findViewById<Button>(R.id.anonymousLoginButton)

        with(menuConfig) {
            checkBoxEnable.isChecked = enabled
            checkBoxShowUI.isChecked = showUI
            checkBoxSnoozeBuffs.isChecked = snoozed
            checkBoxUiCallback.isChecked = uiCallback
            checkBoxLoginCallback.isChecked = loginCallback
            volumeSeekBar.progress = buffVolume
        }

        checkBoxEnable.setOnCheckedChangeListener { _, isChecked ->
            onEnable?.invoke(isChecked)
        }
        checkBoxShowUI.setOnCheckedChangeListener { _, isChecked ->
            onShowUi?.invoke(isChecked)
        }
        checkBoxSnoozeBuffs.setOnCheckedChangeListener { _, isChecked ->
            onSnooze?.invoke(isChecked)
        }
        checkBoxUiCallback.setOnCheckedChangeListener { _, isChecked ->
            onUiCallback?.invoke(isChecked)
        }
        checkBoxLoginCallback.setOnCheckedChangeListener { _, isChecked ->
            onLoginCallback?.invoke(isChecked)
        }
        volumeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                onVolumeChanged?.invoke(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })
        anonymousLoginButton.setOnClickListener {
            BuffSdk.signInUserAnonymously()
            dialog?.dismiss()
        }
    }

    override fun onDestroyView() {
        onEnable = null
        onShowUi = null
        onSnooze = null
        onUiCallback = null
        onLoginCallback = null
        onVolumeChanged = null
        super.onDestroyView()
    }

    companion object {

        private const val KEY_MENU_CONFIG = "menuConfig"

        fun newInstance(
            menuConfig: MenuConfig
        ) = MenuBottomSheetFragment().apply {
            arguments = Bundle().apply {
                putSerializable(KEY_MENU_CONFIG, menuConfig)
            }
        }
    }

}