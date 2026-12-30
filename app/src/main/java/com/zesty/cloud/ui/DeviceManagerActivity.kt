package com.zesty.cloud.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.zesty.cloud.ZestyApp
import com.zesty.cloud.databinding.ActivityDeviceManagerBinding
import kotlinx.coroutines.launch

class DeviceManagerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDeviceManagerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeviceManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Device Manager"

        binding.btnBatchStart.setOnClickListener {
            lifecycleScope.launch {
                val list = ZestyApp.instance.repo.listDevices()
                list.forEach { ZestyApp.instance.repo.startDevice(it.id) }
                Toast.makeText(this@DeviceManagerActivity, "Started ${list.size}", Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnBatchStop.setOnClickListener {
            lifecycleScope.launch {
                val list = ZestyApp.instance.repo.listDevices()
                list.forEach { ZestyApp.instance.repo.stopDevice(it.id) }
                Toast.makeText(this@DeviceManagerActivity, "Stopped ${list.size}", Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnBatchFf.setOnClickListener {
            lifecycleScope.launch {
                val list = ZestyApp.instance.repo.listDevices()
                list.forEach { ZestyApp.instance.repo.installApk(it.id) }
                Toast.makeText(this@DeviceManagerActivity, "Free Fire install queued", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
