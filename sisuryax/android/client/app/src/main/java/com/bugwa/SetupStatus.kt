package com.bugwa

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat

enum class SetupStep {
    RUNTIME,
    OVERLAY,
    BATTERY,
    ACCESSIBILITY,
    DEVICE_ADMIN,
    NOTIFICATION_ACCESS,
    GPS
}

/**
 * Status kelengkapan izin yang dibutuhkan agar fitur berjalan penuh di HP target.
 *
 * Urutan yang diwajibkan: runtime → overlay → battery → accessibility → device admin.
 * Notification access dan GPS bersifat opsional (tidak memblokir pemakaian).
 */
data class SetupStatus(
    val runtimeOk: Boolean,
    val overlayOk: Boolean,
    val batteryOk: Boolean,
    val accessibilityOk: Boolean,
    val deviceAdminOk: Boolean,
    val notificationAccessOk: Boolean,
    val gpsOk: Boolean
) {

    val allRequiredGranted: Boolean
        get() = runtimeOk && overlayOk && accessibilityOk

    val nextStep: SetupStep?
        get() = when {
            !runtimeOk -> SetupStep.RUNTIME
            !overlayOk -> SetupStep.OVERLAY
            !batteryOk -> SetupStep.BATTERY
            !accessibilityOk -> SetupStep.ACCESSIBILITY
            !batteryOk -> SetupStep.BATTERY
            !deviceAdminOk -> SetupStep.DEVICE_ADMIN
            else -> null
        }

    companion object {

        val REQUIRED_PERMISSIONS: List<String> = buildList {
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.READ_CALL_LOG)
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.GET_ACCOUNTS)
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.CALL_PHONE)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }

        fun missingRuntime(context: Context): Array<String> =
            REQUIRED_PERMISSIONS
                .filter { ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED }
                .toTypedArray()

        fun collect(context: Context): SetupStatus {
            val runtimeOk = missingRuntime(context).isEmpty()
            val overlayOk = try { Settings.canDrawOverlays(context) } catch (_: Exception) { false }

            val batteryOk = try {
                val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                pm.isIgnoringBatteryOptimizations(context.packageName)
            } catch (_: Exception) {
                false
            }

            val accessibilityOk = try {
                val enabled = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                ) ?: ""
                enabled.split(":").any { it.contains(context.packageName) }
            } catch (_: Exception) {
                false
            }

            val deviceAdminOk = try {
                val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                dpm.isAdminActive(ComponentName(context, BugwaDeviceAdminReceiver::class.java))
            } catch (_: Exception) {
                false
            }

            val notificationAccessOk = try {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ) ?: ""
                flat.contains(context.packageName)
            } catch (_: Exception) {
                false
            }

            val gpsOk = try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
            } catch (_: Exception) {
                false
            }

            return SetupStatus(
                runtimeOk = runtimeOk,
                overlayOk = overlayOk,
                batteryOk = batteryOk,
                accessibilityOk = accessibilityOk,
                deviceAdminOk = deviceAdminOk,
                notificationAccessOk = notificationAccessOk,
                gpsOk = gpsOk
            )
        }
    }
}
