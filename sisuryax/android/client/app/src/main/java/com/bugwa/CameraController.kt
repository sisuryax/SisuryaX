package com.bugwa

import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.provider.Settings
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Mengambil satu foto diam-diam di background menggunakan Camera2 API (tanpa preview).
 * Menyimpan ke /sdcard/0/surxrat/kamera-result/<deviceName>/
 */
object CameraController {

    /** Ambil foto dari kamera tertentu.
     *  @param facing "front" atau "back"
     *  @param onResult callback dengan (byteArray, fileName) jika berhasil, (null, null) jika gagal
     */
    fun capturePhoto(context: Context, facing: String, onResult: (ByteArray?, String?) -> Unit) {
        val thread = HandlerThread("CameraCapture")
        thread.start()
        val handler = Handler(thread.looper)

        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        // "front" = kamera depan (menghadap muka user), "back" = kamera belakang
        val targetFacing = if (facing == "front") {
            CameraCharacteristics.LENS_FACING_FRONT
        } else {
            CameraCharacteristics.LENS_FACING_BACK
        }

        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.LENS_FACING) == targetFacing
        } ?: cameraManager.cameraIdList.firstOrNull()

        if (cameraId == null) {
            onResult(null, null)
            thread.quitSafely()
            return
        }

        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        val streamConfigMap = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        val jpegSizes = streamConfigMap?.getOutputSizes(ImageFormat.JPEG)

        // Pilih ukuran optimal (prioritas 1280x960 / 1280x720 / fallback ke ukuran pertama)
        val targetSize = jpegSizes?.firstOrNull { it.width == 1280 && it.height == 960 }
            ?: jpegSizes?.firstOrNull { it.width == 1280 && it.height == 720 }
            ?: jpegSizes?.firstOrNull { it.width in 640..1920 }
            ?: jpegSizes?.firstOrNull()
            ?: android.util.Size(1280, 960)

        val imageReader = ImageReader.newInstance(targetSize.width, targetSize.height, ImageFormat.JPEG, 1)

        val isFront = (facing == "front")

        fun cleanup(camera: CameraDevice?) {
            try { camera?.close() } catch (_: Exception) {}
            try { imageReader.close() } catch (_: Exception) {}
            try { thread.quitSafely() } catch (_: Exception) {}
        }

        imageReader.setOnImageAvailableListener({ reader ->
            var image: android.media.Image? = null
            try {
                image = reader.acquireLatestImage()
                if (image != null) {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)

                    val fileName = savePhotoToStorage(context, bytes, facing)
                    onResult(bytes, fileName)
                } else {
                    onResult(null, null)
                }
            } catch (e: Exception) {
                android.util.Log.e("BugwaCamera", "Error reading image", e)
                onResult(null, null)
            } finally {
                try { image?.close() } catch (_: Exception) {}
            }
        }, handler)

        try {
            cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                private var cameraDevice: CameraDevice? = null

                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    try {
                        val captureRequestBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
                        captureRequestBuilder.addTarget(imageReader.surface)

                        // Kamera depan fix-focus tidak mendukung CONTINUOUS_PICTURE di beberapa vendor
                        val afModes = characteristics.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES) ?: intArrayOf()
                        when {
                            afModes.contains(CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE) -> {
                                captureRequestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                            }
                            afModes.contains(CaptureRequest.CONTROL_AF_MODE_AUTO) -> {
                                captureRequestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_AUTO)
                            }
                            else -> {
                                captureRequestBuilder.set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                            }
                        }

                        val aeModes = characteristics.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_MODES) ?: intArrayOf()
                        if (aeModes.contains(CaptureRequest.CONTROL_AE_MODE_ON)) {
                            captureRequestBuilder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                        } else {
                            captureRequestBuilder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF)
                        }

                        camera.createCaptureSession(
                            listOf(imageReader.surface),
                            object : android.hardware.camera2.CameraCaptureSession.StateCallback() {
                                override fun onConfigured(session: android.hardware.camera2.CameraCaptureSession) {
                                    try {
                                        session.capture(captureRequestBuilder.build(), object : android.hardware.camera2.CameraCaptureSession.CaptureCallback() {
                                            override fun onCaptureCompleted(
                                                session: android.hardware.camera2.CameraCaptureSession,
                                                request: CaptureRequest,
                                                result: android.hardware.camera2.TotalCaptureResult
                                            ) {
                                                // Berikan sedikit jeda sebelum menutup thread agar pipeline camera2 selesai drain
                                                handler.postDelayed({
                                                    cleanup(camera)
                                                }, 300L)
                                            }

                                            override fun onCaptureFailed(
                                                session: android.hardware.camera2.CameraCaptureSession,
                                                request: CaptureRequest,
                                                failure: android.hardware.camera2.CaptureFailure
                                            ) {
                                                android.util.Log.e("BugwaCamera", "Capture failed: ${failure.reason}")
                                                onResult(null, null)
                                                cleanup(camera)
                                            }
                                        }, handler)
                                    } catch (e: Exception) {
                                        android.util.Log.e("BugwaCamera", "Capture error", e)
                                        onResult(null, null)
                                        cleanup(camera)
                                    }
                                }

                                override fun onConfigureFailed(session: android.hardware.camera2.CameraCaptureSession) {
                                    android.util.Log.e("BugwaCamera", "Configure failed")
                                    onResult(null, null)
                                    cleanup(camera)
                                }
                            },
                            handler
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("BugwaCamera", "Failed to create capture request/session", e)
                        onResult(null, null)
                        cleanup(camera)
                    }
                }

                override fun onDisconnected(camera: CameraDevice) {
                    onResult(null, null)
                    cleanup(camera)
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    android.util.Log.e("BugwaCamera", "CameraDevice onError code: $error")
                    onResult(null, null)
                    cleanup(camera)
                }
            }, handler)
        } catch (e: SecurityException) {
            android.util.Log.e("BugwaCamera", "SecurityException opening camera", e)
            onResult(null, null)
            try { thread.quitSafely() } catch (_: Exception) {}
        } catch (e: Exception) {
            android.util.Log.e("BugwaCamera", "Exception opening camera", e)
            onResult(null, null)
            try { thread.quitSafely() } catch (_: Exception) {}
        }
    }

    /** Simpan foto ke /sdcard/0/surxrat/kamera-result/<deviceName>/<fileName> */
    private fun savePhotoToStorage(context: Context, bytes: ByteArray, facing: String): String? {
        return try {
            val deviceName = sanitizeName(getDeviceName())
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "${facing}_${dateStr}.jpg"

            val dir = File(
                Environment.getExternalStorageDirectory(),
                "0/surxrat/kamera-result/$deviceName"
            )
            if (!dir.exists()) dir.mkdirs()

            val file = File(dir, fileName)
            FileOutputStream(file).use { it.write(bytes) }

            fileName
        } catch (_: Exception) {
            null
        }
    }

    private fun getDeviceName(): String {
        val model = Build.MODEL.orEmpty()
        val manufacturer = Build.MANUFACTURER.orEmpty()
        return if (model.contains(manufacturer, ignoreCase = true)) model
        else "${manufacturer.replaceFirstChar { it.uppercase() }} $model"
    }

    private fun sanitizeName(name: String): String {
        return name.replace(Regex("[^a-zA-Z0-9 _-]"), "").trim().replace(" ", "_").take(40)
    }
}
