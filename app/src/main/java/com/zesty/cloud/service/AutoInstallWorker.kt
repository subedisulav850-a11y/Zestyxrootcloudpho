package com.zesty.cloud.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.zesty.cloud.ZestyApp

/**
 * Background worker that can re-trigger Free Fire auto-install
 * on devices that were created while offline or after restore.
 */
class AutoInstallWorker(
    ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val deviceId = inputData.getString(KEY_DEVICE_ID) ?: return Result.failure()
        return try {
            ZestyApp.instance.repo.installApk(deviceId, "com.dts.freefireth")
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_DEVICE_ID = "device_id"
        const val FF_PACKAGE = "com.dts.freefireth"
    }
}
