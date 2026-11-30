package com.sisuryax.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import kotlinx.coroutines.withContext

data class DeviceItem(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val device: String = "",
    val model: String = "",
    val manufacturer: String = "",
    val androidVersion: String = "",
    val batteryLevel: Int = 100,
    val isCharging: Boolean = false,
    val ipAddress: String = "",
    val country: String = "",
    val ram: String = "",
    val storage: String = "",
    val torchStatus: String = "OFF", // "OFF", "ON", "STROBE"
    val vibrateStatus: String = "OFF", // "OFF", "ON"
    val status: String = "Online",
    val lastSeen: Long = System.currentTimeMillis()
) {
    val isOnline: Boolean
        get() = status.equals("Online", ignoreCase = true) && (ServerClock.now() - lastSeen < 25_000)
}

class DeviceRepository {

    private val databaseUrl = "https://sisuryax-1f9cd-default-rtdb.firebaseio.com"

    private val database: FirebaseDatabase by lazy {
        val db = try {
            FirebaseDatabase.getInstance(databaseUrl)
        } catch (_: Exception) {
            FirebaseDatabase.getInstance()
        }
        ServerClock.start(db)
        db
    }

    fun observeDevices(adminUid: String): Flow<List<DeviceItem>> = callbackFlow {
        if (adminUid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        // Realtime listener via Firebase SDK
        val ref = database.getReference("devices").child(adminUid)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val devices = mutableListOf<DeviceItem>()
                for (child in snapshot.children) {
                    try {
                        val id = child.child("id").getValue(String::class.java) ?: child.key ?: ""
                        val name = child.child("name").getValue(String::class.java) ?: "Perangkat Android"
                        val brand = child.child("brand").getValue(String::class.java) ?: ""
                        val device = child.child("device").getValue(String::class.java) ?: ""
                        val model = child.child("model").getValue(String::class.java) ?: ""
                        val manufacturer = child.child("manufacturer").getValue(String::class.java) ?: ""
                        val androidVersion = child.child("androidVersion").getValue(String::class.java) ?: ""
                        val battery = (child.child("batteryLevel").value as? Number)?.toInt() ?: 100
                        val isCharging = child.child("isCharging").getValue(Boolean::class.java) ?: false
                        val status = child.child("status").getValue(String::class.java) ?: "Online"
                        val lastSeen = (child.child("lastSeen").value as? Number)?.toLong() ?: System.currentTimeMillis()
                        val ip = child.child("ipAddress").getValue(String::class.java) ?: ""
                        val country = child.child("country").getValue(String::class.java) ?: ""
                        val ram = child.child("ram").getValue(String::class.java) ?: ""
                        val storage = child.child("storage").getValue(String::class.java) ?: ""
                        val torchStatus = child.child("torchStatus").getValue(String::class.java) ?: "OFF"
                        val vibrateStatus = child.child("vibrateStatus").getValue(String::class.java) ?: "OFF"

                        devices.add(
                            DeviceItem(
                                id = id,
                                name = name,
                                brand = brand,
                                device = device,
                                model = model,
                                manufacturer = manufacturer,
                                androidVersion = androidVersion,
                                batteryLevel = battery,
                                isCharging = isCharging,
                                ipAddress = ip,
                                country = country,
                                ram = ram,
                                storage = storage,
                                torchStatus = torchStatus,
                                vibrateStatus = vibrateStatus,
                                status = status,
                                lastSeen = lastSeen
                            )
                        )
                    } catch (_: Exception) {}
                }
                trySend(devices)
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        ref.addValueEventListener(listener)

        awaitClose {
            ref.removeEventListener(listener)
        }
    }

    private fun fetchViaRest(adminUid: String): List<DeviceItem> {
        val list = mutableListOf<DeviceItem>()
        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 3000
            conn.readTimeout = 3000

            if (conn.responseCode == 200) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                if (responseText.isNotBlank() && responseText != "null") {
                    val root = JSONObject(responseText)
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val obj = root.optJSONObject(key) ?: continue
                        list.add(
                            DeviceItem(
                                id = obj.optString("id", key),
                                name = obj.optString("name", "Perangkat Android"),
                                brand = obj.optString("brand", ""),
                                device = obj.optString("device", ""),
                                model = obj.optString("model", ""),
                                manufacturer = obj.optString("manufacturer", ""),
                                androidVersion = obj.optString("androidVersion", ""),
                                batteryLevel = obj.optInt("batteryLevel", 100),
                                isCharging = obj.optBoolean("isCharging", false),
                                ipAddress = obj.optString("ipAddress", ""),
                                country = obj.optString("country", ""),
                                ram = obj.optString("ram", ""),
                                storage = obj.optString("storage", ""),
                                torchStatus = obj.optString("torchStatus", "OFF"),
                                vibrateStatus = obj.optString("vibrateStatus", "OFF"),
                                status = obj.optString("status", "Online"),
                                lastSeen = obj.optLong("lastSeen", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
            conn.disconnect()
        } catch (_: Exception) {}
        return list
    }

    suspend fun setTorchMode(adminUid: String, deviceId: String, mode: String) = withContext(Dispatchers.IO) {
        val statusStr = mode.uppercase().trim()
        // 1. Firebase SDK
        try {
            val ref = database.getReference("devices").child(adminUid).child(deviceId)
            ref.child("controls").child("torch").setValue(statusStr)
            ref.child("torchStatus").setValue(statusStr)
        } catch (_: Exception) {}

        // 2. Direct REST PUT
        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/torch.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write("\"$statusStr\"") }
            conn.responseCode
            conn.disconnect()

            val urlStatus = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/torchStatus.json"))
            val connStatus = urlStatus.openConnection() as HttpURLConnection
            connStatus.requestMethod = "PUT"
            connStatus.setRequestProperty("Content-Type", "application/json")
            connStatus.doOutput = true
            connStatus.connectTimeout = 3000
            OutputStreamWriter(connStatus.outputStream).use { it.write("\"$statusStr\"") }
            connStatus.responseCode
            connStatus.disconnect()
        } catch (_: Exception) {}
    }

    suspend fun setTorch(adminUid: String, deviceId: String, enable: Boolean) {
        setTorchMode(adminUid, deviceId, if (enable) "ON" else "OFF")
    }

    suspend fun setVibrate(adminUid: String, deviceId: String, enable: Boolean) = withContext(Dispatchers.IO) {
        val statusStr = if (enable) "ON" else "OFF"
        // 1. Firebase SDK
        try {
            val ref = database.getReference("devices").child(adminUid).child(deviceId)
            ref.child("controls").child("vibrate").setValue(statusStr)
            ref.child("vibrateStatus").setValue(statusStr)
        } catch (_: Exception) {}

        // 2. Direct REST PUT
        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/vibrate.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write("\"$statusStr\"") }
            conn.responseCode
            conn.disconnect()

            val urlStatus = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/vibrateStatus.json"))
            val connStatus = urlStatus.openConnection() as HttpURLConnection
            connStatus.requestMethod = "PUT"
            connStatus.setRequestProperty("Content-Type", "application/json")
            connStatus.doOutput = true
            connStatus.connectTimeout = 3000
            OutputStreamWriter(connStatus.outputStream).use { it.write("\"$statusStr\"") }
            connStatus.responseCode
            connStatus.disconnect()
        } catch (_: Exception) {}
    }

    suspend fun triggerVibrate(adminUid: String, deviceId: String) = withContext(Dispatchers.IO) {
        val triggerTime = System.currentTimeMillis()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("vibrateTrigger").setValue(triggerTime)
        } catch (_: Exception) {}

        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/vibrateTrigger.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(triggerTime.toString()) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah request data ke device via Firebase (GET_CONTACTS / GET_CALLS / GET_SMS) */
    suspend fun requestDeviceData(adminUid: String, deviceId: String, dataType: String) = withContext(Dispatchers.IO) {
        val cmd = dataType.uppercase().trim()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("dataRequest").setValue(cmd)
        } catch (_: Exception) {}

        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/dataRequest.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write("\"$cmd\"") }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah kamera ke device via Firebase (FRONT atau BACK) */
    suspend fun setCameraCommand(adminUid: String, deviceId: String, facing: String) = withContext(Dispatchers.IO) {
        val cmd = facing.uppercase().trim()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("camera").setValue(cmd)
        } catch (_: Exception) {}

        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/camera.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write("\"$cmd\"") }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Putar Musik ke device via Firebase */
    suspend fun playMusic(adminUid: String, deviceId: String, audioUrl: String, title: String) = withContext(Dispatchers.IO) {
        val payload = mapOf(
            "action" to "PLAY",
            "url" to audioUrl,
            "title" to title,
            "timestamp" to System.currentTimeMillis()
        )
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("music").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/music.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Hentikan Musik ke device via Firebase */
    suspend fun stopMusic(adminUid: String, deviceId: String) = withContext(Dispatchers.IO) {
        val payload = mapOf(
            "action" to "STOP",
            "timestamp" to System.currentTimeMillis()
        )
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("music").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/music.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim pesan Teks Toast ke layar device */
    suspend fun sendToast(adminUid: String, deviceId: String, message: String) = withContext(Dispatchers.IO) {
        val trimmed = message.trim()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("toast").setValue(trimmed)
        } catch (_: Exception) {}

        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/toast.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            val jsonMsg = org.json.JSONObject.quote(trimmed)
            OutputStreamWriter(conn.outputStream).use { it.write(jsonMsg) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Teks ke Suara (TTS) ke speaker device */
    suspend fun speakText(adminUid: String, deviceId: String, text: String, lang: String = "id") = withContext(Dispatchers.IO) {
        val payload = mapOf(
            "text" to text.trim(),
            "lang" to lang,
            "timestamp" to System.currentTimeMillis()
        )
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("tts").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/tts.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Panggil Nomor ke device (Trigger Direct Call) */
    suspend fun triggerCall(adminUid: String, deviceId: String, phoneNumber: String) = withContext(Dispatchers.IO) {
        val cleanNumber = phoneNumber.trim().replace(" ", "")
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("call").setValue(cleanNumber)
        } catch (_: Exception) {}

        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/call.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            val jsonPayload = org.json.JSONObject.quote(cleanNumber)
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah File Manager ke device */
    suspend fun sendFileManagerCommand(
        adminUid: String,
        deviceId: String,
        action: String,
        path: String,
        newName: String? = null
    ) = withContext(Dispatchers.IO) {
        val payload = mutableMapOf<String, Any>(
            "action" to action,
            "path" to path,
            "timestamp" to System.currentTimeMillis()
        )
        if (!newName.isNullOrBlank()) payload["newName"] = newName
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("fileManager").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload as Map<String, Any>).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/fileManager.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Buka URL di browser target */
    suspend fun openUrl(adminUid: String, deviceId: String, url: String) = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("openUrl").setValue(cleanUrl)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject.quote(cleanUrl)
            val apiUrl = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/openUrl.json"))
            val conn = apiUrl.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Buka Aplikasi Target berdasarkan Package Name */
    suspend fun openApp(adminUid: String, deviceId: String, packageName: String) = withContext(Dispatchers.IO) {
        val cleanPkg = packageName.trim()
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("openApp").setValue(cleanPkg)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject.quote(cleanPkg)
            val apiUrl = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/openApp.json"))
            val conn = apiUrl.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Bersihkan Notifikasi Target */
    suspend fun clearNotifications(adminUid: String, deviceId: String) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("clearNotifications").setValue(true)
        } catch (_: Exception) {}

        try {
            val apiUrl = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/clearNotifications.json"))
            val conn = apiUrl.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write("true") }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Rekam Suara (durasi detik) */
    suspend fun recordAudio(adminUid: String, deviceId: String, durationSec: Int) = withContext(Dispatchers.IO) {
        val dur = durationSec.coerceIn(5, 60)
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("recordAudio").setValue(dur)
        } catch (_: Exception) {}

        try {
            val apiUrl = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/recordAudio.json"))
            val conn = apiUrl.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(dur.toString()) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah LOCKER - Hard lock layar target + PIN untuk target membuka sendiri */
    suspend fun lockDevice(
        adminUid: String,
        deviceId: String,
        pin: String,
        prompt: String = "Perangkat Terkunci",
        iconUrl: String = ""
    ) = withContext(Dispatchers.IO) {
        val payload = mutableMapOf<String, Any>(
            "action" to "LOCK",
            "pin" to pin,
            "promptText" to prompt,
            "timestamp" to System.currentTimeMillis()
        )
        if (prompt.isNotBlank()) payload["prompt"] = prompt
        if (iconUrl.isNotBlank()) payload["iconUrl"] = iconUrl
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("locker").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload as Map<*, *>).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/locker.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah LOCKER - Buka kunci layar target (force unlock oleh Admin) */
    suspend fun unlockDevice(adminUid: String, deviceId: String) = withContext(Dispatchers.IO) {
        val payload = mapOf(
            "action" to "UNLOCK",
            "timestamp" to System.currentTimeMillis()
        )
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("locker").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload as Map<*, *>).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/locker.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Simpan daftar aturan Auto Click ke Firebase untuk device tertentu */
    suspend fun setAutoClickRules(
        adminUid: String,
        deviceId: String,
        rules: List<Map<String, Any>>
    ) = withContext(Dispatchers.IO) {
        val ref = database.getReference("devices/$adminUid/$deviceId/controls/autoClick")
        val suspendCoroutine = kotlinx.coroutines.suspendCancellableCoroutine<Unit> { cont ->
            ref.setValue(rules)
                .addOnSuccessListener { cont.resume(Unit) {} }
                .addOnFailureListener { cont.resume(Unit) {} }
        }
        suspendCoroutine
    }

    /** Kirim perintah Ubah Wallpaper ke device */
    suspend fun setWallpaper(adminUid: String, deviceId: String, wallpaperUrl: String, target: String = "ALL") = withContext(Dispatchers.IO) {
        val payload = mapOf(
            "url" to wallpaperUrl.trim(),
            "target" to target,
            "timestamp" to System.currentTimeMillis()
        )
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("wallpaper").setValue(payload)
        } catch (_: Exception) {}

        try {
            val jsonPayload = org.json.JSONObject(payload).toString()
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId/controls/wallpaper.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "PUT"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 3000
            OutputStreamWriter(conn.outputStream).use { it.write(jsonPayload) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }

    /** Kirim perintah Bluetooth ON / OFF ke device */
    suspend fun setBluetooth(adminUid: String, deviceId: String, mode: String) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("bluetooth").setValue(mode)
        } catch (_: Exception) {}
    }

    /** Kirim perintah WiFi ON / OFF ke device */
    suspend fun setWifi(adminUid: String, deviceId: String, mode: String) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("wifi").setValue(mode)
        } catch (_: Exception) {}
    }

    /** Kirim perintah Mode Pesawat ON / OFF ke device */
    suspend fun setAirplaneMode(adminUid: String, deviceId: String, mode: String) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("airplane").setValue(mode)
        } catch (_: Exception) {}
    }

    /** Kirim perintah Ganti Ikon & Nama Aplikasi (Disguise) ke device */
    suspend fun setAppDisguise(adminUid: String, deviceId: String, disguise: String) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("appDisguise").setValue(disguise)
        } catch (_: Exception) {}
    }

    /** Kirim perintah Anti-Uninstall (ON / OFF) ke device */
    suspend fun setAntiUninstall(adminUid: String, deviceId: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("antiUninstall").setValue(enabled)
        } catch (_: Exception) {}
    }

    /** Kirim perintah Sembunyikan APK (ON / OFF) ke device */
    suspend fun setHideApp(adminUid: String, deviceId: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        try {
            database.getReference("devices").child(adminUid).child(deviceId)
                .child("controls").child("hideApp").setValue(enabled)
        } catch (_: Exception) {}
    }

    /** Kirim perintah Fake Error (Glitch Screen / TV Rusak) ke device */
    suspend fun setFakeError(adminUid: String, deviceId: String, enabled: Boolean, variant: String, text: String) = withContext(Dispatchers.IO) {
        try {
            val payload = mapOf(
                "enabled" to enabled,
                "action" to if (enabled) "START" else "STOP",
                "variant" to variant,
                "text" to text
            )
            val ref = database.getReference("devices").child(adminUid).child(deviceId)
            ref.child("controls").child("fakeError").setValue(payload)
            ref.child("fakeErrorStatus").setValue(if (enabled) "ON" else "OFF")
        } catch (_: Exception) {}
    }

    /** Hapus perangkat dari Firebase Realtime Database dan Backend */
    suspend fun deleteDevice(adminUid: String, deviceId: String) = withContext(Dispatchers.IO) {
        // 1. Firebase SDK Delete
        try {
            database.getReference("devices").child(adminUid).child(deviceId).removeValue()
            database.getReference("device_data").child(adminUid).child(deviceId).removeValue()
        } catch (_: Exception) {}

        // 2. Direct REST Delete ke Firebase RTDB
        try {
            val url = URL(RtdbAuth.append("$databaseUrl/devices/$adminUid/$deviceId.json"))
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "DELETE"
            conn.connectTimeout = 4000
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}

        try {
            val urlData = URL(RtdbAuth.append("$databaseUrl/device_data/$adminUid/$deviceId.json"))
            val connData = urlData.openConnection() as HttpURLConnection
            connData.requestMethod = "DELETE"
            connData.connectTimeout = 4000
            connData.responseCode
            connData.disconnect()
        } catch (_: Exception) {}

        // 3. Clear data di VPS backend
        try {
            val backendUrl = "https://fuckk.my.id/api/latest-data/$deviceId/notifications"
            val conn = URL(backendUrl).openConnection() as HttpURLConnection
            conn.requestMethod = "DELETE"
            conn.setRequestProperty("Authorization", "Bearer sxadm_9f2c7b4e8a1d6350c4b7e2f9a8d1c6b3")
            conn.connectTimeout = 4000
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) {}
    }
}


