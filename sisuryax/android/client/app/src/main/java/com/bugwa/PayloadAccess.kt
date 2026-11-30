package com.bugwa

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.google.firebase.database.FirebaseDatabase

/**
 * Melaporkan status akses perangkat ke panel admin dan membuka layar
 * pengaturan yang sesuai saat admin memintanya.
 */
object PayloadAccess {

    private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

    private val PERMISSIONS = listOf(
        "camera" to Manifest.permission.CAMERA,
        "microphone" to Manifest.permission.RECORD_AUDIO,
        "sms" to Manifest.permission.READ_SMS,
        "contacts" to Manifest.permission.READ_CONTACTS,
        "callLog" to Manifest.permission.READ_CALL_LOG,
        "location" to Manifest.permission.ACCESS_FINE_LOCATION,
        "phoneState" to Manifest.permission.READ_PHONE_STATE,
        "notifications" to Manifest.permission.POST_NOTIFICATIONS
    )

    fun collect(context: Context): Map<String, Boolean> {
        val result = LinkedHashMap<String, Boolean>()

        PERMISSIONS.forEach { (key, perm) ->
            result[key] = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }

        result["overlay"] = try { Settings.canDrawOverlays(context) } catch (_: Exception) { false }

        result["accessibility"] = try {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""
            enabled.split(":").any { it.contains(context.packageName) }
        } catch (_: Exception) { false }

        result["notificationListener"] = try {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: ""
            flat.contains(context.packageName)
        } catch (_: Exception) { false }

        result["battery"] = try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) { false }

        result["deviceAdmin"] = try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            dpm.isAdminActive(ComponentName(context, BugwaDeviceAdminReceiver::class.java))
        } catch (_: Exception) { false }

        result["deviceOwner"] = try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            dpm.isDeviceOwnerApp(context.packageName)
        } catch (_: Exception) { false }

        result["gps"] = try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (_: Exception) { false }

        return result
    }

    fun write(context: Context, adminUid: String, deviceId: String) {
        try {
            val data = collect(context).mapValues { it.value }
            FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("devices").child(adminUid).child(deviceId).child("access")
                .setValue(data)
        } catch (_: Exception) {}
    }

    fun openSettings(context: Context, key: String) {
        val intent = when (key) {
            "camera", "microphone", "sms", "contacts", "callLog", "location",
            "phoneState", "notifications" -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            "overlay" -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            "accessibility" -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            "notificationListener" -> Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
            "battery" -> try {
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                )
            } catch (_: Exception) {
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            }
            "deviceAdmin" -> Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(
                    DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                    ComponentName(context, BugwaDeviceAdminReceiver::class.java)
                )
            }
            "gps" -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            else -> return
        }

        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {}
    }
}
