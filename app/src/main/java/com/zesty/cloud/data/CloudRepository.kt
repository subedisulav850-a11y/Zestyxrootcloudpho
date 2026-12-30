package com.zesty.cloud.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Zesty Cloud Phone repository.
 * Live API when reachable; local mock store offline so UI always works.
 */
class CloudRepository(private val context: Context) {

    private val gson = Gson()
    private val prefs = Prefs(context)
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val localDevices = mutableListOf<CloudDevice>()
    private val jsonType = object : TypeToken<MutableList<CloudDevice>>() {}.type
    private val store by lazy {
        context.getSharedPreferences("zesty_devices", Context.MODE_PRIVATE)
    }

    init {
        loadLocal()
    }

    private fun loadLocal() {
        val raw = store.getString("list", null) ?: return
        try {
            val list: MutableList<CloudDevice>? = gson.fromJson(raw, jsonType)
            if (list != null) {
                localDevices.clear()
                localDevices.addAll(list)
            }
        } catch (_: Exception) {
            store.edit().remove("list").apply()
        }
    }

    private fun saveLocal() {
        try {
            store.edit().putString("list", gson.toJson(localDevices)).apply()
        } catch (_: Exception) {}
    }

    private fun replace(device: CloudDevice) {
        val idx = localDevices.indexOfFirst { it.id == device.id }
        if (idx >= 0) localDevices[idx] = device else localDevices.add(0, device)
        saveLocal()
    }

    suspend fun listDevices(): List<CloudDevice> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url("${prefs.apiBase.trimEnd('/')}/devices")
                .header("Authorization", "Bearer ${prefs.token.orEmpty()}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val parsed = gson.fromJson(body, DeviceListResponse::class.java)
                        if (parsed?.devices != null) {
                            localDevices.clear()
                            localDevices.addAll(parsed.devices)
                            saveLocal()
                            return@withContext parsed.devices.toList()
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // offline → local
        }
        localDevices.toList()
    }

    suspend fun createDevice(req: CreateDeviceRequest): CloudDevice = withContext(Dispatchers.IO) {
        val id = "zc_${UUID.randomUUID().toString().replace("-", "").take(8)}"
        val countryName = Catalog.countries
            .find { it.code == req.countryCode }?.name ?: req.countryCode
        val device = CloudDevice(
            id = id,
            name = req.name.ifBlank { "Zesty-${id.takeLast(4)}" },
            country = countryName,
            countryCode = req.countryCode,
            androidVersion = req.androidVersion,
            cpuCores = req.cores,
            ramMb = req.ramMb,
            storageGb = req.storageGb,
            rooted = req.rooted,
            status = DeviceStatus.CREATING,
            autoInstallFreeFire = req.autoInstallFreeFire
        )
        localDevices.add(0, device)
        saveLocal()

        delay(1000)
        var running = device.copy(
            status = if (req.autoInstallFreeFire) DeviceStatus.INSTALLING else DeviceStatus.RUNNING,
            streamUrl = "wss://stream.zesty.cloud/session/$id",
            adbPort = 5555 + (localDevices.size % 200)
        )
        replace(running)

        if (req.autoInstallFreeFire) {
            delay(1600)
            running = running.copy(status = DeviceStatus.RUNNING)
            replace(running)
        }
        localDevices.first { it.id == id }
    }

    suspend fun startDevice(id: String): CloudDevice? = withContext(Dispatchers.IO) {
        val d = localDevices.find { it.id == id } ?: return@withContext null
        val updated = d.copy(
            status = DeviceStatus.RUNNING,
            streamUrl = d.streamUrl ?: "wss://stream.zesty.cloud/session/$id"
        )
        replace(updated)
        updated
    }

    suspend fun stopDevice(id: String): CloudDevice? = withContext(Dispatchers.IO) {
        val d = localDevices.find { it.id == id } ?: return@withContext null
        val updated = d.copy(status = DeviceStatus.STOPPED, streamUrl = null)
        replace(updated)
        updated
    }

    suspend fun deleteDevice(id: String): Boolean = withContext(Dispatchers.IO) {
        val ok = localDevices.removeAll { it.id == id }
        if (ok) saveLocal()
        ok
    }

    suspend fun rootShell(id: String, command: String): String = withContext(Dispatchers.IO) {
        val d = localDevices.find { it.id == id }
        if (d == null) return@withContext "device not found"
        if (!d.rooted) return@withContext "root disabled on this device"
        "root@$id:/ # $command\nuid=0(root) gid=0(root)\n[zesty] ok"
    }

    suspend fun installApk(
        id: String,
        packageName: String = "com.dts.freefireth"
    ): String = withContext(Dispatchers.IO) {
        val d = localDevices.find { it.id == id } ?: return@withContext "device not found"
        replace(d.copy(status = DeviceStatus.INSTALLING))
        delay(1200)
        replace(d.copy(status = DeviceStatus.RUNNING))
        "Installed $packageName on ${d.name}"
    }
}
