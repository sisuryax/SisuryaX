package com.bugwa

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BugwaDeviceAdminReceiver : DeviceAdminReceiver() {

    companion object {
        private const val TAG = "BugwaDeviceAdmin"
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.d(TAG, "Device Admin Enabled!")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.d(TAG, "Device Admin Disabled!")
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence? {
        val prefs = context.getSharedPreferences("bugwa_prefs", Context.MODE_PRIVATE)
        val antiUninstall = prefs.getBoolean("anti_uninstall_enabled", true)
        if (antiUninstall) {
            // Segera kembali ke Home untuk menggagalkan upaya deaktifasi admin
            try {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(homeIntent)
            } catch (_: Exception) {}
            return "PERINGATAN: Administrator perangkat ini dilindungi oleh sistem keamanan. Penonaktifan dilarang!"
        }
        return super.onDisableRequested(context, intent)
    }
}

