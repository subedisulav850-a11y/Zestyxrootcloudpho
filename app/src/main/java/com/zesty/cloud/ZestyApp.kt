package com.zesty.cloud

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.zesty.cloud.data.CloudRepository
import com.zesty.cloud.data.Prefs

class ZestyApp : Application() {
    lateinit var repo: CloudRepository
        private set
    lateinit var prefs: Prefs
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = Prefs(this)
        repo = CloudRepository(this)
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_KEEPALIVE,
                "Cloud Keep-Alive",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps Zesty Cloud phones alive in background"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    companion object {
        const val CHANNEL_KEEPALIVE = "zesty_keepalive"
        lateinit var instance: ZestyApp
            private set
    }
}
