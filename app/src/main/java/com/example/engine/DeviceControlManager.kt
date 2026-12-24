package com.example.engine

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import com.example.data.model.BatteryStatus

class DeviceControlManager(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    var isFlashlightOn: Boolean = false
        private set

    fun toggleFlashlight(targetOn: Boolean? = null): Result<Boolean> = runCatching {
        val manager = cameraManager ?: error("Camera service unavailable.")
        val torchCameraId = manager.cameraIdList.firstOrNull { id ->
            manager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: error("No flashlight hardware detected on this device.")
        val next = targetOn ?: !isFlashlightOn
        manager.setTorchMode(torchCameraId, next)
        isFlashlightOn = next
        next
    }

    fun getBatteryStatus(): BatteryStatus {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatteryStatus(levelPercent = percent, isCharging = charging)
    }

    fun launchApp(packageName: String, fallbackUrl: String? = null): Result<String> = runCatching {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return@runCatching "Opened $packageName"
        }
        if (fallbackUrl != null) {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(viewIntent)
            return@runCatching "App not installed; opened browser link."
        }
        error("App $packageName is not installed.")
    }

    fun searchYouTube(query: String): Result<String> = runCatching {
        val encoded = Uri.encode(query)
        val appIntent = Intent(Intent.ACTION_SEARCH).apply {
            setPackage("com.google.android.youtube")
            putExtra("query", query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(appIntent)
            true
        }.getOrDefault(false)
        if (!launched) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=$encoded")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(webIntent)
        }
        "Opened YouTube search for \"$query\"."
    }

    fun openDialer(phoneOrQuery: String): Result<String> = runCatching {
        val clean = phoneOrQuery.filter { it.isDigit() || it == '+' }
        val uri = if (clean.isNotBlank()) Uri.parse("tel:$clean") else Uri.parse("tel:")
        val intent = Intent(Intent.ACTION_DIAL, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        if (clean.isNotBlank()) "Opened dialer for $clean." else "Opened phone dialer."
    }

    fun openWhatsAppComposer(message: String, phoneDigits: String = ""): Result<String> = runCatching {
        val encoded = Uri.encode(message)
        val uri = if (phoneDigits.isNotBlank()) {
            Uri.parse("https://api.whatsapp.com/send?phone=$phoneDigits&text=$encoded")
        } else {
            Uri.parse("https://api.whatsapp.com/send?text=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        "Opened WhatsApp with draft message ready to review."
    }

    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(intent) }
    }

    fun openAppDetailsSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(intent) }
    }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openYouTubeStudio() {
        launchApp("com.google.android.apps.youtube.creator", "https://studio.youtube.com")
    }

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)
}
