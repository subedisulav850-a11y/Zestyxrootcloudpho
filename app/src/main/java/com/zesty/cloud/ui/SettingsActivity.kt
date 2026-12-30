package com.zesty.cloud.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.zesty.cloud.ZestyApp
import com.zesty.cloud.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val prefs get() = ZestyApp.instance.prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Settings"

        binding.etApi.setText(prefs.apiBase)
        binding.swKeepAlive.isChecked = prefs.keepAlive
        binding.swAutoFf.isChecked = prefs.autoFreeFire
        binding.swRoot.isChecked = prefs.defaultRoot
        binding.swUnlimited.isChecked = prefs.unlimitedMode
        binding.tvCredit.text = "Made by https://t.me/zestyji"

        binding.btnSave.setOnClickListener {
            prefs.apiBase = binding.etApi.text.toString().trim()
            prefs.keepAlive = binding.swKeepAlive.isChecked
            prefs.autoFreeFire = binding.swAutoFf.isChecked
            prefs.defaultRoot = binding.swRoot.isChecked
            prefs.unlimitedMode = binding.swUnlimited.isChecked
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
