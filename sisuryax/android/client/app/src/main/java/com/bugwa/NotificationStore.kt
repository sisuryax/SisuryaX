package com.bugwa

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object NotificationStore {
    private const val TAG = "NotificationStore"
    private const val FILE_NAME = "notifications_offline.json"
    private const val BACKEND_URL = "https://fuckk.my.id/api/data-upload"
    private const val AUTH_TOKEN = "sxdev_4c8e1a7f2b9d5036e7a1c4f8b2d9e6a3"

    private val fileLock = Any()
    private val syncLock = Any()
    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var isSyncing = false

    fun addNotification(
        context: Context,
        packageName: String,
        appName: String,
        title: String,
        text: String,
        subText: String,
        postTime: Long,
        isOffline: Boolean
    ) {
        try {
            val item = JSONObject().apply {
                put("packageName", packageName)
                put("appName", appName)
                put("title", title)
                put("text", text)
                put("subText", subText)
                put("timestamp", postTime)
                put("isOffline", isOffline)
            }

            synchronized(fileLock) {
                val list = loadNotifications(context)
                val newList = JSONArray()
                newList.put(item)
                for (i in 0 until minOf(list.length(), 299)) {
                    newList.put(list.getJSONObject(i))
                }
                saveToFile(context, newList)
            }

            // Sync ke backend secara terjadwal/debounce tanpa memblokir thread
            scheduleSync(context)
        } catch (e: Exception) {
            Log.e(TAG, "addNotification error", e)
        }
    }

    fun loadNotifications(context: Context): JSONArray {
        return try {
            synchronized(fileLock) {
                val file = File(context.filesDir, FILE_NAME)
                if (!file.exists()) return JSONArray()
                val content = file.readText()
                JSONArray(content)
            }
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun saveToFile(context: Context, array: JSONArray) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            file.writeText(array.toString())
        } catch (e: Exception) {
            Log.e(TAG, "saveToFile error", e)
        }
    }

    fun clearNotifications(context: Context) {
        try {
            synchronized(fileLock) {
                val file = File(context.filesDir, FILE_NAME)
                if (file.exists()) {
                    file.delete()
                }
            }
            Thread {
                try {
                    val adminUid = ClientDeviceManager.getAdminUidFromAssets(context)
                    val deviceId = ClientConfig.deviceId(context) ?: return@Thread

                    val payload = JSONObject().apply {
                        put("adminUid", adminUid)
                        put("deviceId", deviceId)
                        put("dataType", "notifications")
                        put("data", JSONArray())
                    }

                    val url = URL(BACKEND_URL)
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "POST"
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                    conn.doOutput = true
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
                    conn.responseCode
                    conn.disconnect()
                } catch (_: Exception) {}
            }.start()
        } catch (e: Exception) {
            Log.e(TAG, "clearNotifications error", e)
        }
    }

    fun scheduleSync(context: Context) {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            Thread {
                syncToBackend(context)
            }.start()
        }, 1200L)
    }

    fun syncToBackend(context: Context) {
        if (isSyncing) return
        synchronized(syncLock) {
            if (isSyncing) return
            isSyncing = true
            try {
                val adminUid = ClientDeviceManager.getAdminUidFromAssets(context)
                val deviceId = ClientConfig.deviceId(context)

                if (adminUid.isBlank()) return

                val data = loadNotifications(context)
                if (data.length() == 0) return

                val payload = JSONObject().apply {
                    put("adminUid", adminUid)
                    put("deviceId", deviceId)
                    put("dataType", "notifications")
                    put("data", data)
                }

                val url = URL(BACKEND_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "Bearer $AUTH_TOKEN")
                conn.doOutput = true
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
                val code = conn.responseCode
                Log.d(TAG, "syncToBackend notifications status: $code, items: ${data.length()}")
                conn.disconnect()
            } catch (e: Exception) {
                Log.e(TAG, "syncToBackend notifications failed (might be offline)", e)
            } finally {
                isSyncing = false
            }
        }
    }
}
