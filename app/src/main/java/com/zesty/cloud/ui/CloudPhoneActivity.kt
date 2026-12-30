package com.zesty.cloud.ui

import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.zesty.cloud.ZestyApp
import com.zesty.cloud.databinding.ActivityCloudPhoneBinding
import kotlinx.coroutines.launch

/**
 * Remote surface for a single cloud phone.
 * In production this hosts WebRTC / H.264 player (VMOS-style stream).
 * Here we provide the control shell + touch bridge stub so the rest
 * of the client and backend contracts are complete.
 */
class CloudPhoneActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCloudPhoneBinding
    private var deviceId: String = ""
    private var deviceName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCloudPhoneBinding.inflate(layoutInflater)
        setContentView(binding.root)

        deviceId = intent.getStringExtra("device_id") ?: ""
        deviceName = intent.getStringExtra("device_name") ?: "Cloud"
        binding.tvTitle.text = deviceName
        binding.tvSession.text = "session: $deviceId"

        binding.surfaceStream.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_UP) {
                // Forward normalized coords to backend input channel
                val nx = event.x / binding.surfaceStream.width
                val ny = event.y / binding.surfaceStream.height
                // stub: real impl posts to WebRTC data channel / ADB input
            }
            true
        }

        binding.btnHome.setOnClickListener { sendKey("HOME") }
        binding.btnBack.setOnClickListener { sendKey("BACK") }
        binding.btnRecent.setOnClickListener { sendKey("APP_SWITCH") }
        binding.btnFf.setOnClickListener {
            lifecycleScope.launch {
                val msg = ZestyApp.instance.repo.installApk(deviceId)
                Toast.makeText(this@CloudPhoneActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }
        binding.btnShell.setOnClickListener {
            lifecycleScope.launch {
                val out = ZestyApp.instance.repo.rootShell(deviceId, "pm list packages | head")
                binding.tvLog.append("\n$out")
            }
        }
    }

    private fun sendKey(key: String) {
        lifecycleScope.launch {
            ZestyApp.instance.repo.rootShell(deviceId, "input keyevent $key")
            binding.tvLog.append("\n[input] $key")
        }
    }
}
