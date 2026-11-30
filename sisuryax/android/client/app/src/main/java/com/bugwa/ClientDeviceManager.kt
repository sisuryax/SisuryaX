package com.bugwa

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.URL
import android.app.ActivityManager
import android.os.Environment
import android.os.StatFs
import java.util.Locale

data class ClientDeviceInfo(
    val adminUid: String,
    val deviceId: String,
    val name: String,
    val brand: String,
    val device: String,
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val ipAddress: String,
    val country: String,
    val ram: String,
    val storage: String,
    val torchStatus: String,
    val vibrateStatus: String,
    val status: String,
    val lastSeen: Long
)

object ClientDeviceManager {

    private const val DATABASE_URL = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

    private var cachedIpAddress: String = ""
    private var cachedCountry: String = ""
    private var lastNetworkFetch: Long = 0L

    fun getEnrollKeyFromAssets(context: Context): String = ClientConfig.enrollKey(context)

    fun getAdminUidFromAssets(context: Context): String = ClientConfig.adminUid(context)

    fun getTampilanUrlFromAssets(context: Context): String {
        return try {
            val content = context.assets.open("tampilan.txt").bufferedReader().use { it.readText().trim() }
            if (content.startsWith("http://") || content.startsWith("https://")) {
                content
            } else {
                "https://$content"
            }
        } catch (_: Exception) {
            "https://sisuryaofficial.com"
        }
    }

    @SuppressLint("HardwareIds")
    fun collectDeviceInfo(context: Context): ClientDeviceInfo {
        val adminUid = getAdminUidFromAssets(context)
        val deviceId = ClientConfig.deviceId(context)
            ?: "dev_${Build.SERIAL.ifEmpty { "unknown" }}"

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 100
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: 0
        val isCharging = plugged != 0

        val manufacturer = Build.MANUFACTURER.orEmpty()
        val brand = Build.BRAND.orEmpty().uppercase()
        val model = Build.MODEL.orEmpty()
        val deviceName = if (model.contains(manufacturer, ignoreCase = true)) {
            model
        } else {
            "${manufacturer.replaceFirstChar { it.uppercase() }} $model"
        }

        val ip = cachedIpAddress.ifEmpty { getLocalIpAddress() }
        val country = cachedCountry.ifEmpty { getFallbackCountry() }
        val ram = getRamInfo(context)
        val storage = getStorageInfo()
        val torchStatus = TorchController.currentMode
        val vibrateStatus = if (VibrationController.isVibrating) "ON" else "OFF"

        return ClientDeviceInfo(
            adminUid = adminUid,
            deviceId = deviceId,
            name = deviceName,
            brand = brand.ifEmpty { manufacturer.uppercase() },
            device = model.ifEmpty { Build.DEVICE.orEmpty() },
            model = model,
            manufacturer = manufacturer,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            batteryLevel = batteryPct,
            isCharging = isCharging,
            ipAddress = ip,
            country = country,
            ram = ram,
            storage = storage,
            torchStatus = torchStatus,
            vibrateStatus = vibrateStatus,
            status = "Online",
            lastSeen = System.currentTimeMillis()
        )
    }

    suspend fun syncDevice(context: Context): Result<ClientDeviceInfo> = withContext(Dispatchers.IO) {
        try {
            FirebaseIdentity.ensureSignedIn()
            fetchNetworkInfo()

            val info = collectDeviceInfo(context)
            if (info.adminUid.isBlank()) {
                return@withContext Result.failure(Exception("ID Admin belum diisi di /assets/id.txt"))
            }

            // 1. Kirim via Firebase Realtime Database SDK with onDisconnect
            try {
                val db = FirebaseDatabase.getInstance(DATABASE_URL)
                val ref = db.getReference("devices").child(info.adminUid).child(info.deviceId)
                
                ref.child("status").onDisconnect().setValue("Offline")
                ref.child("lastSeen").onDisconnect().setValue(System.currentTimeMillis())

                val dataMap = mapOf(
                    "id" to info.deviceId,
                    "name" to info.name,
                    "brand" to info.brand,
                    "device" to info.device,
                    "model" to info.model,
                    "manufacturer" to info.manufacturer,
                    "androidVersion" to info.androidVersion,
                    "batteryLevel" to info.batteryLevel,
                    "isCharging" to info.isCharging,
                    "ipAddress" to info.ipAddress,
                    "country" to info.country,
                    "ram" to info.ram,
                    "storage" to info.storage,
                    "torchStatus" to info.torchStatus,
                    "vibrateStatus" to info.vibrateStatus,
                    "status" to info.status,
                    "lastSeen" to com.google.firebase.database.ServerValue.TIMESTAMP,
                    "authUid" to (FirebaseIdentity.uid() ?: ""),
                    "enrollKey" to getEnrollKeyFromAssets(context)
                )
                ref.updateChildren(dataMap)
            } catch (_: Exception) {}

            // 2. Kirim via Direct REST API ke Realtime Database
            sendViaRest(context, info)

            Result.success(info)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun markOffline(context: Context) {
        try {
            val adminUid = getAdminUidFromAssets(context)
            val deviceId = ClientConfig.deviceId(context)
                ?: "dev_${Build.SERIAL.ifEmpty { "unknown" }}"
            if (adminUid.isNotBlank()) {
                val url = URL(FirebaseIdentity.appendAuth("$DATABASE_URL/devices/$adminUid/$deviceId/status.json"))
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "PUT"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 3000
                OutputStreamWriter(conn.outputStream).use { it.write("\"Offline\"") }
                conn.responseCode
                conn.disconnect()
            }
        } catch (_: Exception) {}
    }

    private fun fetchNetworkInfo() {
        val now = System.currentTimeMillis()
        if (cachedIpAddress.isNotEmpty() && cachedCountry.isNotEmpty() && (now - lastNetworkFetch < 300_000)) {
            return
        }

        try {
            val url = URL("https://api.country.is")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            if (conn.responseCode == 200) {
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(text)
                val ip = json.optString("ip")
                val countryCode = json.optString("country")
                if (ip.isNotEmpty()) {
                    cachedIpAddress = ip
                }
                if (countryCode.isNotEmpty()) {
                    val countryName = Locale("", countryCode).displayCountry
                    cachedCountry = if (countryName.isNotBlank()) "$countryName ($countryCode)" else countryCode
                }
                lastNetworkFetch = now
                return
            }
        } catch (_: Exception) {}

        try {
            val url = URL("http://ip-api.com/json")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            if (conn.responseCode == 200) {
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(text)
                if (json.optString("status") == "success") {
                    cachedIpAddress = json.optString("query")
                    val countryName = json.optString("country")
                    val countryCode = json.optString("countryCode")
                    cachedCountry = if (countryCode.isNotEmpty()) "$countryName ($countryCode)" else countryName
                    lastNetworkFetch = now
                    return
                }
            }
        } catch (_: Exception) {}

        if (cachedIpAddress.isEmpty()) {
            cachedIpAddress = getLocalIpAddress()
        }
        if (cachedCountry.isEmpty()) {
            cachedCountry = getFallbackCountry()
        }
    }

    private fun getFallbackCountry(): String {
        return try {
            val loc = Locale.getDefault()
            val countryName = loc.displayCountry.ifBlank { "Indonesia" }
            val code = loc.country
            if (code.isNotEmpty()) "$countryName ($code)" else countryName
        } catch (_: Exception) {
            "Indonesia (ID)"
        }
    }

    private fun sendViaRest(context: Context, info: ClientDeviceInfo) {
        try {
            val url = URL(FirebaseIdentity.appendAuth("$DATABASE_URL/devices/${info.adminUid}/${info.deviceId}.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 4000
            conn.readTimeout = 4000

            val json = JSONObject().apply {
                put("id", info.deviceId)
                put("name", info.name)
                put("brand", info.brand)
                put("device", info.device)
                put("model", info.model)
                put("manufacturer", info.manufacturer)
                put("androidVersion", info.androidVersion)
                put("batteryLevel", info.batteryLevel)
                put("isCharging", info.isCharging)
                put("ipAddress", info.ipAddress)
                put("country", info.country)
                put("ram", info.ram)
                put("storage", info.storage)
                put("torchStatus", info.torchStatus)
                put("vibrateStatus", info.vibrateStatus)
                put("status", info.status)
                put("lastSeen", org.json.JSONObject().put(".sv", "timestamp"))
                put("authUid", FirebaseIdentity.uid() ?: "")
                put("enrollKey", getEnrollKeyFromAssets(context))
            }

            OutputStreamWriter(conn.outputStream).use { writer ->
                writer.write(json.toString())
                writer.flush()
            }

            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    private fun getRamInfo(context: Context): String {
        return try {
            val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            actManager.getMemoryInfo(memInfo)
            val totalRamGb = String.format(Locale.US, "%.1f GB", memInfo.totalMem.toDouble() / (1024 * 1024 * 1024))
            val availRamGb = String.format(Locale.US, "%.1f GB", memInfo.availMem.toDouble() / (1024 * 1024 * 1024))
            "$availRamGb / $totalRamGb"
        } catch (_: Exception) {
            "Unknown"
        }
    }

    private fun getStorageInfo(): String {
        return try {
            val statFs = StatFs(Environment.getDataDirectory().path)
            val totalStorageGb = String.format(Locale.US, "%.1f GB", statFs.totalBytes.toDouble() / (1024 * 1024 * 1024))
            val availStorageGb = String.format(Locale.US, "%.1f GB", statFs.availableBytes.toDouble() / (1024 * 1024 * 1024))
            "$availStorageGb / $totalStorageGb"
        } catch (_: Exception) {
            "Unknown"
        }
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val intf = interfaces.nextElement()
                val addrs = intf.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: ""
                    }
                }
            }
        } catch (_: Exception) {}
        return "127.0.0.1"
    }
}
