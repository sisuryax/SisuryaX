package com.bugwa

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

object TorchController {

    var currentMode: String = "OFF" // "OFF", "ON", "STROBE"
        private set

    val isTorchOn: Boolean
        get() = currentMode != "OFF"

    private var strobeJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + Job())

    @Synchronized
    fun setTorchMode(context: Context, mode: String): Boolean {
        strobeJob?.cancel()
        strobeJob = null

        val targetMode = mode.uppercase().trim()
        return when (targetMode) {
            "ON" -> {
                val success = setHardwareTorch(context, true)
                if (success) currentMode = "ON"
                success
            }
            "STROBE", "DISCO", "BLINK" -> {
                currentMode = "STROBE"
                strobeJob = scope.launch {
                    var state = false
                    try {
                        while (isActive) {
                            state = !state
                            setHardwareTorch(context, state)
                            delay(180L) // Flash disco strobe interval
                        }
                    } finally {
                        setHardwareTorch(context, false)
                    }
                }
                true
            }
            else -> {
                val success = setHardwareTorch(context, false)
                currentMode = "OFF"
                success
            }
        }
    }

    private fun setHardwareTorch(context: Context, enabled: Boolean): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: cameraManager.cameraIdList.firstOrNull() ?: return false

            cameraManager.setTorchMode(cameraId, enabled)
            true
        } catch (e: Exception) {
            android.util.Log.e("BugwaTorch", "setHardwareTorch failed: ${e.message}")
            false
        }
    }
}
